package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AgeTier
import com.example.data.FriendMessage
import com.example.data.Friendship
import com.example.data.KidColorOption
import com.example.data.KidMood
import com.example.data.PublicProfile
import com.example.data.SocialRepository
import com.example.data.SocialUiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SocialViewModel(
    val currentUserId: String,
    private val repository: SocialRepository,
) : ViewModel() {

    val myProfileState: StateFlow<SocialUiState<PublicProfile?>> =
        repository.observeMyProfile()
            .map<PublicProfile?, SocialUiState<PublicProfile?>> { SocialUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                emit(SocialUiState.Error(root.message ?: "Nu s-a putut încărca profilul."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = SocialUiState.Loading,
            )

    val friendshipsState: StateFlow<SocialUiState<List<Friendship>>> =
        repository.observeFriendships()
            .map<List<Friendship>, SocialUiState<List<Friendship>>> { SocialUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                emit(SocialUiState.Error(root.message ?: "Nu s-au putut încărca prietenii."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = SocialUiState.Loading,
            )

    private val _activeFriendshipId = MutableStateFlow<String?>(null)
    val activeFriendshipId: StateFlow<String?> = _activeFriendshipId.asStateFlow()

    val messagesState: StateFlow<SocialUiState<List<FriendMessage>>> =
        _activeFriendshipId
            .flatMapLatest { fId ->
                if (fId.isNullOrBlank()) {
                    flowOf(SocialUiState.Success(emptyList()))
                } else {
                    repository.observeMessages(fId)
                        .map<List<FriendMessage>, SocialUiState<List<FriendMessage>>> {
                            SocialUiState.Success(it)
                        }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val root = firestoreError ?: error
                            emit(SocialUiState.Error(root.message ?: "Nu s-au putut încărca mesajele."))
                        }
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = SocialUiState.Success(emptyList()),
            )

    private val _searchResults = MutableStateFlow<List<PublicProfile>>(emptyList())
    val searchResults: StateFlow<List<PublicProfile>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    private val _isSendingMessage = MutableStateFlow(false)
    val isSendingMessage: StateFlow<Boolean> = _isSendingMessage.asStateFlow()

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun saveProfile(
        displayName: String,
        username: String = "",
        ageTier: AgeTier,
        colorOption: KidColorOption,
        mood: KidMood,
        statusText: String = "",
    ) {
        val currentProfile = (myProfileState.value as? SocialUiState.Success)?.data
        _isSavingProfile.value = true
        viewModelScope.launch {
            val result = repository.saveProfile(
                displayName = displayName,
                rawUsername = username,
                ageTier = ageTier,
                colorOption = colorOption,
                mood = mood,
                statusText = statusText,
                isExisting = currentProfile != null,
                existingUsername = currentProfile?.username,
            )
            _isSavingProfile.value = false
            _feedbackMessage.value = result.fold(
                onSuccess = { "Profilul tău Bump a fost salvat!" },
                onFailure = { it.localizedMessage ?: "Nu am putut salva profilul." },
            )
        }
    }

    fun clearSearch() {
        _searchResults.value = emptyList()
    }

    fun searchFriends(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _searchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _isSearching.value = true
            val result = repository.searchProfilesByName(trimmed)
            _isSearching.value = false
            result.fold(
                onSuccess = { _searchResults.value = it },
                onFailure = {
                    _searchResults.value = emptyList()
                    _feedbackMessage.value = it.localizedMessage ?: "Căutarea a eșuat."
                },
            )
        }
    }

    fun sendFriendRequest(target: PublicProfile) {
        val myProfile = (myProfileState.value as? SocialUiState.Success)?.data ?: run {
            _feedbackMessage.value = "Creează-ți întâi profilul Bump."
            return
        }
        viewModelScope.launch {
            val result = repository.sendFriendRequest(myProfile, target)
            _feedbackMessage.value = result.fold(
                onSuccess = { "Cerere trimisă către ${target.displayName}!" },
                onFailure = { it.localizedMessage ?: "Nu am putut trimite cererea." },
            )
        }
    }

    fun acceptRequest(friendship: Friendship) {
        val myProfile = (myProfileState.value as? SocialUiState.Success)?.data ?: return
        viewModelScope.launch {
            val result = repository.acceptFriendRequest(friendship, myProfile)
            _feedbackMessage.value = result.fold(
                onSuccess = { "Tu și ${friendship.otherName(currentUserId)} sunteți acum prieteni!" },
                onFailure = { it.localizedMessage ?: "Nu am putut accepta cererea." },
            )
        }
    }

    fun removeFriendship(friendship: Friendship) {
        viewModelScope.launch {
            val result = repository.removeFriendship(friendship.id)
            if (result.isSuccess && _activeFriendshipId.value == friendship.id) {
                _activeFriendshipId.value = null
            }
            _feedbackMessage.value = result.fold(
                onSuccess = { "Prietenie eliminată." },
                onFailure = { it.localizedMessage ?: "Nu am putut elimina cererea." },
            )
        }
    }

    fun sendBump(friendship: Friendship) {
        val myProfile = (myProfileState.value as? SocialUiState.Success)?.data ?: return
        viewModelScope.launch {
            val result = repository.sendBumpToFriend(friendship, myProfile)
            _feedbackMessage.value = result.fold(
                onSuccess = { "Bump trimis către ${friendship.otherName(currentUserId)}!" },
                onFailure = { it.localizedMessage ?: "Nu am putut trimite Bump." },
            )
        }
    }

    fun openFriendChat(friendshipId: String) {
        _activeFriendshipId.value = friendshipId
    }

    fun closeFriendChat() {
        _activeFriendshipId.value = null
    }

    fun sendMessage(friendship: Friendship, text: String) {
        val myProfile = (myProfileState.value as? SocialUiState.Success)?.data ?: return
        _isSendingMessage.value = true
        viewModelScope.launch {
            val result = repository.sendFriendMessage(friendship, myProfile, text)
            _isSendingMessage.value = false
            result.onFailure {
                _feedbackMessage.value = it.localizedMessage ?: "Mesajul nu a putut fi trimis."
            }
        }
    }
}
