package com.example.data

import androidx.compose.ui.graphics.Color

enum class KidProfile(val id: String, val label: String) {
    BOY(id = "boy", label = "Băiat"),
    GIRL(id = "girl", label = "Fată");

    companion object {
        fun fromId(id: String?): KidProfile? = entries.firstOrNull { it.id == id }
    }
}

enum class AppMode(val id: String) {
    CHILD("child"),
    PARENT("parent");

    companion object {
        fun fromId(id: String?): AppMode = entries.firstOrNull { it.id == id } ?: CHILD
    }
}

/**
 * Age-tier subcategories inspired by modern youth apps:
 *  - KIDS (4–9): Friendly, playful, simple vocabulary
 *  - JUNIOR (10–13): Modern, smart, balanced tone
 *  - TEENS_14_PLUS (14–17): Clean, mature, respectful AI companion (still minor-safe)
 */
enum class AgeTier(
    val id: String,
    val badgeTitle: String,
    val label: String,
    val subtitle: String,
    val rangeLabel: String,
    val defaultAge: Int,
    val ageRange: IntRange,
) {
    KIDS(
        id = "kids",
        badgeTitle = "Helptiume Copii",
        label = "Copii",
        subtitle = "Explicații simple, povești și quiz-uri",
        rangeLabel = "Sub 10 ani",
        defaultAge = 8,
        ageRange = 4..9,
    ),
    JUNIOR(
        id = "junior",
        badgeTitle = "Helptiume Copii 10+",
        label = "Copii 10+",
        subtitle = "Teme, curiozități, idei și prieteni Bump",
        rangeLabel = "10–13 ani",
        defaultAge = 12,
        ageRange = 10..13,
    ),
    TEENS_14_PLUS(
        id = "teens",
        badgeTitle = "Helptiume Adolescenți",
        label = "Adolescenți",
        subtitle = "Study coach, proiecte și chat cu prietenii",
        rangeLabel = "14+ ani",
        defaultAge = 15,
        ageRange = 14..17,
    );

    companion object {
        fun fromAge(ageYears: Int): AgeTier = when {
            ageYears <= 9 -> KIDS
            ageYears <= 13 -> JUNIOR
            else -> TEENS_14_PLUS
        }
    }
}

enum class KidMood(
    val id: String,
    val label: String,
    val colorHex: Long,
) {
    HAPPY("happy", "Bine", 0xFFF59E0B),
    CURIOUS("curious", "Curios", 0xFF2563EB),
    STUDY("study", "La teme", 0xFF16A36E),
    CALM("calm", "Chill", 0xFF0D9488),
    CREATIVE("creative", "Creativ", 0xFF7C3AED),
    TIRED("tired", "Obosit", 0xFFDB2777);

    val color: Color get() = Color(colorHex)

    companion object {
        fun fromId(id: String?): KidMood = entries.firstOrNull { it.id == id } ?: HAPPY
    }
}

enum class TumeFriend(
    val id: String,
    val displayName: String,
    val roleLabel: String,
    val statusBubble: String,
    val shortIntro: String,
    val colorHex: Long,
    val personaGuidance: String,
) {
    TUME(
        id = "tume",
        displayName = "Tume",
        roleLabel = "Asistent principal",
        statusBubble = "Online • Gata de idei",
        shortIntro = "Te ajut la teme, întrebări, proiecte și orice vrei să afli.",
        colorHex = 0xFF2563EB,
        personaGuidance = "Ești Tume, asistentul AI principal din aplicația Helptiume. Ești clar, inteligent, prietenos și adaptat exact vârstei utilizatorului.",
    ),
    LUNA(
        id = "luna",
        displayName = "Luna",
        roleLabel = "Scriere & povești",
        statusBubble = "Idei creative",
        shortIntro = "Scriem povești, scenarii, compuneri și texte originale.",
        colorHex = 0xFF7C3AED,
        personaGuidance = "Ești Luna, partenera de scriere creativă și povești din gașca Helptiume. Ajuți cu idei de povești, compuneri, personaje și texte expresive.",
    ),
    ZAPPY(
        id = "zappy",
        displayName = "Zappy",
        roleLabel = "Știință & tech",
        statusBubble = "Mod explorare",
        shortIntro = "Fizică, biologie, spațiu, tehnologie și experimente faine.",
        colorHex = 0xFF0891B2,
        personaGuidance = "Ești Zappy, expertul în știință, tehnologie, spațiu și natură din Helptiume. Explici lucrurile clar, logic și captivant.",
    ),
    MILO(
        id = "milo",
        displayName = "Milo",
        roleLabel = "Ghicitori & trivia",
        statusBubble = "Provocare rapidă",
        shortIntro = "Quiz-uri fulger, ghicitori inteligente și jocuri de cuvinte.",
        colorHex = 0xFFEA580C,
        personaGuidance = "Ești Milo, tipul amuzant și isteț din Helptiume. Oferi ghicitori inteligente, provocări trivia, jocuri de logică și glume curate.",
    ),
    SORA(
        id = "sora",
        displayName = "Sora",
        roleLabel = "Focus & relaxare",
        statusBubble = "Spațiu calm",
        shortIntro = "Planificare fără stres, organizare, idei de hobby și relaxare.",
        colorHex = 0xFF059669,
        personaGuidance = "Ești Sora, partenera calmă de focus și organizare din Helptiume. Ajuți cu rutine de studiu, managementul timpului, respirație și claritate mentală.",
    );

    val accentColor: Color get() = Color(colorHex)

    companion object {
        fun fromId(id: String?): TumeFriend = entries.firstOrNull { it.id == id } ?: TUME
    }
}

