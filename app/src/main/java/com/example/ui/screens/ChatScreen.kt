package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppMode
import com.example.data.ChatMessage
import com.example.data.MessageSender
import com.example.data.TumeFriend
import com.example.data.VoiceInputHelper
import com.example.data.VoiceUiState
import com.example.data.WorldLanguages
import com.example.ui.components.AnimatedThinkingDots
import com.example.ui.components.FriendlyErrorCard
import com.example.ui.components.MascotAvatar
import com.example.ui.components.ModeTogglePill
import com.example.ui.components.isEmergencyVoiceCommand

@Composable
fun ChatScreen(
    activeFriend: TumeFriend,
    ageYears: Int,
    languageCode: String = "ro",
    messages: List<ChatMessage>,
    isLoading: Boolean,
    errorMessage: String?,
    speakingId: String?,
    onSendMessage: (String) -> Unit,
    onSendVoiceMessage: (String) -> Unit = onSendMessage,
    onTriggerSos: () -> Unit = {},
    onRetry: () -> Unit,
    onClearChat: () -> Unit,
    onOpenFriends: () -> Unit,
    onSwitchMode: (AppMode) -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val voiceHelper = remember(context) { VoiceInputHelper(context) }
    val voiceState by voiceHelper.state.collectAsStateWithLifecycle()
    val currentLanguage = remember(languageCode) { WorldLanguages.fromCode(languageCode) }
    var permissionDeniedNotice by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(voiceHelper) {
        onDispose { voiceHelper.stopListening() }
    }

    val startVoice = {
        permissionDeniedNotice = false
        voiceHelper.startListening(languageTag = currentLanguage.bcp47Tag) { spokenText ->
            if (isEmergencyVoiceCommand(spokenText)) {
                onTriggerSos()
            } else {
                onSendVoiceMessage(spokenText)
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoice()
        } else {
            permissionDeniedNotice = true
        }
    }

    val onMicClick = {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            startVoice()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length, isLoading, errorMessage) {
        val total = messages.size + (if (isLoading) 1 else 0) + (if (errorMessage != null) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
        ) {
            // Header with active friend + quick "Prieteni" pill button!
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        MascotAvatar(
                            size = 44.dp,
                            accentColor = activeFriend.accentColor,
                            showSoftGlow = true,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.chat_title, activeFriend.displayName),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(R.string.home_badge_safe, ageYears),
                                style = MaterialTheme.typography.labelSmall,
                                color = activeFriend.accentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp),
                    ) {
                        IconButton(
                            onClick = onOpenFriends,
                            modifier = Modifier.testTag("chat_friends_shortcut"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = stringResource(R.string.chat_friends_chip),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = onClearChat,
                            modifier = Modifier.testTag("chat_clear_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.chat_clear),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ModeTogglePill(
                        currentMode = AppMode.CHILD,
                        onModeChange = onSwitchMode,
                    )
                }
            }

            // Messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(messages, key = { it.id }) { msg ->
                    when (msg.sender) {
                        MessageSender.USER -> UserBubble(msg.text)
                        MessageSender.SAFETY_NOTICE -> SafetyNoticeBubble(msg.text)
                        MessageSender.TUME -> TumeBubble(
                            message = msg,
                            friend = TumeFriend.fromId(msg.friendId),
                            isSpeaking = speakingId == msg.id,
                            onToggleSpeak = { onToggleSpeak(msg.id, msg.text) },
                        )
                    }
                }

                if (isLoading && messages.lastOrNull()?.isStreaming != true) {
                    item(key = "typing_indicator") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MascotAvatar(
                                size = 38.dp,
                                accentColor = activeFriend.accentColor,
                                showSoftGlow = false,
                            )
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 8.dp,
                                    topEnd = 22.dp,
                                    bottomStart = 22.dp,
                                    bottomEnd = 22.dp,
                                ),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    AnimatedThinkingDots(color = activeFriend.accentColor)
                                    Text(
                                        text = stringResource(R.string.chat_typing, activeFriend.displayName),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    item(key = "error_card") {
                        FriendlyErrorCard(message = errorMessage, onRetry = onRetry)
                    }
                }
            }

            // Input bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                shadowElevation = 6.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (permissionDeniedNotice) {
                        Text(
                            text = "Permite accesul la microfon pentru a vorbi vocal cu ${activeFriend.displayName}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_input_field"),
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.chat_input_hint, activeFriend.displayName),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            },
                            shape = RoundedCornerShape(24.dp),
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = activeFriend.accentColor,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.background,
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Send,
                            ),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (inputText.isNotBlank() && !isLoading) {
                                        onSendMessage(inputText)
                                        inputText = ""
                                    }
                                }
                            ),
                        )

                        // Voice Push-to-Talk button (Siri-style)
                        Surface(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .testTag("chat_voice_button"),
                            shape = CircleShape,
                            color = activeFriend.accentColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.2.dp, activeFriend.accentColor.copy(alpha = 0.4f)),
                            onClick = onMicClick,
                            enabled = !isLoading,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Mic,
                                    contentDescription = "Vorbește cu ${activeFriend.displayName}",
                                    tint = activeFriend.accentColor,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }

                        val canSend = inputText.isNotBlank() && !isLoading
                        Surface(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .testTag("chat_send_button"),
                            shape = CircleShape,
                            color = if (canSend) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline
                            },
                            onClick = {
                                if (canSend) {
                                    onSendMessage(inputText)
                                    inputText = ""
                                }
                            },
                            enabled = canSend,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = stringResource(R.string.chat_send),
                                    tint = if (canSend) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Siri-style Voice Listening Overlay
        AnimatedVisibility(
            visible = voiceState !is VoiceUiState.Idle,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center),
        ) {
            VoiceAssistantOverlay(
                friend = activeFriend,
                voiceState = voiceState,
                onCancel = { voiceHelper.stopListening() },
                onDismissError = { voiceHelper.clearError() },
                onRetry = onMicClick,
            )
        }
    }
}

