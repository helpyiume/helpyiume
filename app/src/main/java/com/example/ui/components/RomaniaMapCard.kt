package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.RomaniaCounties
import com.example.data.RomaniaCounty
import kotlin.math.hypot

@Composable
fun RomaniaMapCard(
    selectedCountyCode: String,
    onCountySelected: (RomaniaCounty) -> Unit,
    modifier: Modifier = Modifier,
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val selectedCounty = remember(selectedCountyCode) {
        RomaniaCounties.fromCode(selectedCountyCode)
    }
    val filteredCounties = remember(searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) RomaniaCounties.all
        else RomaniaCounties.all.filter {
            it.name.lowercase().contains(q) ||
                it.code.lowercase().contains(q) ||
                it.region.displayName.lowercase().contains(q)
        }
    }

    val outlineColor = MaterialTheme.colorScheme.outline
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val primaryColor = MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier.fillMaxWidth(),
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
                    imageVector = Icons.Rounded.Map,
                    contentDescription = null,
                    tint = selectedCounty?.region?.color ?: primaryColor,
                    modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Harta României • Selectează județul",
                        style = MaterialTheme.typography.titleMedium,
                        color = onSurfaceColor,
                    )
                    Text(
                        text = "Apasă pe județul tău ca AI-ul să vorbească în ritmul regiunii tale.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Interactive Romania Map Canvas with all 42 separated county nodes
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.42f)
                    .clip(RoundedCornerShape(16.dp))
                    .testTag("romania_map_canvas"),
                shape = RoundedCornerShape(16.dp),
                color = surfaceVariantColor.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, outlineColor),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { tapOffset ->
                                    val w = size.width.toFloat()
                                    val h = size.height.toFloat()
                                    val padX = w * 0.04f
                                    val padY = h * 0.05f
                                    val usableW = w - padX * 2f
                                    val usableH = h - padY * 2f

                                    val nearest = RomaniaCounties.all.minByOrNull { county ->
                                        val cx = padX + county.mapX * usableW
                                        val cy = padY + county.mapY * usableH
                                        hypot(tapOffset.x - cx, tapOffset.y - cy)
                                    }
                                    if (nearest != null) {
                                        val cx = padX + nearest.mapX * usableW
                                        val cy = padY + nearest.mapY * usableH
                                        if (hypot(tapOffset.x - cx, tapOffset.y - cy) <= w * 0.11f) {
                                            onCountySelected(nearest)
                                        }
                                    }
                                }
                            },
                    ) {
                        val w = size.width
                        val h = size.height
                        val padX = w * 0.04f
                        val padY = h * 0.05f
                        val usableW = w - padX * 2f
                        val usableH = h - padY * 2f

                        fun pt(nx: Float, ny: Float) = Offset(padX + nx * usableW, padY + ny * usableH)

                        // Recognizable silhouette outline of Romania
                        val contourPoints = listOf(
                            0.20f to 0.12f,
                            0.30f to 0.08f,
                            0.43f to 0.10f,
                            0.55f to 0.10f,
                            0.67f to 0.05f,
                            0.74f to 0.08f,
                            0.81f to 0.25f,
                            0.85f to 0.41f,
                            0.82f to 0.54f,
                            0.96f to 0.58f,
                            0.93f to 0.72f,
                            0.88f to 0.88f,
                            0.75f to 0.83f,
                            0.66f to 0.88f,
                            0.55f to 0.92f,
                            0.42f to 0.89f,
                            0.30f to 0.88f,
                            0.20f to 0.79f,
                            0.12f to 0.67f,
                            0.05f to 0.56f,
                            0.09f to 0.42f,
                            0.15f to 0.26f,
                        )
                        val romaniaPath = Path().apply {
                            val first = pt(contourPoints[0].first, contourPoints[0].second)
                            moveTo(first.x, first.y)
                            contourPoints.drop(1).forEach { (nx, ny) ->
                                val p = pt(nx, ny)
                                lineTo(p.x, p.y)
                            }
                            close()
                        }

                        drawPath(
                            path = romaniaPath,
                            color = (selectedCounty?.region?.color ?: primaryColor).copy(alpha = 0.08f),
                        )
                        drawPath(
                            path = romaniaPath,
                            color = (selectedCounty?.region?.color ?: primaryColor).copy(alpha = 0.45f),
                            style = Stroke(width = 3.dp.toPx()),
                        )

                        // Draw subtle county circles & codes
                        val labelPaint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            textAlign = android.graphics.Paint.Align.CENTER
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }

                        val baseRadius = (w * 0.036f).coerceIn(11f, 22f)
                        RomaniaCounties.all.forEach { county ->
                            val center = pt(county.mapX, county.mapY)
                            val isSelected = selectedCounty?.code == county.code
                            val r = if (isSelected) baseRadius * 1.38f else baseRadius
                            val fill = if (isSelected) {
                                county.region.color
                            } else {
                                county.region.color.copy(alpha = 0.22f)
                            }

                            drawCircle(
                                color = fill,
                                radius = r,
                                center = center,
                            )
                            drawCircle(
                                color = if (isSelected) Color.White else county.region.color.copy(alpha = 0.72f),
                                radius = r,
                                center = center,
                                style = Stroke(width = if (isSelected) 3f else 1.5f),
                            )

                            labelPaint.textSize = r * 0.72f
                            labelPaint.color = if (isSelected) {
                                android.graphics.Color.WHITE
                            } else {
                                android.graphics.Color.rgb(24, 30, 42)
                            }
                            drawContext.canvas.nativeCanvas.drawText(
                                county.code,
                                center.x,
                                center.y + r * 0.26f,
                                labelPaint,
                            )
                        }
                    }
                }
            }

            // Selected county & regional speech rhythm preview badge
            if (selectedCounty != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = selectedCounty.region.color.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, selectedCounty.region.color.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = selectedCounty.region.color,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selectedCounty.name} (${selectedCounty.code}) • ${selectedCounty.region.displayName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = onSurfaceColor,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Ritm AI & voce: ${selectedCounty.region.rhythmLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = selectedCounty.region.color,
                            )
                        }
                    }
                }
            }

            // Search box for quick county selection
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it.take(30) },
                placeholder = { Text("Caută județul (ex: Cluj, Iași, Dolj, B)...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("romania_county_search_input"),
            )

            // Horizontally scrollable county pills for easy tapping
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                filteredCounties.forEach { county ->
                    val isSelected = selectedCounty?.code == county.code
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onCountySelected(county) }
                            .testTag("county_chip_${county.code}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) county.region.color
                        else MaterialTheme.colorScheme.surfaceVariant,
                        border = if (isSelected) null
                        else BorderStroke(1.dp, county.region.color.copy(alpha = 0.35f)),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${county.name} (${county.code})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else onSurfaceColor,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