/**
 * Full modern 20-color palette available to EVERYONE (boys and girls alike!).
 */
enum class KidColorOption(
    val id: String,
    val label: String,
    val primaryHex: Long,
    val primaryDarkHex: Long,
    val containerHex: Long,
    val onContainerHex: Long,
    val darkPrimaryHex: Long,
    val darkContainerHex: Long,
    val accentHex: Long,
) {
    GOOGLE_BLUE("google_blue", "Albastru", 0xFF1A73E8, 0xFF1557B0, 0xFFDCE8FC, 0xFF0B3573, 0xFF8AB4F8, 0xFF1B3A6B, 0xFF4285F4),
    ROYAL_BLUE("royal_blue", "Cobalt", 0xFF2563EB, 0xFF1D4ED8, 0xFFDBEAFE, 0xFF132D75, 0xFF93C5FD, 0xFF17316B, 0xFF60A5FA),
    NAVY("navy", "Bleumarin", 0xFF1E3A8A, 0xFF172554, 0xFFDCE3F7, 0xFF0F1D4A, 0xFF93A8E8, 0xFF192854, 0xFF3B5CCC),
    INDIGO("indigo", "Indigo", 0xFF4F46E5, 0xFF3730A3, 0xFFE3E2FF, 0xFF1E1B63, 0xFFA5B4FC, 0xFF27246B, 0xFF818CF8),
    VIOLET("violet", "Violet", 0xFF7C3AED, 0xFF5B21B6, 0xFFECE3FF, 0xFF351370, 0xFFC4B5FD, 0xFF3B1F70, 0xFFA78BFA),
    PURPLE("purple", "Mov", 0xFF9333EA, 0xFF7E22CE, 0xFFF3E2FF, 0xFF430F6E, 0xFFD8B4FE, 0xFF451C6B, 0xFFC084FC),
    FUCHSIA("fuchsia", "Fucsia", 0xFFC026D3, 0xFFA21CAF, 0xFFFAE3FF, 0xFF580D61, 0xFFF0ABFC, 0xFF541C5C, 0xFFE879F9),
    PINK("pink", "Roz", 0xFFDB2777, 0xFFBE185D, 0xFFFFE0EE, 0xFF610C32, 0xFFF9A8D4, 0xFF5C1938, 0xFFF472B6),
    ROSE("rose", "Zmeură", 0xFFE11D48, 0xFFBE123C, 0xFFFFE1E7, 0xFF61081E, 0xFFFDA4AF, 0xFF5E1929, 0xFFFB7185),
    RED("red", "Roșu", 0xFFDC2626, 0xFFB91C1C, 0xFFFEE2E2, 0xFF610F0F, 0xFFFCA5A5, 0xFF5E1C1C, 0xFFEF4444),
    CORAL("coral", "Coral", 0xFFF05A4A, 0xFFC73D2F, 0xFFFFE4E0, 0xFF631910, 0xFFFFA59A, 0xFF5E221B, 0xFFFB7C6D),
    ORANGE("orange", "Portocaliu", 0xFFEA580C, 0xFFC2410C, 0xFFFFE6D5, 0xFF5C2105, 0xFFFDBA74, 0xFF5A2910, 0xFFFB923C),
    AMBER("amber", "Chihlimbar", 0xFFD97706, 0xFFB45309, 0xFFFEF0C7, 0xFF573000, 0xFFFCD34D, 0xFF543908, 0xFFFBBF24),
    GOLD("gold", "Galben", 0xFFCA8A04, 0xFFA16207, 0xFFFEF6C3, 0xFF4F3400, 0xFFFDE047, 0xFF4A3D06, 0xFFEAB308),
    LIME("lime", "Lime", 0xFF65A30D, 0xFF4D7C0F, 0xFFE7F7CC, 0xFF284204, 0xFFBEF264, 0xFF2D420A, 0xFF84CC16),
    GREEN("green", "Verde", 0xFF16A34A, 0xFF15803D, 0xFFD8F7E3, 0xFF07421D, 0xFF86EFAC, 0xFF0F4524, 0xFF22C55E),
    EMERALD("emerald", "Smarald", 0xFF059669, 0xFF047857, 0xFFD1FAE5, 0xFF05422F, 0xFF6EE7B7, 0xFF0A4231, 0xFF10B981),
    TEAL("teal", "Turcoaz", 0xFF0D9488, 0xFF0F766E, 0xFFCCFBF1, 0xFF06423D, 0xFF5EEAD4, 0xFF0D423E, 0xFF14B8A6),
    CYAN("cyan", "Cyan", 0xFF0891B2, 0xFF0E7490, 0xFFCFFAFE, 0xFF063C4D, 0xFF67E8F9, 0xFF0C3F4D, 0xFF06B6D4),
    SLATE("slate", "Grafit", 0xFF475569, 0xFF334155, 0xFFE2E8F0, 0xFF1E293B, 0xFFCBD5E1, 0xFF283345, 0xFF64748B);

    val primaryColor: Color get() = Color(primaryHex)
    val primaryDarkColor: Color get() = Color(primaryDarkHex)
    val containerColor: Color get() = Color(containerHex)
    val onContainerColor: Color get() = Color(onContainerHex)
    val darkPrimaryColor: Color get() = Color(darkPrimaryHex)
    val darkContainerColor: Color get() = Color(darkContainerHex)
    val accentColor: Color get() = Color(accentHex)

    companion object {
        val allColors: List<KidColorOption> = entries.toList()

        fun defaultFor(profile: KidProfile): KidColorOption =
            if (profile == KidProfile.GIRL) PINK else GOOGLE_BLUE

        fun fromId(id: String?): KidColorOption =
            entries.firstOrNull { it.id == id } ?: GOOGLE_BLUE
    }
}

