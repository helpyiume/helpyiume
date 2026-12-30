package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FriendMessage
import com.example.data.Friendship
import com.example.data.KidMood
import com.example.data.ParentSettings
import com.example.data.PublicProfile
import com.example.data.SocialUiState
import kotlinx.coroutines.delay

@Composable
fun FriendsBumpScreen(
    settings: ParentSettings,
    currentUserId: String,
    myProfileState: SocialUiState<PublicProfile?>,
    friendshipsState: SocialUiState<List<Friendship>>,
    messagesState: SocialUiState<List<FriendMessage>>,
    activeFriendshipId: String?,
    searchResults: List<PublicProfile>,
    isSearching: Boolean,
    isSavingProfile: Boolean,
    isSendingMessage: Boolean,
    feedbackMessage: String?,
    onClearFeedback: () -> Unit,
    onSaveProfile: (displayName: String, username: String, statusText: String) -> Unit,
    onSearchFriends: (String) -> Unit,
    onClearSearch: () -> Unit,
    onSendFriendRequest: (PublicProfile) -> Unit,
    onAcceptRequest: (Friendship) -> Unit,
    onRemoveFriendship: (Friendship) -> Unit,
    onBumpRealFriend: (Friendship) -> Unit,
    onOpenFriendChat: (String) -> Unit,
    onCloseFriendChat: () -> Unit,
    onSendFriendMessage: (Friendship, String) -> Unit,
    onSelectMood: (KidMood) -> Unit,
    modifier: Modifier = Modifier,
) {
    val friendships = (friendshipsState as? SocialUiState.Success)?.data.orEmpty()
    val activeFriendship = activeFriendshipId?.let { id ->
        friendships.firstOrNull { it.id == id }
    }

    if (activeFriendship != null) {
        FriendChatScreen(
            currentUserId = currentUserId,
            friendship = activeFriendship,
            messagesState = messagesState,
            isSending = isSendingMessage,
            onBack = onCloseFriendChat,
            onSendMessage = { text -> onSendFriendMessage(activeFriendship, text) },
            onSendBump = { onBumpRealFriend(activeFriendship) },
            modifier = modifier,
        )
        return
    }

    LaunchedEffect(feedbackMessage) {
        if (feedbackMessage != null) {
            delay(2800)
            onClearFeedback()
        }
    }

    val myProfile = (myProfileState as? SocialUiState.Success)?.data
    val incomingRequests = friendships.filter { it.isIncomingPending(currentUserId) }
    val acceptedFriends = friendships.filter { it.isAccepted() }
    val outgoingRequests = friendships.filter { it.isOutgoingPending(currentUserId) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.friends_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = stringResource(R.string.friends_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "${myProfile?.totalBumps ?: 0L}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }

            // Feedback banner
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

            // My Bump profile (name only required; optional extras collapsed)
            item {
                BumpProfileCard(
                    settings = settings,
                    myProfileState = myProfileState,
                    isSaving = isSavingProfile,
                    onSelectMood = onSelectMood,
                    onSaveProfile = onSaveProfile,
                )
            }

            // Search real friends by name
            item {
                BumpFriendSearchCard(
                    currentUserId = currentUserId,
                    friendships = friendships,
                    searchResults = searchResults,
                    isSearching = isSearching,
                    hasProfile = myProfile != null,
                    onSearch = onSearchFriends,
                    onClearSearch = onClearSearch,
                    onSendRequest = onSendFriendRequest,
                )
            }

            // Real friendships list
            when (friendshipsState) {
                is SocialUiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }
                    }
                }
                is SocialUiState.Error -> {
                    item {
                        Text(
                            text = friendshipsState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                is SocialUiState.Success -> {
                    if (incomingRequests.isNotEmpty()) {
                        item {
                            Text(
                                text = "Cereri primite (${incomingRequests.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        items(incomingRequests, key = { "in_${it.id}" }) { req ->
                            RealFriendCard(
                                currentUserId = currentUserId,
                                friendship = req,
                                onAccept = { onAcceptRequest(req) },
                                onRemove = { onRemoveFriendship(req) },
                                onBump = { onBumpRealFriend(req) },
                                onOpenChat = { onOpenFriendChat(req.id) },
                            )
                        }
                    }

                    item {
                        Text(
                            text = "Prietenii mei (${acceptedFriends.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    if (acceptedFriends.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = "Nu ai încă prieteni adăugați. Caută o persoană reală după nume mai sus și trimite-i o cerere!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        items(acceptedFriends, key = { "acc_${it.id}" }) { friend ->
                            RealFriendCard(
                                currentUserId = currentUserId,
                                friendship = friend,
                                onAccept = {},
                                onRemove = { onRemoveFriendship(friend) },
                                onBump = { onBumpRealFriend(friend) },
                                onOpenChat = { onOpenFriendChat(friend.id) },
                            )
                        }
                    }

                    if (outgoingRequests.isNotEmpty()) {
                        item {
                            Text(
                                text = "Cereri trimise (${outgoingRequests.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        items(outgoingRequests, key = { "out_${it.id}" }) { req ->
                            RealFriendCard(
                                currentUserId = currentUserId,
                                friendship = req,
                                onAccept = {},
                                onRemove = { onRemoveFriendship(req) },
                                onBump = {},
                                onOpenChat = {},
                            )
                        }
                    }
                }
            }

            // Real friends privacy note
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.friends_ai_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
