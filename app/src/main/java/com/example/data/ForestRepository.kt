package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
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
import java.security.SecureRandom

class ForestRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private val secureRandom = SecureRandom()

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Google 로그인 후 이용해 주세요.")
    }

    fun generateInviteCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val sb = StringBuilder(8)
        repeat(8) {
            sb.append(alphabet[secureRandom.nextInt(alphabet.length)])
        }
        return sb.toString()
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val fsErr = extractFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    fun observeMyForests(userId: String): Flow<List<Forest>> = flow {
        val path = "forests"
        emitAll(
            db.collection("forests")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Forest::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsErr = extractFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    fun observeLetters(forestId: String, userId: String): Flow<List<Letter>> = flow {
        val path = "forests/$forestId/letters"
        emitAll(
            db.collection("forests").document(forestId)
                .collection("letters")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Letter::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val fsErr = extractFirestoreError(error)
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    suspend fun ensureUserProfile(defaultName: String): Result<UserProfile> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val docRef = db.collection("users").document(uid)
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                val profile = existingSnap.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                if (profile != null) {
                    return Result.success(profile)
                }
            }
            val safeName = defaultName.trim().ifBlank { "숲속 여행자" }.take(40)
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "soundEnabled" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(
                UserProfile(
                    id = uid,
                    userId = uid,
                    displayName = safeName,
                    soundEnabled = true,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        displayName: String? = null,
        activeForestId: String? = null,
        soundEnabled: Boolean? = null,
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid"
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(40)?.let {
                updates["displayName"] = it
            }
            activeForestId?.trim()?.takeIf { it.isNotEmpty() }?.take(128)?.let {
                updates["activeForestId"] = it
            }
            if (soundEnabled != null) {
                updates["soundEnabled"] = soundEnabled
            }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createForest(
        title: String,
        ownerName: String,
        welcomeNote: String,
    ): Result<Forest> {
        var docPath = "forests"
        return try {
            val uid = requireUserId()
            val code = generateInviteCode()
            val safeTitle = title.trim().ifBlank { "희망의 숲" }.take(60)
            val safeOwnerName = ownerName.trim().ifBlank { "숲속 여행자" }.take(40)
            val safeWelcome = welcomeNote.trim().take(500)
            docPath = "forests/$code"
            val payload = mapOf<String, Any?>(
                "inviteCode" to code,
                "title" to safeTitle,
                "ownerUid" to uid,
                "ownerName" to safeOwnerName,
                "memberUids" to listOf(uid),
                "welcomeNote" to safeWelcome.ifBlank { null },
                "discoveredSecrets" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null } as Map<String, Any>

            db.collection("forests").document(code).set(payload).await()
            updateProfile(displayName = safeOwnerName, activeForestId = code)

            Result.success(
                Forest(
                    id = code,
                    inviteCode = code,
                    title = safeTitle,
                    ownerUid = uid,
                    ownerName = safeOwnerName,
                    memberUids = listOf(uid),
                    welcomeNote = safeWelcome.ifBlank { null },
                    discoveredSecrets = 0L,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun joinForestByCode(rawCode: String, friendName: String): Result<Forest> {
        val code = parseInviteCode(rawCode)
        var docPath = "forests/$code"
        return try {
            val uid = requireUserId()
            require(code.matches(Regex("^[a-zA-Z0-9_\\-]{4,32}$"))) {
                "올바른 초대 코드를 입력해 주세요."
            }
            val safeFriendName = friendName.trim().ifBlank { "숲속 친구" }.take(40)
            val docRef = db.collection("forests").document(code)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                return Result.failure(IllegalArgumentException("해당 초대 코드의 희망의 숲을 찾을 수 없어요."))
            }
            val forest = snapshot.toObject(
                Forest::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            ) ?: return Result.failure(IllegalStateException("숲 정보를 불러오지 못했어요."))

            if (uid in forest.memberUids) {
                updateProfile(displayName = safeFriendName, activeForestId = code)
                return Result.success(forest)
            }
            if (forest.memberUids.size >= 2) {
                return Result.failure(IllegalStateException("이미 두 명의 친구가 함께하고 있는 숲이에요."))
            }

            val updatedMembers = (forest.memberUids + uid).distinct().take(2)
            docRef.update(
                mapOf(
                    "friendUid" to uid,
                    "friendName" to safeFriendName,
                    "memberUids" to updatedMembers,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            updateProfile(displayName = safeFriendName, activeForestId = code)

            Result.success(
                forest.copy(
                    friendUid = uid,
                    friendName = safeFriendName,
                    memberUids = updatedMembers,
                ),
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncLetterMembers(forest: Forest, letters: List<Letter>): Result<Unit> {
        if (forest.memberUids.size < 2) return Result.success(Unit)
        val forestId = forest.inviteCode.ifBlank { forest.id }
        var docPath = "forests/$forestId/letters"
        return try {
            requireUserId()
            val staleLetters = letters.filter { it.memberUids != forest.memberUids }
            for (letter in staleLetters) {
                if (letter.id.isBlank()) continue
                val ref = db.collection("forests").document(forestId)
                    .collection("letters").document(letter.id)
                docPath = ref.path
                ref.update(
                    mapOf(
                        "memberUids" to forest.memberUids,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendLetter(
        forest: Forest,
        senderName: String,
        recipientName: String,
        body: String,
        stampStyle: StampStyle,
        paperTone: PaperTone,
        doodleStyle: DoodleStyle,
    ): Result<Unit> {
        val forestId = forest.inviteCode.ifBlank { forest.id }
        var docPath = "forests/$forestId/letters"
        return try {
            val uid = requireUserId()
            val safeBody = body.trim()
            require(safeBody.isNotEmpty() && safeBody.length <= 2000) {
                "편지 내용은 1자 이상 2,000자 이하로 작성해 주세요."
            }
            val safeSender = senderName.trim().ifBlank { "너의 친구" }.take(40)
            val safeRecipient = recipientName.trim().ifBlank { "소중한 친구" }.take(40)

            val docRef = db.collection("forests").document(forestId)
                .collection("letters").document()
            docPath = docRef.path

            val payload = mapOf(
                "forestId" to forestId,
                "senderUid" to uid,
                "senderName" to safeSender,
                "recipientName" to safeRecipient,
                "body" to safeBody,
                "stampStyle" to stampStyle.name,
                "paperTone" to paperTone.name,
                "doodleStyle" to doodleStyle.name,
                "memberUids" to forest.memberUids.ifEmpty { listOf(uid) }.take(2),
                "readByUids" to listOf(uid),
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

    suspend fun markLetterRead(letter: Letter): Result<Unit> {
        val forestId = letter.forestId
        val letterId = letter.id
        var docPath = "forests/$forestId/letters/$letterId"
        return try {
            val uid = requireUserId()
            if (forestId.isBlank() || letterId.isBlank()) return Result.success(Unit)
            if (uid in letter.readByUids) return Result.success(Unit)
            val updatedReaders = (letter.readByUids + uid).distinct().take(2)
            val docRef = db.collection("forests").document(forestId)
                .collection("letters").document(letterId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "readByUids" to updatedReaders,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateDiscoveredSecrets(forest: Forest, newCount: Int): Result<Unit> {
        val forestId = forest.inviteCode.ifBlank { forest.id }
        var docPath = "forests/$forestId"
        return try {
            requireUserId()
            val clamped = newCount.coerceIn(0, 20).toLong()
            if (clamped <= forest.discoveredSecrets) return Result.success(Unit)
            db.collection("forests").document(forestId)
                .update(
                    mapOf(
                        "discoveredSecrets" to clamped,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateForestNames(
        forest: Forest,
        title: String,
        myName: String,
    ): Result<Unit> {
        val forestId = forest.inviteCode.ifBlank { forest.id }
        var docPath = "forests/$forestId"
        return try {
            val uid = requireUserId()
            val safeTitle = title.trim().ifBlank { "희망의 숲" }.take(60)
            val safeMyName = myName.trim().ifBlank { "숲속 여행자" }.take(40)
            val updates = mutableMapOf<String, Any>(
                "title" to safeTitle,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (uid == forest.ownerUid) {
                updates["ownerName"] = safeMyName
            } else {
                updates["friendName"] = safeMyName
            }
            db.collection("forests").document(forestId).update(updates).await()
            updateProfile(displayName = safeMyName)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        fun extractFirestoreError(error: Throwable): FirebaseFirestoreException? =
            generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()

        fun parseInviteCode(rawInput: String): String {
            val trimmed = rawInput.trim()
            if (trimmed.contains("code=", ignoreCase = true)) {
                val after = trimmed.substringAfter("code=", "").substringBefore("&").trim()
                if (after.isNotBlank()) return after.uppercase()
            }
            return trimmed.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }
        }
    }
}
