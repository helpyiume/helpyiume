package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val username: String = "",
    val displayName: String = "",
    val searchName: String = "",
    val ageTier: String = AgeTier.JUNIOR.id,
    val colorId: String = KidColorOption.GOOGLE_BLUE.id,
    val moodId: String = KidMood.HAPPY.id,
    val statusText: String = "",
    val totalBumps: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun resolvedColor(): KidColorOption = KidColorOption.fromId(colorId)
    fun resolvedMood(): KidMood = KidMood.fromId(moodId)
    fun resolvedTier(): AgeTier = AgeTier.entries.firstOrNull { it.id == ageTier } ?: AgeTier.JUNIOR
}

@Keep
@IgnoreExtraProperties
data class Friendship(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val senderId: String = "",
    val receiverId: String = "",
    val senderName: String = "",
    val senderColorId: String = KidColorOption.GOOGLE_BLUE.id,
    val receiverName: String = "",
    val receiverColorId: String = KidColorOption.GOOGLE_BLUE.id,
    val status: String = STATUS_PENDING,
    val bumpCount: Long = 0L,
    val lastBumpBy: String? = null,
    @ServerTimestamp val lastBumpAt: Timestamp? = null,
    val lastMessageText: String? = null,
    val lastMessageSenderId: String? = null,
    @ServerTimestamp val lastMessageAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun otherUserId(myUid: String): String =
        if (senderId == myUid) receiverId else senderId

    fun otherName(myUid: String): String =
        if (senderId == myUid) receiverName else senderName

    fun otherColor(myUid: String): KidColorOption =
        KidColorOption.fromId(if (senderId == myUid) receiverColorId else senderColorId)

    fun isAccepted(): Boolean = status == STATUS_ACCEPTED
    fun isIncomingPending(myUid: String): Boolean = status == STATUS_PENDING && receiverId == myUid
    fun isOutgoingPending(myUid: String): Boolean = status == STATUS_PENDING && senderId == myUid

    companion object {
        const val STATUS_PENDING = "pending"
        const val STATUS_ACCEPTED = "accepted"

        fun deterministicId(uidA: String, uidB: String): String {
            val sorted = listOf(uidA, uidB).sorted()
            return "${sorted[0]}_${sorted[1]}"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class FriendMessage(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val kind: String = KIND_TEXT,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    companion object {
        const val KIND_TEXT = "text"
        const val KIND_BUMP = "bump"
    }
}

sealed interface SocialUiState<out T> {
    data object Loading : SocialUiState<Nothing>
    data class Success<T>(val data: T) : SocialUiState<T>
    data class Error(val message: String) : SocialUiState<Nothing>
}

object UsernameRules {
    private val allowedCharsRegex = Regex("[^a-z0-9_.]")
    private val combiningMarksRegex = Regex("\\p{InCombiningDiacriticalMarks}+")

    fun normalizeUsername(raw: String): String =
        java.text.Normalizer.normalize(raw.trim().removePrefix("@").lowercase(), java.text.Normalizer.Form.NFD)
            .replace(combiningMarksRegex, "")
            .replace(allowedCharsRegex, "")

    fun normalizeSearchName(raw: String): String =
        java.text.Normalizer.normalize(raw.trim().lowercase(), java.text.Normalizer.Form.NFD)
            .replace(combiningMarksRegex, "")

    fun generateHandle(displayName: String, uid: String): String {
        val base = normalizeSearchName(displayName)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(16)
            .ifEmpty { "user" }
        val suffix = uid.lowercase().replace(Regex("[^a-z0-9]"), "").take(5).ifEmpty { "1234" }
        val raw = "${base}_$suffix".take(24).trimEnd('_', '.')
        return if (raw.length >= 3) raw else "${raw}123".take(24)
    }

    fun isValidUsername(username: String): Boolean =
        username.length in 3..24 && username.matches(Regex("^[a-z0-9_.]+$"))

    fun isValidDisplayName(name: String): Boolean =
        name.trim().length in 2..30
}
