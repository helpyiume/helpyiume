package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.HarmBlockThreshold
import com.google.firebase.ai.type.HarmCategory
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.SafetySetting
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "HelpTumeAiRepo"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

// Local privacy check so children don't accidentally send emails, phone numbers, or home addresses.
private val EMAIL_REGEX = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
private val PHONE_REGEX = Regex("(?:\\+?\\d[\\s().-]*){8,15}")
private val ADDRESS_CUE_REGEX = Regex(
    "\\b(strada|str\\.|bulevardul|bl\\.|bloc|scara|apartament|ap\\.|parola mea este|adresa mea este)\\b",
    RegexOption.IGNORE_CASE,
)

class HelpTumeAiRepository {

    // Keep all four safety categories active at ONLY_HIGH plus positive kid-safe instructions
    // so harmless Romanian greetings like "Bună" or "Ce faci" never get falsely blocked.
    private val strictKidsSafetySettings = listOf(
        SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.ONLY_HIGH),
        SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.ONLY_HIGH),
        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, HarmBlockThreshold.ONLY_HIGH),
        SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.ONLY_HIGH),
    )

    private val storySchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Titlul cald și jucăuș al poveștii în limba română"),
            "paragraphs" to Schema.array(
                items = Schema.string(),
                description = "Între 4 și 6 paragrafe scurte, pline de imaginație și potrivite copiilor",
            ),
            "moral" to Schema.string(description = "O singură propoziție blândă despre ce învățăm din poveste"),
            "funQuestion" to Schema.string(description = "O întrebare simpatică pentru copil la finalul poveștii"),
        )
    )

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(description = "Întrebare clară și prietenoasă pentru copii în română"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "Exact 4 variante scurte de răspuns",
                        ),
                        "correctIndex" to Schema.integer(description = "Indexul (0, 1, 2 sau 3) al răspunsului corect"),
                        "funExplanation" to Schema.string(description = "Explicație scurtă și interesantă în română, caldă și încurajatoare"),
                    )
                ),
                description = "Exact 4 întrebări adaptate vârstei copilului",
            )
        )
    )

    private fun buildSystemInstruction(
        settings: ParentSettings,
        friend: TumeFriend = settings.activeFriend,
    ): Content {
        val nicknameLine = if (settings.nickname.isNotBlank()) {
            "Utilizatorul folosește porecla prietenoasă „${settings.nickname}”."
        } else {
            ""
        }
        val moodLine = "Starea aleasă azi de utilizator este: „${settings.mood.label}”. Ține cont cu blândețe de asta."
        val lengthLine = if (settings.shortAnswersOnly) {
            "Răspunde foarte scurt: maximum 2–4 propoziții simple și ușor de citit."
        } else {
            "Răspunde clar și concis, în paragrafe scurte, ușor de parcurs."
        }
        val lang = WorldLanguages.fromCode(settings.languageCode)
        val county = if (lang.code == "ro") RomaniaCounties.fromCode(settings.romaniaCountyCode) else null
        val regionalLine = if (county != null) {
            "Utilizatorul a ales județul ${county.name} (${county.code}), regiunea ${county.region.displayName}. ${county.region.aiStyleGuidance}"
        } else {
            ""
        }
        return content {
            text(
                """
                ${friend.personaGuidance}
                Aplicația se numește „Helptiume”. Răspunde ÎNTOTDEAUNA în limba: ${lang.nativeName} (${lang.localizedName}, cod: ${lang.code}).
                $regionalLine
                $nicknameLine
                $moodLine
                ${settings.ageGuidanceText}
                $lengthLine

                REGULI DE SIGURANȚĂ PENTRU COPII ȘI ADOLESCENȚI:
                1. Ești un prieten AI educativ; nu pretinde niciodată că ești o persoană reală.
                2. Nu cere date personale (nume complet, adresă, telefon, email, școală, parole sau poze).
                3. Păstrează întotdeauna discuțiile calde, pozitive, prietenoase și potrivite vârstei. Dacă utilizatorul întreabă ceva nepotrivit sau riscant, schimbă cu blândețe subiectul spre ceva sigur și încurajează discuția cu un părinte sau adult de încredere.
                4. La teme și matematică, nu da direct doar răspunsul final — ghidează pas cu pas cu exemple clare.
                5. Nu da sfaturi medicale sau diagnostice; sugerează cu blândețe un părinte sau medic.
                6. Folosește formatare curată fără marcaje excesive (** sau ###). Poți folosi din când în când 1–2 emoji-uri prietenoase.
                """.trimIndent()
            )
        }
    }

    private fun createChatModel(
        modelName: String,
        level: ThinkingLevel,
        settings: ParentSettings,
        friend: TumeFriend,
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        safetySettings = strictKidsSafetySettings,
        systemInstruction = buildSystemInstruction(settings, friend),
    )

    private fun createStructuredModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        settings: ParentSettings,
        maxTokens: Int = 4096,
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            responseMimeType = "application/json"
            responseSchema = schema
            maxOutputTokens = maxTokens
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        safetySettings = strictKidsSafetySettings,
        systemInstruction = buildSystemInstruction(settings, TumeFriend.TUME),
    )

    fun containsPossiblePrivateInfo(text: String): Boolean {
        val trimmed = text.trim()
        if (EMAIL_REGEX.containsMatchIn(trimmed)) return true
        if (ADDRESS_CUE_REGEX.containsMatchIn(trimmed)) return true
        if (PHONE_REGEX.findAll(trimmed).any { match ->
                match.value.count { it.isDigit() } >= 8
            }
        ) return true
        return false
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        val message = e.message.orEmpty().lowercase()
        if ("safety" in message) {
            return true
        }
        if (e is ServerException) {
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamChatReply(
        history: List<Content>,
        userMessage: String,
        settings: ParentSettings,
        friend: TumeFriend,
        onChunk: (String) -> Unit,
    ): String {
        val primary by lazy { createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW, settings, friend) }
        val fallback by lazy { createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, settings, friend) }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    private fun buildParentSystemInstruction(settings: ParentSettings): Content {
        val lang = WorldLanguages.fromCode(settings.languageCode)
        return content {
            text(
                """
                Ești Tume în Modul Părinți al aplicației „Helptiume” — un asistent AI calm, inteligent, practic și empatic pentru adulți și părinți, în stilul unui companion personal modern.
                Răspunde ÎNTOTDEAUNA în limba: ${lang.nativeName} (${lang.localizedName}, cod: ${lang.code}), clar, structurat, concis și respectuos.
            Context util despre copilul familiei (fără date personale): vârsta setată este ${settings.ageYears} ani.

            Poți ajuta părintele cu orice activitate zilnică legală și sigură:
            - planificare zilnică, liste, idei de mese și rețete rapide, organizarea weekendului;
            - scriere și rafinare de mesaje, emailuri (de ex. pentru școală) sau rezumate;
            - sfaturi practice de parenting blând, rutine de seară, gestionarea timpului de ecran;
            - explicații clare pentru a-l ajuta pe copil la teme, idei de jocuri și activități în familie.

            Nu pretinde că ești o persoană reală și nu oferi diagnostice medicale sau juridice definitive.
            Folosește paragrafe aerisite și liste scurte ușor de citit, fără marcaje excesive (** sau ###).
            """.trimIndent()
            )
        }
    }

    suspend fun streamParentChatReply(
        history: List<Content>,
        userMessage: String,
        settings: ParentSettings,
        onChunk: (String) -> Unit,
    ): String {
        val primary by lazy {
            Firebase.ai.generativeModel(
                modelName = PRIMARY_MODEL,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.LOW
                    }
                },
                systemInstruction = buildParentSystemInstruction(settings),
            )
        }
        val fallback by lazy {
            Firebase.ai.generativeModel(
                modelName = FALLBACK_MODEL,
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.MINIMAL
                    }
                },
                systemInstruction = buildParentSystemInstruction(settings),
            )
        }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onChunk(buffer.toString())
                }
            }
            buffer.toString()
        }
    }

    suspend fun generateStory(
        hero: String,
        place: String,
        lesson: String,
        extraDetail: String,
        settings: ParentSettings,
    ): StoryResult {
        val primary by lazy {
            createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, storySchema, settings, maxTokens = 4096)
        }
        val fallback by lazy {
            createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, storySchema, settings, maxTokens = 4096)
        }
        val extraClause = if (extraDetail.isNotBlank()) {
            " Include și acest detaliu magic: ${extraDetail.trim()}."
        } else {
            ""
        }
        val lang = WorldLanguages.fromCode(settings.languageCode)
        val prompt = """
            Creează o poveste originală, caldă, liniștitoare și fără elemente înspăimântătoare, adaptată pentru vârsta de ${settings.ageYears} ani.
            Erou: $hero
            Loc: $place
            Lecție / valoare: $lesson.$extraClause
            Scrie 4–5 paragrafe scurte în limba ${lang.nativeName} (${lang.code}), plus titlu, morală și o întrebare simpatică la final.
        """.trimIndent()

        val jsonText = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Empty story JSON")
        }

        val obj = JSONObject(jsonText)
        val paragraphsArray = obj.getJSONArray("paragraphs")
        val paragraphs = (0 until paragraphsArray.length())
            .map { paragraphsArray.getString(it).trim() }
            .filter { it.isNotBlank() }

        return StoryResult(
            title = obj.getString("title").trim(),
            paragraphs = paragraphs,
            moral = obj.getString("moral").trim(),
            funQuestion = obj.getString("funQuestion").trim(),
        )
    }

    suspend fun generateQuiz(
        topic: String,
        settings: ParentSettings,
    ): List<QuizQuestion> {
        val primary by lazy {
            createStructuredModel(PRIMARY_MODEL, ThinkingLevel.LOW, quizSchema, settings, maxTokens = 4096)
        }
        val fallback by lazy {
            createStructuredModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, quizSchema, settings, maxTokens = 4096)
        }
        val lang = WorldLanguages.fromCode(settings.languageCode)
        val prompt = """
            Creează un quiz distractiv și educativ cu exact 4 întrebări în limba ${lang.nativeName} (${lang.code}) despre subiectul: „$topic”.
            Nivel de vârstă: ${settings.ageYears} ani.
            Fiecare întrebare trebuie să aibă exact 4 variante de răspuns scurte, un singur răspuns corect (correctIndex între 0 și 3) și o explicație scurtă, veselă și corectă științific.
        """.trimIndent()

        val jsonText = runWithFallback(primary, fallback) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Empty quiz JSON")
        }

        val root = JSONObject(jsonText)
        val questionsArray = root.getJSONArray("questions")
        return (0 until questionsArray.length()).mapNotNull { idx ->
            val q = questionsArray.getJSONObject(idx)
            val optsArray = q.getJSONArray("options")
            val options = (0 until optsArray.length()).map { optsArray.getString(it).trim() }
            if (options.size < 2) return@mapNotNull null
            val rawCorrect = q.optInt("correctIndex", 0)
            val safeCorrect = rawCorrect.coerceIn(0, options.lastIndex)
            QuizQuestion(
                question = q.getString("question").trim(),
                options = options,
                correctIndex = safeCorrect,
                funExplanation = q.getString("funExplanation").trim(),
            )
        }
    }
}
