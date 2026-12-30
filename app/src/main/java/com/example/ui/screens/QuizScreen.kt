package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AgeTier
import com.example.data.KidsPrompts
import com.example.data.QuizUiState
import com.example.ui.components.AnimatedThinkingDots
import com.example.ui.components.ChoiceChipPill
import com.example.ui.components.FriendlyErrorCard
import com.example.ui.components.MascotAvatar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    ageTier: AgeTier,
    quizState: QuizUiState,
    onStartQuiz: (String) -> Unit,
    onSelectOption: (Int) -> Unit,
    onNextStep: () -> Unit,
    onResetQuiz: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val topics = KidsPrompts.quizTopicsFor(ageTier)
    var selectedTopic by rememberSaveable(ageTier.id) { mutableStateOf(topics.first()) }
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.quiz_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.quiz_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            when (quizState) {
                QuizUiState.Idle -> {
                    item {
                        Image(
                            painter = painterResource(R.drawable.img_quiz_adventure),
                            contentDescription = stringResource(R.string.cd_quiz_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 8f)
                                .clip(RoundedCornerShape(26.dp)),
                        )
                    }

                    item {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            topics.forEach { topic ->
                                ChoiceChipPill(
                                    label = topic,
                                    selected = selectedTopic == topic,
                                    onClick = { selectedTopic = topic },
                                    selectedColor = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { onStartQuiz(selectedTopic) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("quiz_start_button"),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.tertiary,
                                contentColor = Color.White,
                            ),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.quiz_start),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                QuizUiState.Loading -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                MascotAvatar(size = 96.dp, isAnimated = true)
                                AnimatedThinkingDots(color = MaterialTheme.colorScheme.tertiary)
                                Text(
                                    text = stringResource(R.string.quiz_loading),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                is QuizUiState.Error -> {
                    item {
                        FriendlyErrorCard(
                            message = quizState.message,
                            onRetry = { onStartQuiz(selectedTopic) },
                        )
                    }
                }

                is QuizUiState.Active -> {
                    val question = quizState.questions[quizState.currentIndex]
                    val answered = quizState.selectedOptionIndex != null
                    val isLast = quizState.currentIndex == quizState.questions.lastIndex
                    val progress = (quizState.currentIndex + 1).toFloat() / quizState.questions.size.toFloat()

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.quiz_progress,
                                        quizState.currentIndex + 1,
                                        quizState.questions.size,
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = quizState.topic,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.tertiary,
                                trackColor = MaterialTheme.colorScheme.tertiaryContainer,
                            )
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                            tonalElevation = 2.dp,
                        ) {
                            Text(
                                text = question.question,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(22.dp),
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val letters = listOf("A", "B", "C", "D")
                            question.options.forEachIndexed { idx, option ->
                                val isSelected = quizState.selectedOptionIndex == idx
                                val isCorrect = idx == question.correctIndex

                                val bgColor by animateColorAsState(
                                    targetValue = when {
                                        !answered -> MaterialTheme.colorScheme.surface
                                        isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                        isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                                    },
                                    label = "quiz_opt_bg_$idx",
                                )
                                val borderColor by animateColorAsState(
                                    targetValue = when {
                                        !answered -> MaterialTheme.colorScheme.outline
                                        isCorrect -> MaterialTheme.colorScheme.tertiary
                                        isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    },
                                    label = "quiz_opt_border_$idx",
                                )

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 58.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable(enabled = !answered) { onSelectOption(idx) }
                                        .testTag("quiz_option_$idx"),
                                    shape = RoundedCornerShape(20.dp),
                                    color = bgColor,
                                    border = BorderStroke(if (answered && (isCorrect || isSelected)) 2.5.dp else 1.5.dp, borderColor),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        answered && isCorrect -> MaterialTheme.colorScheme.tertiary
                                                        answered && isSelected -> MaterialTheme.colorScheme.error
                                                        else -> MaterialTheme.colorScheme.primaryContainer
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = letters.getOrElse(idx) { "${idx + 1}" },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (answered && (isCorrect || isSelected)) {
                                                    Color.White
                                                } else {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                },
                                            )
                                        }
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (answered && isCorrect) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.size(24.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (answered) {
                        val wasCorrect = quizState.selectedOptionIndex == question.correctIndex
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = if (wasCorrect) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = if (wasCorrect) Icons.Rounded.Star else Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = if (wasCorrect) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            MaterialTheme.colorScheme.secondary
                                        },
                                        modifier = Modifier.size(24.dp),
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = stringResource(
                                                if (wasCorrect) R.string.quiz_correct_title
                                                else R.string.quiz_try_again_title
                                            ),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (wasCorrect) {
                                                MaterialTheme.colorScheme.onTertiaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            },
                                        )
                                        Text(
                                            text = question.funExplanation,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (wasCorrect) {
                                                MaterialTheme.colorScheme.onTertiaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Button(
                                onClick = onNextStep,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 54.dp)
                                    .testTag("quiz_next_button"),
                                shape = RoundedCornerShape(18.dp),
                            ) {
                                Text(
                                    text = stringResource(
                                        if (isLast) R.string.quiz_finish else R.string.quiz_next
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                )
                            }
                        }
                    }
                }

                is QuizUiState.Completed -> {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(30.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                2.dp,
                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f),
                            ),
                            tonalElevation = 3.dp,
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(64.dp),
                                )
                                Text(
                                    text = stringResource(R.string.quiz_result_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = stringResource(
                                        R.string.quiz_result_score,
                                        quizState.score,
                                        quizState.total,
                                    ),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                        )
                                        Text(
                                            text = stringResource(R.string.quiz_stars_earned, quizState.starsEarned),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = { onStartQuiz(quizState.topic) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 54.dp)
                                        .testTag("quiz_play_again_button"),
                                    shape = RoundedCornerShape(18.dp),
                                ) {
                                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = stringResource(R.string.quiz_play_again))
                                }
                                OutlinedButton(
                                    onClick = onResetQuiz,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 50.dp)
                                        .testTag("quiz_change_topic_button"),
                                    shape = RoundedCornerShape(18.dp),
                                ) {
                                    Text(text = stringResource(R.string.quiz_change_topic))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
