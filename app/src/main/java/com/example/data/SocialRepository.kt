package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SocialRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Trebuie să fii conectat cu Google înainte de a accesa prietenii.")
        }
        return uid
    }

    fun observeMyProfile(): Flow<PublicProfile?> = flow {
        val uid = requireUserId()
        val path = "public_profiles/$uid"
        emitAll(
            db.collection("public_profiles").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        PublicProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveProfile(
        displayName: String,
        rawUsername: String = "",
        ageTier: AgeTier,
        colorOption: KidColorOption,
        mood: KidMood,
        statusText: String = "",
        isExisting: Boolean,
        existingUsername: String? = null,
    ): Result<PublicProfile> {
        var docPath = "public_profiles/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanDisplay = displayName.trim().take(30)
            val normalizedInput = UsernameRules.normalizeUsername(rawUsername)
            val cleanUsername = when {
                normalizedInput.isNotBlank() -> normalizedInput
                !existingUsername.isNullOrBlank() -> existingUsername
                else -> UsernameRules.generateHandle(cleanDisplay, uid)
            }
            val cleanStatus = statusText.trim().take(60)
            require(UsernameRules.isValidDisplayName(cleanDisplay)) {
                "Numele trebuie să aibă între 2 și 30 de caractere."
            }
            require(UsernameRules.isValidUsername(cleanUsername)) {
                "Username opțional invalid (3–24 litere mici, cifre, _ sau .)."
            }

            val docRef = db.collection("public_profiles").document(uid)
            docPath = docRef.path
            val searchName = UsernameRules.normalizeSearchName(cleanDisplay)

            if (isExisting) {
                docRef.update(
                    mapOf(
                        "username" to cleanUsername,
                        "displayName" to cleanDisplay,
                        "searchName" to searchName,
                        "ageTier" to ageTier.id,
                        "colorId" to colorOption.id,
                        "moodId" to mood.id,
                        "statusText" to cleanStatus,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "username" to cleanUsername,
                    "displayName" to cleanDisplay,
                    "searchName" to searchName,
                    "ageTier" to ageTier.id,
                    "colorId" to colorOption.id,
                    "moodId" to mood.id,
                    "statusText" to cleanStatus,
                    "totalBumps" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }

            Result.success(
                PublicProfile(
                    id = uid,
                    userId = uid,
                    username = cleanUsername,
                    displayName = cleanDisplay,
                    searchName = searchName,
                    ageTier = ageTier.id,
                    colorId = colorOption.id,
                    moodId = mood.id,
                    statusText = cleanStatus,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isExisting) OperationType.UPDATE else OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun searchProfilesByName(rawQuery: String): Result<List<PublicProfile>> {
        val path = "public_profiles"
        return try {
            val myUid = requireUserId()
            val trimmed = rawQuery.trim()
            if (trimmed.isEmpty()) {
                return Result.success(emptyList())
            }

            val snapshot = if (trimmed.startsWith("@")) {
                val cleanHandle = UsernameRules.normalizeUsername(trimmed)
                if (cleanHandle.isEmpty()) return Result.success(emptyList())
                db.collection("public_profiles")
                    .whereEqualTo("username", cleanHandle)
                    .limit(10)
                    .get()
                    .await()
            } else {
                val cleanName = UsernameRules.normalizeSearchName(trimmed)
                db.collection("public_profiles")
                    .orderBy("searchName")
                    .startAt(cleanName)
                    .endAt(cleanName + "\uf8ff")
                    .limit(20)
                    .get()
                    .await()
            }

            val matches = snapshot.toObjects(
                PublicProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).filter { it.userId != myUid }

            Result.success(matches)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    fun observeFriendships(): Flow<List<Friendship>> = flow {
        val uid = requireUserId()
        val path = "friendships"
        emitAll(
            db.collection("friendships")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Friendship::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending {
                        it.lastMessageAt?.toDate()?.time
                            ?: it.lastBumpAt?.toDate()?.time
                            ?: it.updatedAt?.toDate()?.time
                            ?: 0L
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun sendFriendRequest(
        myProfile: PublicProfile,
        targetProfile: PublicProfile,
    ): Result<Unit> {
        var docPath = "friendships"
        return try {
            val uid = requireUserId()
            require(targetProfile.userId.isNotBlank() && targetProfile.userId != uid) {
                "Nu te poți adăuga pe tine însuți."
            }
            val fId = Friendship.deterministicId(uid, targetProfile.userId)
            val docRef = db.collection("friendships").document(fId)
            docPath = docRef.path

            val payload = mapOf(
                "memberUids" to listOf(uid, targetProfile.userId).sorted(),
                "senderId" to uid,
                "receiverId" to targetProfile.userId,
                "senderName" to myProfile.displayName.take(30),
                "senderColorId" to myProfile.colorId,
                "receiverName" to targetProfile.displayName.take(30),
                "receiverColorId" to targetProfile.colorId,
                "status" to Friendship.STATUS_PENDING,
                "bumpCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(
        friendship: Friendship,
        myProfile: PublicProfile,
    ): Result<Unit> {
        val docPath = "friendships/${friendship.id}"
        return try {
            val uid = requireUserId()
            require(friendship.receiverId == uid) { "Doar destinatarul poate accepta cererea." }
            db.collection("friendships").document(friendship.id)
                .update(
                    mapOf(
                        "status" to Friendship.STATUS_ACCEPTED,
                        "receiverName" to myProfile.displayName.take(30),
                        "receiverColorId" to myProfile.colorId,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeFriendship(friendshipId: String): Result<Unit> {
        val docPath = "friendships/$friendshipId"
        return try {
            requireUserId()
            db.collection("friendships").document(friendshipId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendBumpToFriend(
        friendship: Friendship,
        myProfile: PublicProfile,
    ): Result<Unit> {
        val docPath = "friendships/${friendship.id}"
        return try {
            val uid = requireUserId()
            require(friendship.isAccepted()) { "Acceptați mai întâi cererea de prietenie." }

            val fRef = db.collection("friendships").document(friendship.id)
            fRef.update(
                mapOf(
                    "lastBumpBy" to uid,
                    "lastBumpAt" to FieldValue.serverTimestamp(),
                    "bumpCount" to friendship.bumpCount + 1L,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val msgRef = fRef.collection("messages").document()
            msgRef.set(
                mapOf(
                    "memberUids" to friendship.memberUids,
                    "senderId" to uid,
                    "senderName" to myProfile.displayName.take(30),
                    "text" to "${myProfile.displayName} ți-a trimis un Bump!",
                    "kind" to FriendMessage.KIND_BUMP,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            db.collection("public_profiles").document(uid)
                .update(
                    mapOf(
                        "totalBumps" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeMessages(friendshipId: String): Flow<List<FriendMessage>> = flow {
        val uid = requireUserId()
        val path = "friendships/$friendshipId/messages"
        emitAll(
            db.collection("friendships").document(friendshipId)
                .collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FriendMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun sendFriendMessage(
        friendship: Friendship,
        myProfile: PublicProfile,
        rawText: String,
    ): Result<Unit> {
        var docPath = "friendships/${friendship.id}/messages"
        return try {
            val uid = requireUserId()
            val cleanText = rawText.trim().take(500)
            require(cleanText.isNotEmpty()) { "Mesajul nu poate fi gol." }
            require(friendship.isAccepted()) { "Prietenia nu este activă." }

            val fRef = db.collection("friendships").document(friendship.id)
            val msgRef = fRef.collection("messages").document()
            docPath = msgRef.path

            msgRef.set(
                mapOf(
                    "memberUids" to friendship.memberUids,
                    "senderId" to uid,
                    "senderName" to myProfile.displayName.take(30),
                    "text" to cleanText,
                    "kind" to FriendMessage.KIND_TEXT,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            fRef.update(
                mapOf(
                    "lastMessageText" to cleanText.take(200),
                    "lastMessageSenderId" to uid,
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
