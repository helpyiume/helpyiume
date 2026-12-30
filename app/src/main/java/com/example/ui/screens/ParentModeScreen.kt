package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppMode
import com.example.data.ChatMessage
import com.example.data.KidColorOption
import com.example.data.KidProfile
import com.example.data.MessageSender
import com.example.data.ParentPrompts
import com.example.data.ParentSettings
import com.example.ui.components.AnimatedThinkingDots
import com.example.ui.components.FriendlyErrorCard
import com.example.ui.components.ModeTogglePill
import com.example.ui.components.ParentSosSetupTab

private enum class ParentTab { CHAT, SOS, CHILD_PROFILE }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentModeScreen(
    settings: ParentSettings,
    messages: List<ChatMessage>,
    isLoading: Boolean,
    errorMessage: String?,
    speakingId: String?,
    onSwitchMode: (AppMode) -> Unit,
    onSendMessage: (String) -> Unit,
    onRetry: () -> Unit,
    onClearParentChat: () -> Unit,
    onToggleSpeak: (String, String) -> Unit,
    onUpdateAgeYears: (Int) -> Unit,
    onUpdateNickname: (String) -> Unit,
    onUpdateShortAnswers: (Boolean) -> Unit,
    onUpdatePrivacyGuard: (Boolean) -> Unit,
    onUpdateProfileAndColor: (KidProfile, KidColorOption) -> Unit,
    onUpdateColor: (KidColorOption) -> Unit,
    onClearChildChat: () -> Unit,
    onSaveEmergencyContact: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onOpenSosDialog: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var activeTab by rememberSaveable { mutableStateOf(ParentTab.CHAT) }
    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length, isLoading, errorMessage) {
        if (activeTab == ParentTab.CHAT) {
            val total = messages.size + (if (isLoading) 1 else 0) + (if (errorMessage != null) 1 else 0)
            if (total > 0) {
                listState.animateScrollToItem(total - 1)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
        ) {
            // Calm Muse-style top header with prominent Child/Parent face toggle!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = stringResource(R.string.parent_mode_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(
                            R.string.parent_mode_stats_summary,
                            settings.ageYears,
                            settings.totalStars,
                            settings.totalBumps,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                ModeTogglePill(
                    currentMode = AppMode.PARENT,
                    onModeChange = onSwitchMode,
                )
            }

            // Segmented compact switcher: Asistent AI | SOS | Profil copil
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ParentTabChip(
                    label = stringResource(R.string.parent_mode_tab_chat),
                    icon = Icons.Rounded.AutoAwesome,
                    selected = activeTab == ParentTab.CHAT,
                    onClick = { activeTab = ParentTab.CHAT },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("parent_tab_chat"),
                )
                ParentTabChip(
                    label = stringResource(R.string.parent_mode_tab_sos),
                    icon = Icons.Rounded.Emergency,
                    selected = activeTab == ParentTab.SOS,
                    onClick = { activeTab = ParentTab.SOS },
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("parent_tab_sos"),
                )
                ParentTabChip(
                    label = stringResource(R.string.parent_mode_tab_child),
                    icon = Icons.Rounded.ChildCare,
                    selected = activeTab == ParentTab.CHILD_PROFILE,
                    onClick = { activeTab = ParentTab.CHILD_PROFILE },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("parent_tab_child"),
                )
                if (activeTab == ParentTab.CHAT) {
                    IconButton(
                        onClick = onClearParentChat,
                        modifier = Modifier.testTag("parent_chat_clear_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.chat_clear),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            when (activeTab) {
                ParentTab.CHAT -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            if (msg.sender == MessageSender.USER) {
                                ParentUserBubble(msg.text)
                            } else {
                                ParentAssistantBubble(
                                    message = msg,
                                    isSpeaking = speakingId == msg.id,
                                    onToggleSpeak = { onToggleSpeak(msg.id, msg.text) },
                                )
                            }
                        }

                        if (messages.size <= 1 && !isLoading) {
                            item(key = "parent_quick_ideas") {
                                Column(
                                    modifier = Modifier.padding(top = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.parent_mode_quick_title),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        ParentPrompts.quickIdeas.forEachIndexed { idx, idea ->
                                            Surface(
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .clickable { onSendMessage(idea) }
                                                    .testTag("parent_quick_idea_$idx"),
                                                shape = RoundedCornerShape(16.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        text = idea,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (isLoading && messages.lastOrNull()?.isStreaming != true) {
                            item(key = "parent_typing") {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        AnimatedThinkingDots(color = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = stringResource(R.string.chat_typing, "Tume"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        if (errorMessage != null) {
                            item(key = "parent_error") {
                                FriendlyErrorCard(message = errorMessage, onRetry = onRetry)
                            }
                        }
                    }

                    // Clean calm input composer
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp,
                        shadowElevation = 6.dp,
                    ) {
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
                                    .testTag("parent_chat_input"),
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.parent_mode_input_hint),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                },
                                shape = RoundedCornerShape(22.dp),
                                maxLines = 4,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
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

                            val canSend = inputText.isNotBlank() && !isLoading
                            Surface(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .testTag("parent_chat_send"),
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

                ParentTab.SOS -> {
                    ParentSosSetupTab(
                        settings = settings,
                        onSaveEmergencyContact = onSaveEmergencyContact,
                        onTestSos = onOpenSosDialog,
                        modifier = Modifier.weight(1f),
                    )
                }

                ParentTab.CHILD_PROFILE -> {
                    ParentSettingsScreen(
                        settings = settings,
                        onBack = { activeTab = ParentTab.CHAT },
                        onUpdateAgeYears = onUpdateAgeYears,
                        onUpdateNickname = onUpdateNickname,
                        onUpdateShortAnswers = onUpdateShortAnswers,
                        onUpdatePrivacyGuard = onUpdatePrivacyGuard,
                        onUpdateProfileAndColor = onUpdateProfileAndColor,
                        onUpdateColor = onUpdateColor,
                        onClearChat = onClearChildChat,
                        applyWindowInsets = false,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun ParentTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ParentUserBubble(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 310.dp),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 6.dp,
                bottomStart = 20.dp,
                bottomEnd = 20.dp,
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
private fun ParentAssistantBubble(
    message: ChatMessage,
    isSpeaking: Boolean,
    onToggleSpeak: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 340.dp),
            shape = RoundedCornerShape(
                topStart = 6.dp,
                topEnd = 20.dp,
                bottomStart = 20.dp,
                bottomEnd = 20.dp,
            ),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (!message.isStreaming) {
                    Spacer(modifier = Modifier.height(2.dp))
                    TextButton(
                        onClick = onToggleSpeak,
                        modifier = Modifier.heightIn(min = 48.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                if (isSpeaking) R.string.chat_stop_reading else R.string.chat_read_aloud
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