enum class MessageSender { USER, TUME, SAFETY_NOTICE }

data class ChatMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val friendId: String = TumeFriend.TUME.id,
    val isStreaming: Boolean = false,
)

data class ParentSettings(
    val ageYears: Int = 12,
    val nickname: String = "",
    val shortAnswersOnly: Boolean = false,
    val privacyGuardEnabled: Boolean = true,
    val totalStars: Int = 0,
    val totalBumps: Int = 0,
    val mood: KidMood = KidMood.HAPPY,
    val activeFriend: TumeFriend = TumeFriend.TUME,
    val hasCompletedOnboarding: Boolean = false,
    val kidProfile: KidProfile = KidProfile.BOY,
    val selectedColor: KidColorOption = KidColorOption.GOOGLE_BLUE,
    val appMode: AppMode = AppMode.CHILD,
    val languageCode: String = "ro",
    val romaniaCountyCode: String = "",
    val parentName: String = "",
    val parentPhone: String = "",
    val parentBackupPhone: String = "",
    val parentEmergencyNote: String = "",
) {
    val ageTier: AgeTier get() = AgeTier.fromAge(ageYears)

    val ageGuidanceText: String
        get() = when (ageTier) {
            AgeTier.KIDS -> "Categorie Helptiume Copii ($ageYears ani, sub 10): folosește propoziții simple, scurte, calde și exemple vizuale clare."
            AgeTier.JUNIOR -> "Categorie Helptiume Copii 10+ ($ageYears ani): ton modern, prietenos și inteligent (nu copilăros!). Oferă explicații clare, exemple reale și idei practice."
            AgeTier.TEENS_14_PLUS -> "Categorie Helptiume Adolescenți 14+ ($ageYears ani): ton natural, matur, direct și respectuos, ca o aplicație modernă de productivitate și învățare (zero limbaj copilăros!). Păstrează totul sigur pentru minori."
        }
}

