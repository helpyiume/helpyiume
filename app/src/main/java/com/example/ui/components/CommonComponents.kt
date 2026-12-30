package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.readDebugAppCheckToken
import com.example.saveDebugAppCheckToken
import com.example.data.AppMode
import com.example.data.KidColorOption

@Composable
fun MascotAvatar(
    size: Dp = 72.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    showSoftGlow: Boolean = true,
    isAnimated: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val glowColor by animateColorAsState(
        targetValue = accentColor,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "mascot_glow_color",
    )

    val floatOffset = if (isAnimated) {
        val transition = rememberInfiniteTransition(label = "mascot_float")
        val y by transition.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "mascot_y",
        )
        y.dp
    } else {
        0.dp
    }

    Box(
        modifier = modifier
            .size(size)
            .offset(y = floatOffset),
        contentAlignment = Alignment.Center,
    ) {
        if (showSoftGlow) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                glowColor.copy(alpha = 0.42f),
                                glowColor.copy(alpha = 0.14f),
                                Color.Transparent,
                            )
                        )
                    )
            )
        }
        Box(
            modifier = Modifier
                .size(size * 0.88f)
                .shadow(elevation = 8.dp, shape = CircleShape, spotColor = glowColor.copy(alpha = 0.35f))
                .clip(CircleShape)
                .border(width = 3.dp, color = glowColor.copy(alpha = 0.65f), shape = CircleShape)
                .background(Color(0xFF0A1A33)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.img_helptiume_emblem),
                contentDescription = stringResource(R.string.cd_mascot_tume),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
            )
        }
    }
}

@Composable
fun StarsBadge(
    stars: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.heightIn(min = 40.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = stringResource(R.string.cd_stars_badge, stars),
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stars.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun ColorSquaresGrid(
    colors: List<KidColorOption>,
    selectedColor: KidColorOption,
    onColorSelected: (KidColorOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        colors.chunked(4).forEach { rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowColors.forEach { option ->
                    val isSelected = option == selectedColor
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.07f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "swatch_scale_${option.id}",
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .scale(scale)
                            .testTag("color_square_${option.id}")
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onColorSelected(option) }
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .shadow(
                                    elevation = if (isSelected) 6.dp else 1.dp,
                                    shape = RoundedCornerShape(14.dp),
                                    spotColor = option.primaryColor.copy(alpha = 0.45f),
                                )
                                .clip(RoundedCornerShape(14.dp))
                                .background(option.primaryColor)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            width = 3.dp,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                    } else {
                                        Modifier.border(
                                            width = 1.dp,
                                            color = Color.Black.copy(alpha = 0.08f),
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                    }
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.94f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = option.label,
                                        tint = option.primaryDarkColor,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }
                repeat(4 - rowColors.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun AnimatedThinkingDots(
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "thinking_dots")
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { index ->
            val offsetY by transition.animateFloat(
                initialValue = 0f,
                targetValue = -6f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 480,
                        delayMillis = index * 140,
                        easing = FastOutSlowInEasing,
                    ),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "dot_$index",
            )
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .offset(y = offsetY.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun FriendlyErrorCard(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(32.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onRetry,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("retry_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.chat_error_retry))
            }

            if (BuildConfig.DEBUG && message.contains("app check", ignoreCase = true)) {
                val context = LocalContext.current
                var showTokenDialog by remember { mutableStateOf(false) }

                OutlinedButton(
                    onClick = { showTokenDialog = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("app_check_debug_token_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(text = "Cod Debug App Check")
                }

                if (showTokenDialog) {
                    val currentToken = remember { readDebugAppCheckToken(context).orEmpty() }
                    var inputToken by remember { mutableStateOf(currentToken) }

                    AlertDialog(
                        onDismissRequest = { showTokenDialog = false },
                        title = { Text("Cod Debug App Check") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Copiază codul de mai jos în Firebase → App Check → Apps → Helptiume → ⋮ → Manage debug tokens → Add debug token, sau lipește un cod generat în Firebase.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                OutlinedTextField(
                                    value = inputToken,
                                    onValueChange = { inputToken = it },
                                    label = { Text("Debug Token") },
                                    singleLine = false,
                                    maxLines = 3,
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("app_check_token_input"),
                                )
                                if (inputToken.isNotBlank()) {
                                    TextButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                            cm?.setPrimaryClip(ClipData.newPlainText("App Check Debug Token", inputToken.trim()))
                                            Toast.makeText(context, "Cod copiat!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    ) {
                                        Text("Copiază codul")
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    val saved = saveDebugAppCheckToken(context, inputToken)
                                    if (saved) {
                                        Toast.makeText(
                                            context,
                                            "Salvat! Închide și redeschide aplicația o dată.",
                                            Toast.LENGTH_LONG,
                                        ).show()
                                        showTokenDialog = false
                                    } else {
                                        Toast.makeText(context, "Cod invalid.", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Salvează")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { showTokenDialog = false },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Închide")
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun ChoiceChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedColor: Color = MaterialTheme.colorScheme.primary,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) selectedColor else MaterialTheme.colorScheme.surface,
        label = "chip_bg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
        label = "chip_fg",
    )
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (selected) 0.dp else 1.5.dp,
            color = if (selected) Color.Transparent else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
            )
        }
    }
}

@Composable
fun ModeTogglePill(
    currentMode: AppMode,
    onModeChange: (AppMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.heightIn(min = 48.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            val childSelected = currentMode == AppMode.CHILD
            val childBg by animateColorAsState(
                targetValue = if (childSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                label = "child_toggle_bg",
            )
            val childTint by animateColorAsState(
                targetValue = if (childSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                label = "child_toggle_tint",
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(childBg)
                    .clickable { if (!childSelected) onModeChange(AppMode.CHILD) }
                    .size(width = 48.dp, height = 48.dp)
                    .testTag("mode_toggle_child"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.ChildCare,
                    contentDescription = stringResource(R.string.mode_child_cd),
                    tint = childTint,
                    modifier = Modifier.size(22.dp),
                )
            }

            val parentSelected = currentMode == AppMode.PARENT
            val parentBg by animateColorAsState(
                targetValue = if (parentSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                label = "parent_toggle_bg",
            )
            val parentTint by animateColorAsState(
                targetValue = if (parentSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                label = "parent_toggle_tint",
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(parentBg)
                    .clickable { if (!parentSelected) onModeChange(AppMode.PARENT) }
                    .size(width = 48.dp, height = 48.dp)
                    .testTag("mode_toggle_parent"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = stringResource(R.string.mode_parent_cd),
                    tint = parentTint,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
