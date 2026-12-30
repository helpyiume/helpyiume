package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AdminAccessConfig
import com.example.data.AdminAnnouncement
import com.example.data.AdminCrypto
import com.example.data.AdminMember
import com.example.data.PublicProfile
import kotlinx.coroutines.delay

@Composable
fun AdminPanelScreen(
    currentUserId: String,
    isOwner: Boolean,
    accessConfig: AdminAccessConfig?,
    announcement: AdminAnnouncement?,
    adminsList: List<AdminMember>,
    profiles: List<PublicProfile>,
    isBusy: Boolean,
    feedbackMessage: String?,
    onClearFeedback: () -> Unit,
    onSaveAdminCode: (code: String, enabled: Boolean) -> Unit,
    onToggleCodeEnabled: (Boolean) -> Unit,
    onSaveAnnouncement: (message: String, active: Boolean) -> Unit,
    onDeleteProfile: (userId: String, displayName: String) -> Unit,
    onRevokeAdmin: (userId: String, displayName: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    var codeDraft by rememberSaveable { mutableStateOf("") }
    var showCodePlain by rememberSaveable { mutableStateOf(true) }
    var copiedNotice by rememberSaveable { mutableStateOf(false) }

    var announcementDraft by rememberSaveable(announcement?.message) {
        mutableStateOf(announcement?.message.orEmpty())
    }
    var announcementActive by rememberSaveable(announcement?.active) {
        mutableStateOf(announcement?.active ?: false)
    }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            delay(3200)
            onClearFeedback()
        }
    }

    LaunchedEffect(copiedNotice) {
        if (copiedNotice) {
            delay(2000)
            copiedNotice = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_panel_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Înapoi",
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Panou de Administrare",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = if (isOwner) "Proprietar principal • Control complet"
                            else "Administrator delegat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            // Feedback Banner
            item {
                AnimatedVisibility(
                    visible = feedbackMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = feedbackMessage.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }

            // Secret Admin Code Manager
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Codul secret de administrator",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        Text(
                            text = if (accessConfig == null) {
                                "Nu ai setat încă un cod. Creează sau generează un cod secret pe care îl vei împărți doar cu cine dorești."
                            } else {
                                "Un cod secret este salvat criptat pe server (SHA-256 cu salt). Scrie un cod nou mai jos dacă vrei să îl schimbi."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        if (accessConfig != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Permite activarea cu codul curent",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = if (accessConfig.enabled) "Activ • Oricine are codul poate deveni admin"
                                        else "Blocat • Nimeni nu poate activa codul acum",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = accessConfig.enabled,
                                    onCheckedChange = onToggleCodeEnabled,
                                    modifier = Modifier.testTag("admin_code_enabled_switch"),
                                )
                            }
                        }

                        OutlinedTextField(
                            value = codeDraft,
                            onValueChange = { codeDraft = it.take(40) },
                            label = { Text("Cod nou (minim 6 caractere)") },
                            placeholder = { Text("Apasă Generează sau scrie codul tău") },
                            singleLine = true,
                            visualTransformation = if (showCodePlain) VisualTransformation.None
                            else PasswordVisualTransformation(),
                            trailingIcon = {
                                Row {
                                    if (codeDraft.isNotEmpty()) {
                                        IconButton(
                                            onClick = {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cm.setPrimaryClip(ClipData.newPlainText("Helptiume Admin Code", codeDraft))
                                                copiedNotice = true
                                            },
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = "Copiază codul",
                                            )
                                        }
                                    }
                                    IconButton(onClick = { showCodePlain = !showCodePlain }) {
                                        Icon(
                                            imageVector = if (showCodePlain) Icons.Rounded.VisibilityOff
                                            else Icons.Rounded.Visibility,
                                            contentDescription = "Arată sau ascunde codul",
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_new_code_input"),
                            shape = RoundedCornerShape(14.dp),
                        )

                        if (copiedNotice) {
                            Text(
                                text = "Cod copiat! Notează-l într-un loc sigur înainte de a ieși.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    codeDraft = AdminCrypto.generateReadableAdminCode()
                                    showCodePlain = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_generate_code_button"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generează")
                            }
                            Button(
                                onClick = { onSaveAdminCode(codeDraft, true) },
                                enabled = codeDraft.trim().length >= 6 && !isBusy,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("admin_save_code_button"),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                    )
                                } else {
                                    Text("Salvează codul")
                                }
                            }
                        }
                    }
                }
            }

            // Global Announcement Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Anunț global pe ecranul Acasă",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                        OutlinedTextField(
                            value = announcementDraft,
                            onValueChange = { announcementDraft = it.take(240) },
                            label = { Text("Mesaj pentru toți utilizatorii") },
                            placeholder = { Text("Ex: Actualizare nouă disponibilă!") },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_announcement_input"),
                            shape = RoundedCornerShape(14.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Afișează bannerul în aplicație",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Switch(
                                checked = announcementActive,
                                onCheckedChange = { announcementActive = it },
                                modifier = Modifier.testTag("admin_announcement_switch"),
                            )
                        }
                        Button(
                            onClick = { onSaveAnnouncement(announcementDraft, announcementActive) },
                            enabled = !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("admin_save_announcement_button"),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Text("Salvează anunțul")
                        }
                    }
                }
            }

            // Registered Bump Users (Moderation)
            item {
                Text(
                    text = "Utilizatori reali Bump (${profiles.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (profiles.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "Niciun profil Bump public încă.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(profiles, key = { "mod_${it.userId}" }) { profile ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                                    .background(profile.resolvedColor().primaryColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = profile.displayName.firstOrNull()?.uppercase() ?: "?",
                                    color = profile.resolvedColor().primaryColor,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = "@${profile.username} • ${profile.resolvedTier().label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (profile.userId != currentUserId) {
                                IconButton(
                                    onClick = { onDeleteProfile(profile.userId, profile.displayName) },
                                    modifier = Modifier.testTag("admin_delete_profile_${profile.userId}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Elimină profilul",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Delegated Admins List
            item {
                Text(
                    text = "Administratori activi (${adminsList.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (adminsList.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "Doar proprietarul principal are acces în acest moment.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                }
            } else {
                items(adminsList, key = { "adm_${it.userId}" }) { member ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = member.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = if (member.role == "owner") "Proprietar" else "Administrator",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (isOwner && member.userId != currentUserId) {
                                OutlinedButton(
                                    onClick = { onRevokeAdmin(member.userId, member.displayName) },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("admin_revoke_${member.userId}"),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Text("Revocă")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
