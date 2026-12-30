package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Face3
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgeTier
import com.example.data.KidColorOption
import com.example.data.KidProfile
import com.example.ui.components.ChoiceChipPill
import com.example.ui.components.ColorSquaresGrid
import com.example.ui.components.LanguagePickerCard
import com.example.ui.components.MascotAvatar
import com.example.ui.components.RomaniaMapCard
import kotlin.math.roundToInt

@Composable
fun OnboardingScreen(
    onPreviewColor: (KidColorOption) -> Unit,
    onComplete: (KidProfile, KidColorOption, Int, String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedProfileId by rememberSaveable { mutableStateOf(KidProfile.BOY.id) }
    var selectedColorId by rememberSaveable { mutableStateOf(KidColorOption.GOOGLE_BLUE.id) }
    var selectedLanguageCode by rememberSaveable { mutableStateOf("ro") }
    var selectedCountyCode by rememberSaveable { mutableStateOf("") }
    var ageYears by rememberSaveable { mutableIntStateOf(12) }

    val selectedProfile = KidProfile.fromId(selectedProfileId) ?: KidProfile.BOY
    val selectedColor = KidColorOption.fromId(selectedColorId)
    val selectedTier = AgeTier.fromAge(ageYears)

    val subtleTopWash by animateColorAsState(
        targetValue = selectedColor.containerColor.copy(alpha = 0.25f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "onboarding_wash",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Compact modern header with Tume buddy
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = subtleTopWash,
                border = BorderStroke(1.dp, selectedColor.primaryColor.copy(alpha = 0.16f)),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    MascotAvatar(
                        size = 80.dp,
                        accentColor = selectedColor.primaryColor,
                        showSoftGlow = true,
                        isAnimated = true,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = selectedTier.badgeTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Alege categoria de vârstă și culoarea preferată. O poți schimba oricând.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // 1. Age Tier Subcategories (Kids / Junior / Teens 14+) + exact age slider
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Categoria de vârstă ($ageYears ani)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AgeTier.entries.forEach { tier ->
                            val isSelected = selectedTier == tier
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 68.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { ageYears = tier.defaultAge }
                                    .testTag("onboarding_tier_${tier.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) selectedColor.containerColor else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) selectedColor.primaryColor else MaterialTheme.colorScheme.outline,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = tier.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) selectedColor.onContainerColor else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                    )
                                    Text(
                                        text = tier.rangeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) selectedColor.primaryDarkColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = selectedTier.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Slider(
                        value = ageYears.toFloat(),
                        onValueChange = { ageYears = it.roundToInt().coerceIn(4, 17) },
                        valueRange = 4f..17f,
                        steps = 12,
                        colors = SliderDefaults.colors(
                            thumbColor = selectedColor.primaryColor,
                            activeTrackColor = selectedColor.primaryColor,
                            inactiveTrackColor = selectedColor.containerColor,
                        ),
                        modifier = Modifier.testTag("onboarding_age_slider"),
                    )
                }
            }

            // 2. Profile selector (Băiat / Fată)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ChoiceChipPill(
                    label = stringResource(R.string.onboarding_boy),
                    selected = selectedProfile == KidProfile.BOY,
                    onClick = { selectedProfileId = KidProfile.BOY.id },
                    selectedColor = selectedColor.primaryColor,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("onboarding_boy_button"),
                )
                ChoiceChipPill(
                    label = stringResource(R.string.onboarding_girl),
                    selected = selectedProfile == KidProfile.GIRL,
                    onClick = { selectedProfileId = KidProfile.GIRL.id },
                    selectedColor = selectedColor.primaryColor,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("onboarding_girl_button"),
                )
            }

            // 3. FULL 20-color palette open to EVERYONE!
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = selectedColor.primaryColor,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Alege orice culoare îți place (20 nuanțe)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    ColorSquaresGrid(
                        colors = KidColorOption.allColors,
                        selectedColor = selectedColor,
                        onColorSelected = { option ->
                            selectedColorId = option.id
                            onPreviewColor(option)
                        },
                    )
                }
            }

            // 4. Searchable World Language Picker (all languages!)
            LanguagePickerCard(
                selectedLanguageCode = selectedLanguageCode,
                accentColor = selectedColor.primaryColor,
                onLanguageSelected = { lang -> selectedLanguageCode = lang.code },
            )

            // 5. Interactive Romania county map when Română is selected
            if (selectedLanguageCode == "ro") {
                RomaniaMapCard(
                    selectedCountyCode = selectedCountyCode,
                    onCountySelected = { county -> selectedCountyCode = county.code },
                )
            }

            // CTA button
            Button(
                onClick = {
                    onComplete(
                        selectedProfile,
                        selectedColor,
                        ageYears,
                        selectedLanguageCode,
                        if (selectedLanguageCode == "ro") selectedCountyCode else "",
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("onboarding_start_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = selectedColor.primaryColor,
                    contentColor = Color.White,
                ),
            ) {
                Text(
                    text = "Intră în ${selectedTier.badgeTitle}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
