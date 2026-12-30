package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.KidColorOption
import com.example.data.KidProfile
import com.example.ui.components.ChoiceChipPill
import com.example.ui.components.ColorSquaresGrid

@Composable
fun ColorPickerDialog(
    currentProfile: KidProfile,
    currentColor: KidColorOption,
    onSelectProfile: (KidProfile, KidColorOption) -> Unit,
    onSelectColor: (KidColorOption) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.color_picker_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.color_picker_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ChoiceChipPill(
                        label = stringResource(R.string.onboarding_boy),
                        selected = currentProfile == KidProfile.BOY,
                        onClick = { onSelectProfile(KidProfile.BOY, currentColor) },
                        selectedColor = currentColor.primaryColor,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("picker_boy_tab"),
                    )
                    ChoiceChipPill(
                        label = stringResource(R.string.onboarding_girl),
                        selected = currentProfile == KidProfile.GIRL,
                        onClick = { onSelectProfile(KidProfile.GIRL, currentColor) },
                        selectedColor = currentColor.primaryColor,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("picker_girl_tab"),
                    )
                }

                // Full 20-color palette available to EVERYONE!
                ColorSquaresGrid(
                    colors = KidColorOption.allColors,
                    selectedColor = currentColor,
                    onColorSelected = onSelectColor,
                )

                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("color_picker_done_button"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(text = stringResource(R.string.parent_save_back))
                }
            }
        }
    }
}
