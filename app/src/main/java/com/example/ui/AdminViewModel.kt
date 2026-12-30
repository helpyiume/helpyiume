package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminAccessConfig
import com.example.data.AdminAnnouncement
import com.example.data.AdminMember
import com.example.data.AdminRepository
import com.example.data.PublicProfile
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AdminViewModel(
    val currentUserId: String,
    private val repository: AdminRepository,
) : ViewModel() {

    val isOwner: Boolean = repository.isCurrentUserOwner()

    val isAdmin: StateFlow<Boolean> = repository.observeIsAdmin()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = isOwner,
        )

    val announcement: StateFlow<AdminAnnouncement?> = repository.observeAnnouncement()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null,
        )

    val accessConfig: StateFlow<AdminAccessConfig?> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAccessConfig() else flowOf(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null,
        )

    val adminsList: StateFlow<List<AdminMember>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeAdminsList() else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList(),
        )

    val moderationProfiles: StateFlow<List<PublicProfile>> = isAdmin
        .flatMapLatest { admin ->
            if (admin) repository.observeProfilesForModeration() else flowOf(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList(),
        )

    private val _isClaiming = MutableStateFlow(false)
    val isClaiming: StateFlow<Boolean> = _isClaiming.asStateFlow()

    private val _claimError = MutableStateFlow<String?>(null)
    val claimError: StateFlow<String?> = _claimError.asStateFlow()

    private val _claimSuccess = MutableStateFlow(false)
    val claimSuccess: StateFlow<Boolean> = _claimSuccess.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _panelFeedback = MutableStateFlow<String?>(null)
    val panelFeedback: StateFlow<String?> = _panelFeedback.asStateFlow()

    fun clearFeedback() {
        _panelFeedback.value = null
        _claimError.value = null
    }

    fun claimAdminWithCode(code: String, displayName: String) {
        _claimError.value = null
        _claimSuccess.value = false
        _isClaiming.value = true
        viewModelScope.launch {
            val result = repository.claimAdminWithCode(code, displayName)
            _isClaiming.value = false
            result.fold(
                onSuccess = {
                    _claimSuccess.value = true
                    _panelFeedback.value = "Acces de administrator activat!"
                },
                onFailure = {
                    _claimError.value = it.localizedMessage
                        ?: "Cod incorect sau dezactivat."
                },
            )
        }
    }

    fun saveAdminCode(code: String, enabled: Boolean) {
        _isBusy.value = true
        viewModelScope.launch {
            val result = repository.saveAdminCode(code, enabled)
            _isBusy.value = false
            _panelFeedback.value = result.fold(
                onSuccess = { "Codul secret de administrator a fost salvat în siguranță!" },
                onFailure = { it.localizedMessage ?: "Nu am putut salva codul." },
            )
        }
    }

    fun toggleCodeEnabled(enabled: Boolean) {
        val current = accessConfig.value ?: return
        _isBusy.value = true
        viewModelScope.launch {
            val result = repository.setAdminCodeEnabled(current, enabled)
            _isBusy.value = false
            _panelFeedback.value = result.fold(
                onSuccess = {
                    if (enabled) "Codul de administrator este acum activ."
                    else "Codul de administrator a fost blocat temporar."
                },
                onFailure = { it.localizedMessage ?: "Nu am putut actualiza starea codului." },
            )
        }
    }

    fun saveAnnouncement(message: String, active: Boolean) {
        _isBusy.value = true
        viewModelScope.launch {
            val result = repository.saveAnnouncement(message, active)
            _isBusy.value = false
            _panelFeedback.value = result.fold(
                onSuccess = {
                    if (active && message.isNotBlank()) "Anunțul global a fost publicat!"
                    else "Anunțul global a fost ascuns."
                },
                onFailure = { it.localizedMessage ?: "Nu am putut salva anunțul." },
            )
        }
    }

    fun deleteProfile(userId: String, displayName: String) {
        viewModelScope.launch {
            val result = repository.deleteUserProfile(userId)
            _panelFeedback.value = result.fold(
                onSuccess = { "Profilul „$displayName” a fost eliminat." },
                onFailure = { it.localizedMessage ?: "Nu am putut șterge profilul." },
            )
        }
    }

    fun revokeAdmin(userId: String, displayName: String) {
        viewModelScope.launch {
            val result = repository.revokeAdmin(userId)
            _panelFeedback.value = result.fold(
                onSuccess = { "Accesul admin pentru „$displayName” a fost revocat." },
                onFailure = { it.localizedMessage ?: "Nu am putut revoca accesul." },
            )
        }
    }
}
