package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.security.SecureRandom

@Keep
@IgnoreExtraProperties
data class AdminAccessConfig(
    val salt: String = "",
    val codeDoubleHash: String = "",
    val enabled: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminAnnouncement(
    val message: String = "",
    val active: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AdminMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = "admin",
    val codeProof: String = "",
    @ServerTimestamp val grantedAt: Timestamp? = null,
)

object AdminCrypto {
    private const val DOMAIN_PREFIX = "helptiume-admin-v1:"
    private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val secureRandom = SecureRandom()

    fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun clientCodeProof(rawCode: String): String =
        sha256Hex(DOMAIN_PREFIX + rawCode.trim().lowercase())

    fun computeDoubleHash(salt: String, codeProof: String): String =
        sha256Hex("$salt:$codeProof")

    fun generateSaltHex(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun generateReadableAdminCode(): String {
        fun chunk(len: Int) = (1..len)
            .map { CODE_ALPHABET[secureRandom.nextInt(CODE_ALPHABET.length)] }
            .joinToString("")
        return "HPT-${chunk(4)}-${chunk(4)}"
    }
}

class AdminRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    companion object {
        private const val OWNER_EMAIL = "bvictorilie@gmail.com"
    }

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Trebuie să fii conectat cu Google.")
        }
        return uid
    }

    fun isCurrentUserOwner(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(OWNER_EMAIL, ignoreCase = true)
    }

    fun observeIsAdmin(): Flow<Boolean> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(false)
            return@flow
        }
        if (isCurrentUserOwner()) {
            emit(true)
            return@flow
        }
        val path = "admins/$uid"
        emitAll(
            db.collection("admins").document(uid)
                .snapshots()
                .map { it.exists() }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    val toLog = fe ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    emit(false)
                }
        )
    }

    fun observeAnnouncement(): Flow<AdminAnnouncement?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "admin_config/announcement"
        emitAll(
            db.collection("admin_config").document("announcement")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(
                        AdminAnnouncement::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    val toLog = fe ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    fun observeAccessConfig(): Flow<AdminAccessConfig?> = flow {
        val uid = auth.currentUser?.uid ?: run {
            emit(null)
            return@flow
        }
        val path = "admin_config/access"
        emitAll(
            db.collection("admin_config").document("access")
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(
                        AdminAccessConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    val toLog = fe ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    emit(null)
                }
        )
    }

    fun observeAdminsList(): Flow<List<AdminMember>> = flow {
        val uid = auth.currentUser?.uid ?: run {
            emitAll(flowOf(emptyList()))
            return@flow
        }
        val path = "admins"
        emitAll(
            db.collection("admins")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AdminMember::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.grantedAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    val toLog = fe ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    emit(emptyList())
                }
        )
    }

    fun observeProfilesForModeration(): Flow<List<PublicProfile>> = flow {
        val uid = auth.currentUser?.uid ?: run {
            emitAll(flowOf(emptyList()))
            return@flow
        }
        val path = "public_profiles"
        emitAll(
            db.collection("public_profiles")
                .limit(30)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        PublicProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val fe = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fe == null && error is CancellationException) throw error
                    val toLog = fe ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun claimAdminWithCode(rawCode: String, displayName: String): Result<Unit> {
        var docPath = "admins"
        return try {
            val uid = requireUserId()
            val trimmed = rawCode.trim()
            require(trimmed.length >= 4) { "Codul trebuie să aibă cel puțin 4 caractere." }

            val cleanName = displayName.trim().ifBlank {
                auth.currentUser?.displayName?.trim().orEmpty().ifBlank { "Admin" }
            }.take(40)

            val docRef = db.collection("admins").document(uid)
            docPath = docRef.path

            val codeProof = AdminCrypto.clientCodeProof(trimmed)
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "role" to "admin",
                    "codeProof" to codeProof,
                    "grantedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            val msg = if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                "Cod incorect sau dezactivat. Doar proprietarul aplicației poate oferi un cod valid."
            } else {
                e.localizedMessage ?: "Nu s-a putut verifica codul."
            }
            Result.failure(IllegalStateException(msg))
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAdminCode(rawCode: String, enabled: Boolean = true): Result<Unit> {
        val docPath = "admin_config/access"
        return try {
            val uid = requireUserId()
            val trimmed = rawCode.trim()
            require(trimmed.length >= 6) { "Codul secret trebuie să aibă cel puțin 6 caractere." }

            val salt = AdminCrypto.generateSaltHex()
            val proof = AdminCrypto.clientCodeProof(trimmed)
            val doubleHash = AdminCrypto.computeDoubleHash(salt, proof)

            db.collection("admin_config").document("access")
                .set(
                    mapOf(
                        "salt" to salt,
                        "codeDoubleHash" to doubleHash,
                        "enabled" to enabled,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setAdminCodeEnabled(current: AdminAccessConfig, enabled: Boolean): Result<Unit> {
        val docPath = "admin_config/access"
        return try {
            val uid = requireUserId()
            require(current.salt.isNotBlank() && current.codeDoubleHash.isNotBlank()) {
                "Setează întâi un cod secret."
            }
            db.collection("admin_config").document("access")
                .update(
                    mapOf(
                        "enabled" to enabled,
                        "updatedBy" to uid,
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

    suspend fun saveAnnouncement(message: String, active: Boolean): Result<Unit> {
        val docPath = "admin_config/announcement"
        return try {
            val uid = requireUserId()
            db.collection("admin_config").document("announcement")
                .set(
                    mapOf(
                        "message" to message.trim().take(240),
                        "active" to active,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteUserProfile(userId: String): Result<Unit> {
        val docPath = "public_profiles/$userId"
        return try {
            requireUserId()
            db.collection("public_profiles").document(userId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun revokeAdmin(userId: String): Result<Unit> {
        val docPath = "admins/$userId"
        return try {
            requireUserId()
            db.collection("admins").document(userId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
