package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.data.Friendship
import com.example.data.KidMood
import com.example.data.ParentSettings
import com.example.data.PublicProfile
import com.example.data.SocialUiState
import com.example.data.UsernameRules
import com.example.ui.components.ChoiceChipPill

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BumpProfileCard(
    settings: ParentSettings,
    myProfileState: SocialUiState<PublicProfile?>,
    isSaving: Boolean,
    onSelectMood: (KidMood) -> Unit,
    onSaveProfile: (displayName: String, username: String, statusText: String) -> Unit,
) {
    val existing = (myProfileState as? SocialUiState.Success)?.data
    var isEditing by rememberSaveable(existing == null) { mutableStateOf(existing == null) }
    var showOptionalFields by rememberSaveable { mutableStateOf(false) }
    var displayNameDraft by rememberSaveable(existing?.displayName) {
        mutableStateOf(existing?.displayName ?: settings.nickname)
    }
    var usernameDraft by rememberSaveable(existing?.username) {
        mutableStateOf(existing?.username.orEmpty())
    }
    var statusDraft by rememberSaveable(existing?.statusText) {
        mutableStateOf(existing?.statusText.orEmpty())
    }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        when (myProfileState) {
            is SocialUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }
            is SocialUiState.Error -> {
                Text(
                    text = myProfileState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp),
                )
            }
            is SocialUiState.Success -> {
                if (!isEditing && existing != null) {
                    val accent = existing.resolvedColor().primaryColor
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = existing.displayName.firstOrNull()?.uppercase() ?: "H",
                                style = MaterialTheme.typography.titleLarge,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = existing.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = existing.resolvedTier().label,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                            )
                            if (existing.statusText.isNotBlank()) {
                                Text(
                                    text = existing.statusText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else if (existing.username.isNotBlank()) {
                                Text(
                                    text = "@${existing.username}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(
                            onClick = { isEditing = true },
                            modifier = Modifier.testTag("bump_edit_profile_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Editează profilul",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = if (existing == null) "Creează-ți profilul Bump" else "Editează profilul Bump",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Pune-ți doar numele ca să te poată găsi prietenii reali pe Bump. Restul datelor sunt opționale.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedTextField(
                            value = displayNameDraft,
                            onValueChange = {
                                displayNameDraft = it.take(30)
                                localError = null
                            },
                            label = { Text("Numele tău") },
                            placeholder = { Text("Ex: Alex, Mara, Andrei") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bump_display_name_input"),
                            shape = RoundedCornerShape(14.dp),
                        )

                        TextButton(
                            onClick = { showOptionalFields = !showOptionalFields },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("bump_optional_toggle"),
                        ) {
                            Text(
                                text = if (showOptionalFields) {
                                    "Ascunde datele opționale"
                                } else {
                                    "Adaugă alte date (opțional)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = if (showOptionalFields) {
                                    Icons.Rounded.ExpandLess
                                } else {
                                    Icons.Rounded.ExpandMore
                                },
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        AnimatedVisibility(visible = showOptionalFields) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = statusDraft,
                                    onValueChange = { statusDraft = it.take(60) },
                                    label = { Text("Status scurt (opțional)") },
                                    placeholder = { Text("Ex: Liber după școală") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("bump_status_input"),
                                    shape = RoundedCornerShape(14.dp),
                                )
                                OutlinedTextField(
                                    value = usernameDraft,
                                    onValueChange = { usernameDraft = it.take(24) },
                                    label = { Text("@username (opțional)") },
                                    placeholder = { Text("Se generează automat dacă îl lași gol") },
                                    singleLine = true,
                                    supportingText = {
                                        Text("Folosește-l doar dacă vrei un nume unic separat.")
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("bump_username_input"),
                                    shape = RoundedCornerShape(14.dp),
                                )
                                Text(
                                    text = "Starea ta (opțional)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    KidMood.entries.forEach { mood ->
                                        ChoiceChipPill(
                                            label = mood.label,
                                            selected = settings.mood == mood,
                                            onClick = { onSelectMood(mood) },
                                            selectedColor = mood.color,
                                            modifier = Modifier.testTag("mood_${mood.id}"),
                                        )
                                    }
                                }
                            }
                        }

                        if (localError != null) {
                            Text(
                                text = localError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (existing != null) {
                                OutlinedButton(
                                    onClick = { isEditing = false },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text("Anulează")
                                }
                            }
                            Button(
                                onClick = {
                                    val cleanDisplay = displayNameDraft.trim()
                                    val cleanHandle = if (usernameDraft.isBlank()) {
                                        ""
                                    } else {
                                        UsernameRules.normalizeUsername(usernameDraft)
                                    }
                                    when {
                                        !UsernameRules.isValidDisplayName(cleanDisplay) ->
                                            localError = "Numele trebuie să aibă între 2 și 30 caractere."
                                        cleanHandle.isNotEmpty() && !UsernameRules.isValidUsername(cleanHandle) ->
                                            localError = "Username opțional invalid (3–24 litere mici, cifre, _ sau .)."
                                        else -> {
                                            localError = null
                                            onSaveProfile(cleanDisplay, cleanHandle, statusDraft.trim())
                                            isEditing = false
                                        }
                                    }
                                },
                                enabled = !isSaving,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("bump_save_profile_button"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                if (isSaving) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Text(if (existing == null) "Salvează numele" else "Actualizează")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BumpFriendSearchCard(
    currentUserId: String,
    friendships: List<Friendship>,
    searchResults: List<PublicProfile>,
    isSearching: Boolean,
    hasProfile: Boolean,
    onSearch: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSendRequest: (PublicProfile) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var searchedOnce by rememberSaveable { mutableStateOf(false) }

    val triggerSearch = {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty() && hasProfile) {
            searchedOnce = true
            onSearch(trimmed)
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "Caută prieteni după nume",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it.take(30)
                        if (query.isBlank()) {
                            searchedOnce = false
                            onClearSearch()
                        }
                    },
                    placeholder = { Text("Scrie numele prietenului…") },
                    singleLine = true,
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Search,
                    ),
                    keyboardActions = KeyboardActions(onSearch = { triggerSearch() }),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bump_search_input"),
                    shape = RoundedCornerShape(14.dp),
                )
                Button(
                    onClick = triggerSearch,
                    enabled = query.isNotBlank() && !isSearching && hasProfile,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("bump_search_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    if (isSearching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("Caută")
                    }
                }
            }

            if (!hasProfile) {
                Text(
                    text = "Salvează întâi numele tău de mai sus ca să poți căuta și adăuga prieteni.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (searchedOnce && !isSearching && searchResults.isEmpty()) {
                Text(
                    text = "Nu am găsit niciun prieten cu „$query”. Verifică numele și încearcă din nou.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            searchResults.forEach { profile ->
                val rel = friendships.firstOrNull { it.otherUserId(currentUserId) == profile.userId }
                val accent = profile.resolvedColor().primaryColor
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = profile.displayName.firstOrNull()?.uppercase() ?: "?",
                                style = MaterialTheme.typography.titleMedium,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = buildString {
                                    append(profile.resolvedTier().label)
                                    if (profile.statusText.isNotBlank()) {
                                        append(" • ")
                                        append(profile.statusText)
                                    } else if (profile.username.isNotBlank()) {
                                        append(" • @")
                                        append(profile.username)
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        when {
                            rel?.isAccepted() == true -> {
                                Text(
                                    text = "Prieten",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent,
                                )
                            }
                            rel != null -> {
                                Text(
                                    text = "Cerere",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            else -> {
                                Button(
                                    onClick = { onSendRequest(profile) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("bump_add_${profile.userId}"),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAdd,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Adaugă")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RealFriendCard(
    currentUserId: String,
    friendship: Friendship,
    onAccept: () -> Unit,
    onRemove: () -> Unit,
    onBump: () -> Unit,
    onOpenChat: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val otherName = friendship.otherName(currentUserId)
    val accent = friendship.otherColor(currentUserId).primaryColor
    val isIncoming = friendship.isIncomingPending(currentUserId)
    val isOutgoing = friendship.isOutgoingPending(currentUserId)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (friendship.isAccepted()) Modifier.clickable { onOpenChat() }
                else Modifier
            )
            .testTag("real_friend_card_${friendship.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = otherName.firstOrNull()?.uppercase() ?: "P",
                        style = MaterialTheme.typography.titleMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = otherName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = when {
                            isIncoming -> "Ți-a trimis o cerere de prietenie"
                            isOutgoing -> "Cerere trimisă • așteaptă accept"
                            !friendship.lastMessageText.isNullOrBlank() -> friendship.lastMessageText.orEmpty()
                            else -> "${friendship.bumpCount} Bump-uri împreună"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("real_friend_remove_${friendship.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Șterge",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (isIncoming) {
                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("real_friend_accept_${friendship.id}"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Acceptă cererea")
                }
            } else if (friendship.isAccepted()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onBump()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("real_friend_bump_${friendship.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Bump (${friendship.bumpCount})")
                    }
                    OutlinedButton(
                        onClick = onOpenChat,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("real_friend_chat_${friendship.id}"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.5f)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChatBubble,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chat", color = accent)
                    }
                }
            }
        }
    }
}
