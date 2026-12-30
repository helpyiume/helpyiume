package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Key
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgeTier
import com.example.data.KidColorOption
import com.example.data.KidProfile
import com.example.data.ParentSettings
import com.example.ui.components.ChoiceChipPill
import com.example.ui.components.ColorSquaresGrid
import com.example.ui.components.LanguagePickerCard
import com.example.ui.components.RomaniaMapCard
import kotlin.math.roundToInt

@Composable
fun ParentSettingsScreen(
    settings: ParentSettings,
    onBack: () -> Unit,
    onUpdateAgeYears: (Int) -> Unit,
    onUpdateNickname: (String) -> Unit,
    onUpdateShortAnswers: (Boolean) -> Unit,
    onUpdatePrivacyGuard: (Boolean) -> Unit,
    onUpdateProfileAndColor: (KidProfile, KidColorOption) -> Unit,
    onUpdateColor: (KidColorOption) -> Unit,
    onClearChat: () -> Unit,
    onUpdateLanguage: ((String) -> Unit)? = null,
    onUpdateRomaniaCounty: ((String) -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    isAdmin: Boolean = false,
    isOwner: Boolean = false,
    isClaimingAdmin: Boolean = false,
    adminClaimError: String? = null,
    adminClaimSuccess: Boolean = false,
    onClaimAdminCode: ((String) -> Unit)? = null,
    onOpenAdminPanel: (() -> Unit)? = null,
    applyWindowInsets: Boolean = true,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    var nicknameDraft by rememberSaveable(settings.nickname) { mutableStateOf(settings.nickname) }
    var chatClearedBanner by rememberSaveable { mutableStateOf(false) }
    var adminCodeDraft by rememberSaveable { mutableStateOf("") }
    var showAdminCode by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (applyWindowInsets) Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                else Modifier
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.settings_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Safety Commitments Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                            )
                            Text(
                                text = stringResource(R.string.parent_safety_card_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                        listOf(
                            R.string.parent_safety_point_1,
                            R.string.parent_safety_point_2,
                            R.string.parent_safety_point_3,
                            R.string.parent_safety_point_4,
                        ).forEach { pointRes ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp),
                                )
                                Text(
                                    text = stringResource(pointRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                        }
                    }
                }
            }

            // Admin Access Card (secret code entry OR open Admin Panel)
            if (onClaimAdminCode != null && onOpenAdminPanel != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isAdmin) 1.6.dp else 1.dp,
                            color = if (isAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Key,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = if (isAdmin) "Administrare Helptiume" else "Cod de administrator",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            if (isAdmin) {
                                Text(
                                    text = if (isOwner) {
                                        "Ești conectat ca proprietar principal. Poți seta sau schimba codul secret, gestiona anunțurile și modera conturile."
                                    } else {
                                        "Ai acces de administrator activ. Poți administra anunțurile, utilizatorii și codul de acces."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(
                                    onClick = onOpenAdminPanel,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("settings_open_admin_panel_button"),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AdminPanelSettings,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Deschide Panoul de Administrare")
                                }
                            } else {
                                Text(
                                    text = "Doar proprietarul aplicației (și persoanele cărora le oferă codul) pot debloca panoul de administrare.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                OutlinedTextField(
                                    value = adminCodeDraft,
                                    onValueChange = { adminCodeDraft = it.take(40) },
                                    label = { Text("Introdu codul secret") },
                                    singleLine = true,
                                    visualTransformation = if (showAdminCode) VisualTransformation.None
                                    else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(onClick = { showAdminCode = !showAdminCode }) {
                                            Icon(
                                                imageVector = if (showAdminCode) Icons.Rounded.VisibilityOff
                                                else Icons.Rounded.Visibility,
                                                contentDescription = "Arată sau ascunde codul",
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_admin_code_input"),
                                    shape = RoundedCornerShape(14.dp),
                                )
                                if (adminClaimError != null) {
                                    Text(
                                        text = adminClaimError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                } else if (adminClaimSuccess) {
                                    Text(
                                        text = "Cod valid! Panoul de administrare este acum activ.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Button(
                                    onClick = {
                                        onClaimAdminCode(adminCodeDraft)
                                        adminCodeDraft = ""
                                    },
                                    enabled = adminCodeDraft.trim().length >= 4 && !isClaimingAdmin,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_claim_admin_button"),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    if (isClaimingAdmin) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Text("Activează accesul de administrator")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Age Tier Subcategories + Age Slider (4–17 years, no verification gate!)
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "${settings.ageTier.badgeTitle} • ${settings.ageYears} ani",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AgeTier.entries.forEach { tier ->
                                ChoiceChipPill(
                                    label = "${tier.label}\n${tier.rangeLabel}",
                                    selected = settings.ageTier == tier,
                                    onClick = { onUpdateAgeYears(tier.defaultAge) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_tier_${tier.id}"),
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.settings_age_helper),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Slider(
                            value = settings.ageYears.toFloat(),
                            onValueChange = { onUpdateAgeYears(it.roundToInt().coerceIn(4, 17)) },
                            valueRange = 4f..17f,
                            steps = 12,
                            modifier = Modifier.testTag("settings_age_slider"),
                        )
                    }
                }
            }

            // Profile & FULL 20-Color Palette
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.parent_profile_label),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ChoiceChipPill(
                                label = stringResource(R.string.onboarding_boy),
                                selected = settings.kidProfile == KidProfile.BOY,
                                onClick = {
                                    onUpdateProfileAndColor(KidProfile.BOY, settings.selectedColor)
                                },
                                selectedColor = settings.selectedColor.primaryColor,
                                modifier = Modifier.weight(1f),
                            )
                            ChoiceChipPill(
                                label = stringResource(R.string.onboarding_girl),
                                selected = settings.kidProfile == KidProfile.GIRL,
                                onClick = {
                                    onUpdateProfileAndColor(KidProfile.GIRL, settings.selectedColor)
                                },
                                selectedColor = settings.selectedColor.primaryColor,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        ColorSquaresGrid(
                            colors = KidColorOption.allColors,
                            selectedColor = settings.selectedColor,
                            onColorSelected = onUpdateColor,
                        )
                    }
                }
            }

            // Searchable World Language Picker
            if (onUpdateLanguage != null) {
                item {
                    LanguagePickerCard(
                        selectedLanguageCode = settings.languageCode,
                        accentColor = settings.selectedColor.primaryColor,
                        onLanguageSelected = { lang -> onUpdateLanguage(lang.code) },
                    )
                }
            }

            if (onUpdateRomaniaCounty != null && settings.languageCode == "ro") {
                item {
                    RomaniaMapCard(
                        selectedCountyCode = settings.romaniaCountyCode,
                        onCountySelected = { county -> onUpdateRomaniaCounty(county.code) },
                    )
                }
            }

            // Nickname + switches
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        OutlinedTextField(
                            value = nicknameDraft,
                            onValueChange = {
                                nicknameDraft = it.take(24)
                                onUpdateNickname(nicknameDraft)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_nickname_input"),
                            label = { Text(stringResource(R.string.parent_nickname_label)) },
                            placeholder = { Text(stringResource(R.string.parent_nickname_hint)) },
                            supportingText = { Text(stringResource(R.string.parent_nickname_helper)) },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = stringResource(R.string.parent_short_answers),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = stringResource(R.string.parent_short_answers_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = settings.shortAnswersOnly,
                                onCheckedChange = onUpdateShortAnswers,
                                modifier = Modifier.testTag("settings_short_answers_switch"),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    text = stringResource(R.string.parent_privacy_guard),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = stringResource(R.string.parent_privacy_guard_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = settings.privacyGuardEnabled,
                                onCheckedChange = onUpdatePrivacyGuard,
                                modifier = Modifier.testTag("settings_privacy_guard_switch"),
                            )
                        }
                    }
                }
            }

            // Clear chat + back button
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            onClearChat()
                            chatClearedBanner = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("settings_clear_chat_button"),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Icon(imageVector = Icons.Rounded.DeleteOutline, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                if (chatClearedBanner) R.string.parent_clear_done
                                else R.string.parent_clear_chat
                            )
                        )
                    }

                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("settings_done_button"),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text(text = stringResource(R.string.parent_save_back))
                    }

                    if (onSignOut != null) {
                        OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("settings_sign_out_button"),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Ieși din cont")
                        }
                    }
                }
            }
        }
    }
}