data class StoryResult(
    val title: String,
    val paragraphs: List<String>,
    val moral: String,
    val funQuestion: String,
)

sealed interface StoryUiState {
    data object Idle : StoryUiState
    data object Loading : StoryUiState
    data class Success(val story: StoryResult) : StoryUiState
    data class Error(val message: String) : StoryUiState
}

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val funExplanation: String,
)

sealed interface QuizUiState {
    data object Idle : QuizUiState
    data object Loading : QuizUiState
    data class Active(
        val topic: String,
        val questions: List<QuizQuestion>,
        val currentIndex: Int = 0,
        val selectedOptionIndex: Int? = null,
        val score: Int = 0,
    ) : QuizUiState
    data class Completed(
        val topic: String,
        val score: Int,
        val total: Int,
        val starsEarned: Int,
    ) : QuizUiState
    data class Error(val message: String) : QuizUiState
}

object KidsPrompts {
    fun quickIdeasFor(tier: AgeTier): List<String> = when (tier) {
        AgeTier.KIDS -> listOf(
            "De ce este cerul albastru?",
            "Cum dorm delfinii în ocean?",
            "Explică fracțiile cu pizza",
            "Spune-mi o ghicitoare simpatică",
            "Cum fac albinele miere?",
        )
        AgeTier.JUNIOR -> listOf(
            "Explică simplu cum funcționează găurile negre",
            "Idee de proiect fain pentru biologie",
            "Cum pot învăța mai repede la istorie?",
            "Dă-mi o ghicitoare de logică mai grea",
            "Top 5 curiozități despre tehnologie",
        )
        AgeTier.TEENS_14_PLUS -> listOf(
            "Fă-mi un plan eficient de învățat pentru test",
            "Explică funcțiile matematice pas cu pas",
            "Ajută-mă cu structura unui eseu bun",
            "Idei de proiecte cool de programare sau design",
            "Cum să îmi organizez mai bine timpul zilnic?",
        )
    }

    val storyHeroes = listOf(
        "Un explorator curios",
        "Un astronaut tânăr",
        "Un detectiv isteț",
        "Un robot inventator",
        "Un călător în timp",
        "O echipă de prieteni",
    )

    val storyPlaces = listOf(
        "Orașul viitorului",
        "Stația orbitală",
        "Insula misterioasă",
        "Biblioteca secretă",
        "Adâncurile oceanului",
    )

    val storyLessons = listOf(
        "Curiozitate",
        "Încredere în sine",
        "Lucru în echipă",
        "Perseverență",
        "Empatie",
    )

    fun quizTopicsFor(tier: AgeTier): List<String> = when (tier) {
        AgeTier.KIDS -> listOf(
            "Animale",
            "Spațiu și planete",
            "Natură și plante",
            "Știință ușoară",
            "Geografie",
            "Corpul uman",
            "Matematică distractivă",
            "Invenții celebre",
        )
        AgeTier.JUNIOR -> listOf(
            "Știință & Fizică",
            "Astronomie",
            "Tehnologie & AI",
            "Geografie mondială",
            "Istorie antică",
            "Logică și matematică",
            "Natură și ecosisteme",
            "Cultură generală",
        )
        AgeTier.TEENS_14_PLUS -> listOf(
            "Tehnologie & Coding",
            "Cultură generală",
            "Psihologie & Focus",
            "Istorie modernă",
            "Știință & Univers",
            "Geografie globală",
            "Logică & Strategie",
            "Limbă și literatură",
        )
    }
}

object ParentPrompts {
    val quickIdeas = listOf(
        "Idei rapide de cină sănătoasă",
        "Cum explic înmulțirea cu 7 pe înțelesul copilului?",
        "Rutină calmă de seară fără ecrane",
        "Plan de weekend în familie",
        "Mesaj politicos pentru doamna învățătoare",
    )
}
