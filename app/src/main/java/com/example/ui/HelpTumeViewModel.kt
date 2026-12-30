package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppMode
import com.example.data.ChatMessage
import com.example.data.HelpTumeAiRepository
import com.example.data.KidColorOption
import com.example.data.KidMood
import com.example.data.KidProfile
import com.example.data.MessageSender
import com.example.data.ParentPreferences
import com.example.data.ParentSettings
import com.example.data.QuizUiState
import com.example.data.RomaniaCounties
import com.example.data.SpeechHelper
import com.example.data.StoryUiState
import com.example.data.TumeFriend
import com.example.data.WorldLanguages
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "HelpTumeVM"

class HelpTumeViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepository = HelpTumeAiRepository()
    private val preferences = ParentPreferences(application)
    private val speechHelper = SpeechHelper(application)

    val settings: StateFlow<ParentSettings> = preferences.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ParentSettings(),
        )

    private val _isPreferencesLoaded = MutableStateFlow(false)
    val isPreferencesLoaded: StateFlow<Boolean> = _isPreferencesLoaded.asStateFlow()

    val speakingId: StateFlow<String?> = speechHelper.speakingId

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome",
                sender = MessageSender.TUME,
                text = application.getString(R.string.chat_welcome),
                friendId = TumeFriend.TUME.id,
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _lastFailedPrompt = MutableStateFlow<String?>(null)

    private val _storyState = MutableStateFlow<StoryUiState>(StoryUiState.Idle)
    val storyState: StateFlow<StoryUiState> = _storyState.asStateFlow()

    private val _quizState = MutableStateFlow<QuizUiState>(QuizUiState.Idle)
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private val conversationHistories = mutableMapOf<String, MutableList<Content>>()
    private val friendMessageLists = mutableMapOf<String, List<ChatMessage>>()

    // Separate adult/parent conversation history so child and parent chats never mix.
    private val _parentChatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "parent_welcome",
                sender = MessageSender.TUME,
                text = application.getString(R.string.parent_mode_welcome),
            )
        )
    )
    val parentChatMessages: StateFlow<List<ChatMessage>> = _parentChatMessages.asStateFlow()

    private val _isParentChatLoading = MutableStateFlow(false)
    val isParentChatLoading: StateFlow<Boolean> = _isParentChatLoading.asStateFlow()

    private val _parentChatError = MutableStateFlow<String?>(null)
    val parentChatError: StateFlow<String?> = _parentChatError.asStateFlow()

    private val _lastFailedParentPrompt = MutableStateFlow<String?>(null)
    private val parentConversationHistory = mutableListOf<Content>()

    init {
        viewModelScope.launch {
            preferences.settingsFlow.collect { loaded ->
                _isPreferencesLoaded.value = true
                speechHelper.setLanguageTag(WorldLanguages.fromCode(loaded.languageCode).bcp47Tag)
                val county = if (loaded.languageCode == "ro") {
                    RomaniaCounties.fromCode(loaded.romaniaCountyCode)
                } else null
                if (county != null) {
                    speechHelper.setRegionalVoiceRhythm(county.region.speechRate, county.region.pitch)
                } else {
                    speechHelper.setRegionalVoiceRhythm(0.95f, 1.06f)
                }
                val resolvedFriend = TumeFriend.TUME
                if (loaded.activeFriend != resolvedFriend) {
                    preferences.setActiveFriend(resolvedFriend)
                }
                if (!friendMessageLists.containsKey(resolvedFriend.id)) {
                    val welcomeText = buildWelcomeFor(resolvedFriend)
                    val initial = listOf(
                        ChatMessage(
                            id = "welcome_${resolvedFriend.id}",
                            sender = MessageSender.TUME,
                            text = welcomeText,
                            friendId = resolvedFriend.id,
                        )
                    )
                    friendMessageLists[resolvedFriend.id] = initial
                    _chatMessages.value = initial
                }
            }
        }
    }

    private fun buildWelcomeFor(friend: TumeFriend): String {
        val app = getApplication<Application>()
        return if (friend == TumeFriend.TUME) {
            app.getString(R.string.chat_welcome)
        } else {
            app.getString(R.string.chat_welcome_friend, friend.displayName, friend.shortIntro)
        }
    }

    fun selectFriend(friend: TumeFriend) {
        val current = settings.value.activeFriend
        // Save current friend's messages
        friendMessageLists[current.id] = _chatMessages.value

        val existing = friendMessageLists[friend.id] ?: listOf(
            ChatMessage(
                id = "welcome_${friend.id}",
                sender = MessageSender.TUME,
                text = buildWelcomeFor(friend),
                friendId = friend.id,
            )
        )
        friendMessageLists[friend.id] = existing
        _chatMessages.value = existing
        _chatError.value = null
        _lastFailedPrompt.value = null
        speechHelper.stop()

        viewModelScope.launch {
            preferences.setActiveFriend(friend)
        }
    }

    fun sendBump(friend: TumeFriend) {
        viewModelScope.launch {
            preferences.recordBump()
        }
    }

    fun updateMood(mood: KidMood) {
        viewModelScope.launch {
            preferences.setMood(mood)
        }
    }

    fun sendMessage(rawText: String, speakReply: Boolean = false) {
        val text = rawText.trim()
        if (text.isEmpty() || _isChatLoading.value) return

        _chatError.value = null
        _lastFailedPrompt.value = null

        val currentSettings = settings.value
        val activeFriend = currentSettings.activeFriend
        val history = conversationHistories.getOrPut(activeFriend.id) { mutableListOf() }

        val userMsgId = UUID.randomUUID().toString()
        val updatedWithUser = _chatMessages.value + ChatMessage(
            id = userMsgId,
            sender = MessageSender.USER,
            text = text,
            friendId = activeFriend.id,
        )
        _chatMessages.value = updatedWithUser
        friendMessageLists[activeFriend.id] = updatedWithUser

        // Local privacy guard: catch phone numbers, emails, or addresses before sending to cloud AI.
        if (currentSettings.privacyGuardEnabled && aiRepository.containsPossiblePrivateInfo(text)) {
            val withNotice = _chatMessages.value + ChatMessage(
                id = UUID.randomUUID().toString(),
                sender = MessageSender.SAFETY_NOTICE,
                text = getApplication<Application>().getString(R.string.chat_privacy_reminder),
                friendId = activeFriend.id,
            )
            _chatMessages.value = withNotice
            friendMessageLists[activeFriend.id] = withNotice
            return
        }

        val streamingMsgId = UUID.randomUUID().toString()
        _isChatLoading.value = true

        viewModelScope.launch {
            try {
                var addedBubble = false
                val replyText = aiRepository.streamChatReply(
                    history = history.toList(),
                    userMessage = text,
                    settings = currentSettings,
                    friend = activeFriend,
                ) { partial ->
                    if (!addedBubble) {
                        addedBubble = true
                        _chatMessages.value = _chatMessages.value + ChatMessage(
                            id = streamingMsgId,
                            sender = MessageSender.TUME,
                            text = partial,
                            friendId = activeFriend.id,
                            isStreaming = true,
                        )
                    } else {
                        _chatMessages.value = _chatMessages.value.map { msg ->
                            if (msg.id == streamingMsgId) msg.copy(text = partial, isStreaming = true)
                            else msg
                        }
                    }
                }

                if (replyText.isNotBlank()) {
                    history.add(content("user") { text(text) })
                    history.add(content("model") { text(replyText) })
                    val finalized = if (!addedBubble) {
                        _chatMessages.value + ChatMessage(
                            id = streamingMsgId,
                            sender = MessageSender.TUME,
                            text = replyText,
                            friendId = activeFriend.id,
                            isStreaming = false,
                        )
                    } else {
                        _chatMessages.value.map { msg ->
                            if (msg.id == streamingMsgId) msg.copy(text = replyText, isStreaming = false)
                            else msg
                        }
                    }
                    _chatMessages.value = finalized
                    friendMessageLists[activeFriend.id] = finalized
                    preferences.addStars(1)
                    if (speakReply) {
                        speechHelper.speakNow(streamingMsgId, replyText)
                    }
                } else {
                    _chatError.value = getApplication<Application>().getString(R.string.chat_empty_error)
                    _lastFailedPrompt.value = text
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat timed out", e)
                removeIncompleteBubble(streamingMsgId)
                _chatError.value = getApplication<Application>().getString(R.string.chat_timeout_error)
                _lastFailedPrompt.value = text
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat failed", e)
                removeIncompleteBubble(streamingMsgId)
                val raw = e.localizedMessage.orEmpty()
                _chatError.value = if (raw.contains("SAFETY", ignoreCase = true)) {
                    "Hai să încercăm să reformulăm întrebarea într-un mod prietenos!"
                } else {
                    raw.ifBlank { getApplication<Application>().getString(R.string.chat_empty_error) }
                }
                _lastFailedPrompt.value = text
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    private fun removeIncompleteBubble(msgId: String) {
        val cleaned = _chatMessages.value.filterNot { it.id == msgId && it.isStreaming }
        _chatMessages.value = cleaned
        friendMessageLists[settings.value.activeFriend.id] = cleaned
    }

    fun retryLastChat() {
        val last = _lastFailedPrompt.value ?: return
        _chatError.value = null
        sendMessage(last)
    }

    fun clearChat() {
        speechHelper.stop()
        val friend = settings.value.activeFriend
        conversationHistories[friend.id]?.clear()
        _chatError.value = null
        _lastFailedPrompt.value = null
        _isChatLoading.value = false
        val welcome = listOf(
            ChatMessage(
                id = "welcome_${friend.id}_${System.currentTimeMillis()}",
                sender = MessageSender.TUME,
                text = buildWelcomeFor(friend),
                friendId = friend.id,
            )
        )
        friendMessageLists[friend.id] = welcome
        _chatMessages.value = welcome
    }

    fun generateStory(hero: String, place: String, lesson: String, extraDetail: String) {
        if (_storyState.value is StoryUiState.Loading) return
        speechHelper.stop()
        _storyState.value = StoryUiState.Loading

        viewModelScope.launch {
            try {
                val story = aiRepository.generateStory(
                    hero = hero,
                    place = place,
                    lesson = lesson,
                    extraDetail = extraDetail,
                    settings = settings.value,
                )
                _storyState.value = StoryUiState.Success(story)
                preferences.addStars(2)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Story timed out", e)
                _storyState.value = StoryUiState.Error(
                    getApplication<Application>().getString(R.string.chat_timeout_error)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Story generation failed", e)
                val raw = e.localizedMessage.orEmpty()
                _storyState.value = StoryUiState.Error(
                    if (raw.contains("SAFETY", ignoreCase = true)) {
                        "Hai să alegem un erou și o aventură prietenoasă și încercăm din nou!"
                    } else {
                        raw.ifBlank { getApplication<Application>().getString(R.string.chat_empty_error) }
                    }
                )
            }
        }
    }

    fun resetStory() {
        speechHelper.stop()
        _storyState.value = StoryUiState.Idle
    }

    fun startQuiz(topic: String) {
        if (_quizState.value is QuizUiState.Loading) return
        speechHelper.stop()
        _quizState.value = QuizUiState.Loading

        viewModelScope.launch {
            try {
                val questions = aiRepository.generateQuiz(topic = topic, settings = settings.value)
                if (questions.isEmpty()) {
                    _quizState.value = QuizUiState.Error(
                        getApplication<Application>().getString(R.string.chat_empty_error)
                    )
                } else {
                    _quizState.value = QuizUiState.Active(topic = topic, questions = questions)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quiz timed out", e)
                _quizState.value = QuizUiState.Error(
                    getApplication<Application>().getString(R.string.chat_timeout_error)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quiz generation failed", e)
                val raw = e.localizedMessage.orEmpty()
                _quizState.value = QuizUiState.Error(
                    if (raw.contains("SAFETY", ignoreCase = true)) {
                        "Hai să alegem alt subiect prietenos pentru quiz!"
                    } else {
                        raw.ifBlank { getApplication<Application>().getString(R.string.chat_empty_error) }
                    }
                )
            }
        }
    }

    fun selectQuizOption(optionIndex: Int) {
        val current = _quizState.value as? QuizUiState.Active ?: return
        if (current.selectedOptionIndex != null) return
        val question = current.questions[current.currentIndex]
        val isCorrect = optionIndex == question.correctIndex
        _quizState.value = current.copy(
            selectedOptionIndex = optionIndex,
            score = if (isCorrect) current.score + 1 else current.score,
        )
    }

    fun nextQuizStep() {
        val current = _quizState.value as? QuizUiState.Active ?: return
        if (current.currentIndex < current.questions.lastIndex) {
            _quizState.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedOptionIndex = null,
            )
        } else {
            val starsEarned = (current.score * 2).coerceAtLeast(1)
            viewModelScope.launch { preferences.addStars(starsEarned) }
            _quizState.value = QuizUiState.Completed(
                topic = current.topic,
                score = current.score,
                total = current.questions.size,
                starsEarned = starsEarned,
            )
        }
    }

    fun resetQuiz() {
        speechHelper.stop()
        _quizState.value = QuizUiState.Idle
    }

    fun toggleSpeak(id: String, text: String) {
        speechHelper.toggleSpeak(id, text)
    }

    fun stopSpeaking() {
        speechHelper.stop()
    }

    fun completeOnboarding(
        profile: KidProfile,
        color: KidColorOption,
        ageYears: Int,
        languageCode: String = "ro",
        romaniaCountyCode: String = "",
    ) {
        speechHelper.setLanguageTag(WorldLanguages.fromCode(languageCode).bcp47Tag)
        val county = if (languageCode == "ro") RomaniaCounties.fromCode(romaniaCountyCode) else null
        if (county != null) {
            speechHelper.setRegionalVoiceRhythm(county.region.speechRate, county.region.pitch)
        }
        viewModelScope.launch {
            preferences.completeOnboarding(profile, color, ageYears, languageCode, romaniaCountyCode)
        }
    }

    fun updateLanguage(languageCode: String) {
        speechHelper.setLanguageTag(WorldLanguages.fromCode(languageCode).bcp47Tag)
        viewModelScope.launch {
            preferences.setLanguageCode(languageCode)
        }
    }

    fun updateRomaniaCounty(countyCode: String) {
        val county = RomaniaCounties.fromCode(countyCode)
        if (county != null) {
            speechHelper.setRegionalVoiceRhythm(county.region.speechRate, county.region.pitch)
        }
        viewModelScope.launch {
            preferences.setRomaniaCountyCode(countyCode)
        }
    }

    fun updateProfileAndColor(profile: KidProfile, color: KidColorOption) {
        viewModelScope.launch {
            preferences.setKidProfileAndColor(profile, color)
        }
    }

    fun updateColor(color: KidColorOption) {
        viewModelScope.launch {
            preferences.setSelectedColor(color)
        }
    }

    fun updateAgeYears(ageYears: Int) {
        viewModelScope.launch { preferences.setAgeYears(ageYears) }
    }

    fun updateNickname(nickname: String) {
        viewModelScope.launch { preferences.setNickname(nickname) }
    }

    fun saveEmergencyContact(
        parentName: String,
        parentPhone: String,
        parentBackupPhone: String,
        childName: String,
        note: String,
    ) {
        viewModelScope.launch {
            preferences.saveEmergencyContact(
                parentName = parentName,
                parentPhone = parentPhone,
                parentBackupPhone = parentBackupPhone,
                childName = childName,
                note = note,
            )
        }
    }

    fun updateShortAnswers(enabled: Boolean) {
        viewModelScope.launch { preferences.setShortAnswersOnly(enabled) }
    }

    fun updatePrivacyGuard(enabled: Boolean) {
        viewModelScope.launch { preferences.setPrivacyGuardEnabled(enabled) }
    }

    fun setAppMode(mode: AppMode) {
        speechHelper.stop()
        viewModelScope.launch {
            preferences.setAppMode(mode)
        }
    }

    fun sendParentMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _isParentChatLoading.value) return

        _parentChatError.value = null
        _lastFailedParentPrompt.value = null

        val userMsgId = UUID.randomUUID().toString()
        _parentChatMessages.value = _parentChatMessages.value + ChatMessage(
            id = userMsgId,
            sender = MessageSender.USER,
            text = text,
        )

        val streamingMsgId = UUID.randomUUID().toString()
        _isParentChatLoading.value = true

        viewModelScope.launch {
            try {
                var addedBubble = false
                val replyText = aiRepository.streamParentChatReply(
                    history = parentConversationHistory.toList(),
                    userMessage = text,
                    settings = settings.value,
                ) { partial ->
                    if (!addedBubble) {
                        addedBubble = true
                        _parentChatMessages.value = _parentChatMessages.value + ChatMessage(
                            id = streamingMsgId,
                            sender = MessageSender.TUME,
                            text = partial,
                            isStreaming = true,
                        )
                    } else {
                        _parentChatMessages.value = _parentChatMessages.value.map { msg ->
                            if (msg.id == streamingMsgId) msg.copy(text = partial, isStreaming = true)
                            else msg
                        }
                    }
                }

                if (replyText.isNotBlank()) {
                    parentConversationHistory.add(content("user") { text(text) })
                    parentConversationHistory.add(content("model") { text(replyText) })
                    if (!addedBubble) {
                        _parentChatMessages.value = _parentChatMessages.value + ChatMessage(
                            id = streamingMsgId,
                            sender = MessageSender.TUME,
                            text = replyText,
                            isStreaming = false,
                        )
                    } else {
                        _parentChatMessages.value = _parentChatMessages.value.map { msg ->
                            if (msg.id == streamingMsgId) msg.copy(text = replyText, isStreaming = false)
                            else msg
                        }
                    }
                } else {
                    _parentChatError.value = getApplication<Application>().getString(R.string.chat_empty_error)
                    _lastFailedParentPrompt.value = text
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Parent chat timed out", e)
                _parentChatMessages.value = _parentChatMessages.value.filterNot {
                    it.id == streamingMsgId && it.isStreaming
                }
                _parentChatError.value = getApplication<Application>().getString(R.string.chat_timeout_error)
                _lastFailedParentPrompt.value = text
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Parent chat failed", e)
                _parentChatMessages.value = _parentChatMessages.value.filterNot {
                    it.id == streamingMsgId && it.isStreaming
                }
                val raw = e.localizedMessage.orEmpty()
                _parentChatError.value = if (raw.contains("SAFETY", ignoreCase = true)) {
                    "Te rog reformulează întrebarea pentru a putea răspunde."
                } else {
                    raw.ifBlank { getApplication<Application>().getString(R.string.chat_empty_error) }
                }
                _lastFailedParentPrompt.value = text
            } finally {
                _isParentChatLoading.value = false
            }
        }
    }

    fun retryLastParentChat() {
        val last = _lastFailedParentPrompt.value ?: return
        _parentChatError.value = null
        sendParentMessage(last)
    }

    fun clearParentChat() {
        speechHelper.stop()
        parentConversationHistory.clear()
        _parentChatError.value = null
        _lastFailedParentPrompt.value = null
        _isParentChatLoading.value = false
        _parentChatMessages.value = listOf(
            ChatMessage(
                id = "parent_welcome_${System.currentTimeMillis()}",
                sender = MessageSender.TUME,
                text = getApplication<Application>().getString(R.string.parent_mode_welcome),
            )
        )
    }

    override fun onCleared() {
        speechHelper.release()
        super.onCleared()
    }
}
