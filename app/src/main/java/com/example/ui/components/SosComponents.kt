package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.ParentSettings
import java.text.Normalizer

private val SosRed = Color(0xFFDC2626)
private val SosRedDark = Color(0xFF991B1B)
private val SosRedSoft = Color(0xFFFEE2E2)

private fun sanitizeDialNumber(raw: String): String =
    raw.filter { it.isDigit() || it == '+' }

fun dialPhoneNumber(context: Context, rawNumber: String) {
    val cleaned = sanitizeDialNumber(rawNumber)
    if (cleaned.isEmpty()) {
        Toast.makeText(context, "Numărul de telefon lipsește.", Toast.LENGTH_SHORT).show()
        return
    }
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        Toast.makeText(context, "Nu am putut deschide telefonul pentru apel.", Toast.LENGTH_SHORT).show()
    }
}

fun sendEmergencySms(context: Context, rawNumber: String, childName: String) {
    val cleaned = sanitizeDialNumber(rawNumber)
    if (cleaned.isEmpty()) {
        Toast.makeText(context, "Numărul de telefon lipsește.", Toast.LENGTH_SHORT).show()
        return
    }
    val body = if (childName.isNotBlank()) {
        "Ajutor! Sunt $childName, te rog sună-mă acum!"
    } else {
        "Ajutor! Te rog sună-mă acum!"
    }
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$cleaned")).apply {
        putExtra("sms_body", body)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }.onFailure {
        Toast.makeText(context, "Nu am putut deschide aplicația de mesaje.", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Checks spoken phrases from the in-app microphone to jump straight to the SOS dialog.
 */
fun isEmergencyVoiceCommand(rawText: String): Boolean {
    val normalized = Normalizer.normalize(rawText.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        .trim()
    if (normalized.isEmpty()) return false
    val keywords = listOf(
        "sos",
        "ajutor",
        "pericol",
        "urgenta",
        "suna mama",
        "suna tata",
        "suna parint",
        "suna acasa",
        "call mom",
        "call dad",
        "help me",
        "emergency",
    )
    return keywords.any { normalized.contains(it) }
}

@Composable
fun SosHomeCard(
    settings: ParentSettings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasPhone = settings.parentPhone.isNotBlank()
    val subtitle = if (hasPhone) {
        val label = settings.parentName.ifBlank { "Părinte" }
        stringResource(R.string.sos_card_subtitle_ready, label, settings.parentPhone)
    } else {
        stringResource(R.string.sos_card_subtitle_empty)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .testTag("home_sos_button"),
        shape = RoundedCornerShape(26.dp),
        color = SosRed,
        tonalElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(SosRed, SosRedDark),
                    )
                )
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Emergency,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.sos_card_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.92f),
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun SosEmergencyDialog(
    settings: ParentSettings,
    onOpenParentSetup: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val hasPrimary = settings.parentPhone.isNotBlank()
    val hasBackup = settings.parentBackupPhone.isNotBlank()
    val parentLabel = settings.parentName.ifBlank { "Părinte" }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, SosRed.copy(alpha = 0.35f)),
            tonalElevation = 8.dp,
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(SosRedSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Emergency,
                                contentDescription = null,
                                tint = SosRed,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.sos_dialog_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (settings.nickname.isNotBlank()) {
                                Text(
                                    text = stringResource(R.string.sos_dialog_child_label, settings.nickname),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("sos_dialog_close"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.sos_close),
                        )
                    }
                }

                if (hasPrimary) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = SosRedSoft.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, SosRed.copy(alpha = 0.25f)),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "${stringResource(R.string.sos_dialog_parent_label)}: $parentLabel",
                                style = MaterialTheme.typography.labelLarge,
                                color = SosRedDark,
                            )
                            Text(
                                text = settings.parentPhone,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = SosRedDark,
                                textAlign = TextAlign.Center,
                            )
                            if (settings.parentEmergencyNote.isNotBlank()) {
                                Text(
                                    text = "${stringResource(R.string.sos_dialog_note_label)}: ${settings.parentEmergencyNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { dialPhoneNumber(context, settings.parentPhone) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("sos_call_parent_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SosRed,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${stringResource(R.string.sos_call_parent)} ($parentLabel)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    OutlinedButton(
                        onClick = { sendEmergencySms(context, settings.parentPhone, settings.nickname) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("sos_sms_parent_button"),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sms,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.sos_send_sms))
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = stringResource(R.string.sos_not_configured),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (onOpenParentSetup != null) {
                                OutlinedButton(
                                    onClick = {
                                        onDismiss()
                                        onOpenParentSetup()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("sos_open_parent_setup_button"),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    Text(stringResource(R.string.sos_open_parent_setup))
                                }
                            }
                        }
                    }
                }

                if (hasBackup) {
                    OutlinedButton(
                        onClick = { dialPhoneNumber(context, settings.parentBackupPhone) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("sos_call_backup_button"),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${stringResource(R.string.sos_call_backup)} (${settings.parentBackupPhone})")
                    }
                }

                Button(
                    onClick = { dialPhoneNumber(context, "112") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("sos_call_112_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1E293B),
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.sos_call_112),
                        fontWeight = FontWeight.Bold,
                    )
                }

                Text(
                    text = stringResource(R.string.sos_dialer_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun ParentSosSetupTab(
    settings: ParentSettings,
    onSaveEmergencyContact: (
        parentName: String,
        parentPhone: String,
        parentBackupPhone: String,
        childName: String,
        note: String,
    ) -> Unit,
    onTestSos: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var parentNameDraft by rememberSaveable(settings.parentName) { mutableStateOf(settings.parentName) }
    var parentPhoneDraft by rememberSaveable(settings.parentPhone) { mutableStateOf(settings.parentPhone) }
    var backupPhoneDraft by rememberSaveable(settings.parentBackupPhone) { mutableStateOf(settings.parentBackupPhone) }
    var childNameDraft by rememberSaveable(settings.nickname) { mutableStateOf(settings.nickname) }
    var noteDraft by rememberSaveable(settings.parentEmergencyNote) { mutableStateOf(settings.parentEmergencyNote) }
    var showSavedBanner by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, SosRed.copy(alpha = 0.28f)),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(SosRedSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Emergency,
                                contentDescription = null,
                                tint = SosRed,
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.sos_setup_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.sos_setup_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    OutlinedTextField(
                        value = parentNameDraft,
                        onValueChange = {
                            parentNameDraft = it.take(40)
                            showSavedBanner = false
                        },
                        label = { Text(stringResource(R.string.sos_parent_name_label)) },
                        placeholder = { Text(stringResource(R.string.sos_parent_name_hint)) },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sos_parent_name_input"),
                    )

                    OutlinedTextField(
                        value = parentPhoneDraft,
                        onValueChange = {
                            parentPhoneDraft = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' || ch == '-' }.take(24)
                            showSavedBanner = false
                        },
                        label = { Text(stringResource(R.string.sos_parent_phone_label)) },
                        placeholder = { Text(stringResource(R.string.sos_parent_phone_hint)) },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sos_parent_phone_input"),
                    )

                    OutlinedTextField(
                        value = backupPhoneDraft,
                        onValueChange = {
                            backupPhoneDraft = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' || ch == '-' }.take(24)
                            showSavedBanner = false
                        },
                        label = { Text(stringResource(R.string.sos_backup_phone_label)) },
                        placeholder = { Text(stringResource(R.string.sos_backup_phone_hint)) },
                        leadingIcon = { Icon(Icons.Rounded.Call, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sos_backup_phone_input"),
                    )

                    OutlinedTextField(
                        value = childNameDraft,
                        onValueChange = {
                            childNameDraft = it.take(24)
                            showSavedBanner = false
                        },
                        label = { Text(stringResource(R.string.sos_child_name_label)) },
                        placeholder = { Text(stringResource(R.string.sos_child_name_hint)) },
                        leadingIcon = { Icon(Icons.Rounded.Shield, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sos_child_name_input"),
                    )

                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = {
                            noteDraft = it.take(120)
                            showSavedBanner = false
                        },
                        label = { Text(stringResource(R.string.sos_note_label)) },
                        placeholder = { Text(stringResource(R.string.sos_note_hint)) },
                        shape = RoundedCornerShape(16.dp),
                        maxLines = 2,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sos_note_input"),
                    )

                    Button(
                        onClick = {
                            onSaveEmergencyContact(
                                parentNameDraft,
                                parentPhoneDraft,
                                backupPhoneDraft,
                                childNameDraft,
                                noteDraft,
                            )
                            showSavedBanner = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("sos_save_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SosRed,
                            contentColor = Color.White,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.sos_save_button),
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    if (showSavedBanner) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(R.string.sos_saved_banner),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onTestSos,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("sos_test_button"),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Emergency,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.sos_test_button))
                    }
                }
            }
        }

        // Honest "Hei, Helptiume" voice wake-word explanation
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = stringResource(R.string.sos_voice_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = stringResource(R.string.sos_voice_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