@Composable
private fun VoiceAssistantOverlay(
    friend: TumeFriend,
    voiceState: VoiceUiState,
    onCancel: () -> Unit,
    onDismissError: () -> Unit,
    onRetry: () -> Unit,
) {
    val rms = (voiceState as? VoiceUiState.Listening)?.rmsLevel ?: 0f
    val ringScale by animateFloatAsState(
        targetValue = 1f + rms * 0.28f,
        animationSpec = spring(stiffness = 300f, dampingRatio = 0.6f),
        label = "voice_orb_scale",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (voiceState is VoiceUiState.Listening) {
                    Box(
                        modifier = Modifier.size(144.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(136.dp)
                                .scale(ringScale)
                                .clip(CircleShape)
                                .background(friend.accentColor.copy(alpha = 0.16f)),
                        )
                        Box(
                            modifier = Modifier
                                .size(114.dp)
                                .scale(1f + rms * 0.14f)
                                .clip(CircleShape)
                                .background(friend.accentColor.copy(alpha = 0.26f)),
                        )
                        MascotAvatar(
                            size = 92.dp,
                            accentColor = friend.accentColor,
                            showSoftGlow = true,
                            isAnimated = true,
                        )
                    }
                    Text(
                        text = "Te ascult...",
                        style = MaterialTheme.typography.titleLarge,
                        color = friend.accentColor,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = voiceState.partialText.ifBlank {
                            "Vorbește cu ${friend.displayName} — îți răspund și vocal!"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Button(
                        onClick = onCancel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("voice_stop_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = friend.accentColor,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(imageVector = Icons.Rounded.Close, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Oprește")
                    }
                } else if (voiceState is VoiceUiState.Error) {
                    MascotAvatar(
                        size = 80.dp,
                        accentColor = friend.accentColor,
                        showSoftGlow = false,
                    )
                    Text(
                        text = voiceState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TextButton(
                            onClick = onDismissError,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                        ) {
                            Text("Închide")
                        }
                        Button(
                            onClick = onRetry,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("voice_retry_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Încearcă")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserBubble(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 300.dp),
            shape = RoundedCornerShape(
                topStart = 22.dp,
                topEnd = 8.dp,
                bottomStart = 22.dp,
                bottomEnd = 22.dp,
            ),
            color = MaterialTheme.colorScheme.primary,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun TumeBubble(
    message: ChatMessage,
    friend: TumeFriend,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MascotAvatar(
            size = 38.dp,
            accentColor = friend.accentColor,
            showSoftGlow = false,
        )
        Column(modifier = Modifier.widthIn(max = 310.dp)) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = 8.dp,
                    topEnd = 22.dp,
                    bottomStart = 22.dp,
                    bottomEnd = 22.dp,
                ),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.2.dp,
                    friend.accentColor.copy(alpha = 0.28f),
                ),
            ) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (!message.isStreaming) {
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            onClick = onToggleSpeak,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chat_speak_button_${message.id}"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = friend.accentColor,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (isSpeaking) R.string.chat_stop_reading else R.string.chat_read_aloud
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = friend.accentColor,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyNoticeBubble(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
