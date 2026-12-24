package com.example.data

import com.example.model.CoupleNote
import com.example.model.MemoryPhoto
import com.example.model.MilestoneLevel
import com.example.model.NoteMood
import com.example.model.NoteReply
import com.example.model.RelationshipSettings
import com.google.firebase.Firebase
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
import java.util.UUID

class CoupleCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private val random = SecureRandom()

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Devam etmek için Google ile giriş yapmalısınız.")
    }

    private fun generateCoupleCode(): String {
        val alphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(6) {
            repeat(6) { append(alphabet[random.nextInt(alphabet.length)]) }
        }
    }

    fun observeUserProfile(userId: String): Flow<CloudUserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeCoupleSpace(coupleId: String): Flow<CloudCoupleSpace?> = flow {
        val uid = requireUserId()
        val path = "couples/$coupleId"
        emitAll(
            db.collection("couples").document(coupleId)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(CloudCoupleSpace::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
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

    fun observeLevels(coupleId: String, uid: String): Flow<List<MilestoneLevel>> = flow {
        val path = "couples/$coupleId/levels"
        emitAll(
            db.collection("couples").document(coupleId).collection("levels")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudLevel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                        .sortedWith(compareBy<MilestoneLevel> { it.requiredSeconds }.thenBy { it.levelNumber })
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

    fun observeMemories(coupleId: String, uid: String): Flow<List<MemoryPhoto>> = flow {
        val path = "couples/$coupleId/memories"
        emitAll(
            db.collection("couples").document(coupleId).collection("memories")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudMemory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                        .sortedByDescending { it.dateEpochMillis }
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

    fun observeNotes(coupleId: String, uid: String): Flow<List<CoupleNote>> = flow {
        val path = "couples/$coupleId/notes"
        emitAll(
            db.collection("couples").document(coupleId).collection("notes")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudCoupleNote::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                        .sortedWith(compareByDescending<CoupleNote> { it.isPinned }.thenByDescending { it.createdAtMillis })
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

    fun observeNoteReplies(coupleId: String, uid: String): Flow<List<NoteReply>> = flow {
        val path = "couples/$coupleId/noteReplies"
        emitAll(
            db.collection("couples").document(coupleId).collection("noteReplies")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CloudNoteReply::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                        .sortedBy { it.createdAtMillis }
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

    suspend fun ensureUserAndCouple(displayName: String): Result<String> {
        var path = "users"
        return try {
            val uid = requireUserId()
            val safeName = displayName.trim().ifBlank { "Sevgilim" }.take(40)
            val userRef = db.collection("users").document(uid)
            path = userRef.path
            val userSnap = userRef.get().await()

            val existingCoupleId = if (userSnap.exists()) {
                userSnap.getString("coupleId")?.takeIf { it.isNotBlank() }
            } else null

            if (existingCoupleId != null) {
                return Result.success(existingCoupleId)
            }

            // Create a brand-new private couple space with a 6-character invite code
            var newCode = generateCoupleCode()
            var coupleRef = db.collection("couples").document(newCode)
            // Ensure rare collision is avoided
            val existing = runCatching { coupleRef.get().await() }.getOrNull()
            if (existing != null && existing.exists()) {
                newCode = generateCoupleCode() + (1..9).random()
                coupleRef = db.collection("couples").document(newCode)
            }

            path = coupleRef.path
            coupleRef.set(
                mapOf(
                    "ownerId" to uid,
                    "memberUids" to listOf(uid),
                    "partnerOne" to safeName,
                    "partnerTwo" to "Sevgilim",
                    "motto" to "Seni çok seviyorum sevgilim",
                    "startEpochMillis" to RelationshipSettings.defaultStartEpochMillis(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            // Seed default 12 milestone levels
            seedDefaultLevels(newCode, listOf(uid))

            // Save user profile pointing to this coupleId
            path = userRef.path
            if (userSnap.exists()) {
                userRef.update(
                    mapOf(
                        "coupleId" to newCode,
                        "displayName" to safeName,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                userRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "coupleId" to newCode,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            Result.success(newCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun seedDefaultLevels(coupleId: String, memberUids: List<String>) {
        val batch = db.batch()
        val levelsCol = db.collection("couples").document(coupleId).collection("levels")
        for (entity in DefaultLevels.createSeedLevels()) {
            val docRef = levelsCol.document(entity.id)
            batch.set(
                docRef,
                mapOf(
                    "memberUids" to memberUids,
                    "levelNumber" to entity.levelNumber.toLong(),
                    "title" to entity.title,
                    "requiredSeconds" to entity.requiredSeconds,
                    "subtitle" to entity.subtitle,
                    "loveLetter" to entity.loveLetter,
                    "iconKey" to entity.iconKey,
                    "custom" to entity.isCustom,
                    "claimed" to entity.isClaimed,
                    "customNote" to entity.customNote,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
        }
        batch.commit().await()
    }

    suspend fun joinCoupleByCode(rawCode: String): Result<String> {
        val code = rawCode.trim().uppercase().replace(" ", "")
        if (code.length < 4 || code.length > 20 || !code.matches(Regex("^[A-Z0-9_-]+$"))) {
            return Result.failure(IllegalArgumentException("Lütfen geçerli bir eşleşme kodu girin."))
        }
        var path = "couples/$code"
        return try {
            val uid = requireUserId()
            val coupleRef = db.collection("couples").document(code)
            val snap = coupleRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("Bu kod ile eşleşen bir hikaye bulunamadı."))
            }
            val currentMembers = (snap.get("memberUids") as? List<*>)
                ?.filterIsInstance<String>()
                ?: emptyList()

            if (uid !in currentMembers) {
                if (currentMembers.size >= 2) {
                    return Result.failure(IllegalStateException("Bu ortak alan zaten iki kişiyle dolu."))
                }
                val updatedMembers = (currentMembers + uid).distinct()
                coupleRef.update(
                    mapOf(
                        "memberUids" to updatedMembers,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }

            val userRef = db.collection("users").document(uid)
            path = userRef.path
            userRef.update(
                mapOf(
                    "coupleId" to code,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun backfillMemberUids(coupleId: String, currentMembers: List<String>) {
        if (currentMembers.size < 2) return
        val uid = auth.currentUser?.uid ?: return
        if (uid !in currentMembers) return
        runCatching {
            val levelsCol = db.collection("couples").document(coupleId).collection("levels")
            val levelsSnap = levelsCol.whereArrayContains("memberUids", uid).get().await()
            for (doc in levelsSnap.documents) {
                val docMembers = (doc.get("memberUids") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                if (docMembers.toSet() != currentMembers.toSet()) {
                    doc.reference.update(
                        mapOf("memberUids" to currentMembers, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }

            val memCol = db.collection("couples").document(coupleId).collection("memories")
            val memSnap = memCol.whereArrayContains("memberUids", uid).get().await()
            for (doc in memSnap.documents) {
                val docMembers = (doc.get("memberUids") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                if (docMembers.toSet() != currentMembers.toSet()) {
                    doc.reference.update(
                        mapOf("memberUids" to currentMembers, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }

            val notesCol = db.collection("couples").document(coupleId).collection("notes")
            val notesSnap = notesCol.whereArrayContains("memberUids", uid).get().await()
            for (doc in notesSnap.documents) {
                val docMembers = (doc.get("memberUids") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                if (docMembers.toSet() != currentMembers.toSet()) {
                    doc.reference.update(
                        mapOf("memberUids" to currentMembers, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }

            val repliesCol = db.collection("couples").document(coupleId).collection("noteReplies")
            val repliesSnap = repliesCol.whereArrayContains("memberUids", uid).get().await()
            for (doc in repliesSnap.documents) {
                val docMembers = (doc.get("memberUids") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                if (docMembers.toSet() != currentMembers.toSet()) {
                    doc.reference.update(
                        mapOf("memberUids" to currentMembers, "updatedAt" to FieldValue.serverTimestamp())
                    ).await()
                }
            }
        }.onFailure { e ->
            if (e is CancellationException) throw e
            handleFirestoreError(e, OperationType.UPDATE, "couples/$coupleId")
        }
    }

    suspend fun updateCoupleProfile(
        coupleId: String,
        partnerOne: String,
        partnerTwo: String,
        motto: String,
        startEpochMillis: Long,
    ): Result<Unit> {
        val path = "couples/$coupleId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "partnerOne" to partnerOne.trim().ifBlank { "Sen" }.take(40),
                    "partnerTwo" to partnerTwo.trim().ifBlank { "Ben" }.take(40),
                    "motto" to motto.trim().take(160),
                    "startEpochMillis" to startEpochMillis.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCoverPhoto(coupleId: String, dataUrl: String?): Result<Unit> {
        val path = "couples/$coupleId"
        return try {
            requireUserId()
            val value: Any = if (dataUrl.isNullOrBlank()) FieldValue.delete() else dataUrl
            db.document(path).update(
                mapOf(
                    "coverPhotoDataUrl" to value,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setLevelClaimed(coupleId: String, levelId: String, claimed: Boolean): Result<Unit> {
        val path = "couples/$coupleId/levels/$levelId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "claimed" to claimed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLevelNote(coupleId: String, levelId: String, note: String): Result<Unit> {
        val path = "couples/$coupleId/levels/$levelId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "customNote" to note.trim().take(1000),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addCustomLevel(
        coupleId: String,
        memberUids: List<String>,
        nextLevelNumber: Int,
        title: String,
        requiredDays: Long,
        subtitle: String,
        loveLetter: String,
        iconKey: String,
    ): Result<Unit> {
        val levelId = "custom_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        val path = "couples/$coupleId/levels/$levelId"
        return try {
            requireUserId()
            db.document(path).set(
                mapOf(
                    "memberUids" to memberUids,
                    "levelNumber" to nextLevelNumber.coerceIn(1, 500).toLong(),
                    "title" to title.trim().take(80),
                    "requiredSeconds" to requiredDays.coerceAtLeast(0L) * 86_400L,
                    "subtitle" to subtitle.trim().ifBlank { "$requiredDays. gün özel anımız" }.take(160),
                    "loveLetter" to loveLetter.trim().ifBlank { "Bu özel günü birlikte kutlamak için sabırsızlanıyorum." }.take(1200),
                    "iconKey" to iconKey.take(30),
                    "custom" to true,
                    "claimed" to false,
                    "customNote" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomLevel(coupleId: String, levelId: String): Result<Unit> {
        val path = "couples/$coupleId/levels/$levelId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addMemory(
        coupleId: String,
        memberUids: List<String>,
        photoDataUrl: String,
        caption: String,
        location: String,
        dateEpochMillis: Long,
        levelId: String?,
        isFavorite: Boolean,
    ): Result<Unit> {
        val memoryId = "mem_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "couples/$coupleId/memories/$memoryId"
        return try {
            val uid = requireUserId()
            val payload = mutableMapOf<String, Any?>(
                "memberUids" to memberUids,
                "authorId" to uid,
                "photoDataUrl" to photoDataUrl,
                "caption" to caption.trim().take(240),
                "location" to location.trim().take(120),
                "dateEpochMillis" to dateEpochMillis.coerceAtLeast(0L),
                "levelId" to levelId?.takeIf { it.isNotBlank() },
                "favorite" to isFavorite,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            @Suppress("UNCHECKED_CAST")
            db.document(path).set(payload as Map<String, Any>).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateMemory(
        coupleId: String,
        memoryId: String,
        caption: String,
        location: String,
        levelId: String?,
        dateEpochMillis: Long,
        isFavorite: Boolean,
    ): Result<Unit> {
        val path = "couples/$coupleId/memories/$memoryId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "caption" to caption.trim().take(240),
                    "location" to location.trim().take(120),
                    "levelId" to (levelId?.takeIf { it.isNotBlank() } ?: FieldValue.delete()),
                    "dateEpochMillis" to dateEpochMillis.coerceAtLeast(0L),
                    "favorite" to isFavorite,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setMemoryFavorite(coupleId: String, memoryId: String, isFavorite: Boolean): Result<Unit> {
        val path = "couples/$coupleId/memories/$memoryId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "favorite" to isFavorite,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMemory(coupleId: String, memoryId: String): Result<Unit> {
        val path = "couples/$coupleId/memories/$memoryId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addNote(
        coupleId: String,
        memberUids: List<String>,
        authorName: String,
        message: String,
        mood: NoteMood,
        durationMinutes: Long,
        isPinned: Boolean,
    ): Result<Unit> {
        val noteId = "note_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "couples/$coupleId/notes/$noteId"
        return try {
            val uid = requireUserId()
            val cleanDuration = durationMinutes.coerceIn(0L, 525_600L)
            val expiresAt = if (cleanDuration <= 0L) 0L else System.currentTimeMillis() + cleanDuration * 60_000L
            db.document(path).set(
                mapOf(
                    "memberUids" to memberUids,
                    "authorId" to uid,
                    "authorName" to authorName.trim().ifBlank { "Sevgilim" }.take(40),
                    "message" to message.trim().take(600),
                    "mood" to mood.key,
                    "durationMinutes" to cleanDuration,
                    "expiresAtMillis" to expiresAt,
                    "pinned" to isPinned,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun setNotePinned(coupleId: String, noteId: String, pinned: Boolean): Result<Unit> {
        val path = "couples/$coupleId/notes/$noteId"
        return try {
            requireUserId()
            db.document(path).update(
                mapOf(
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(coupleId: String, noteId: String): Result<Unit> {
        val path = "couples/$coupleId/notes/$noteId"
        return try {
            val uid = requireUserId()
            // Best-effort cleanup of replies belonging to this note
            runCatching {
                val repliesSnap = db.collection("couples").document(coupleId)
                    .collection("noteReplies")
                    .whereArrayContains("memberUids", uid)
                    .get()
                    .await()
                val batch = db.batch()
                var count = 0
                for (doc in repliesSnap.documents) {
                    if (doc.getString("noteId") == noteId) {
                        batch.delete(doc.reference)
                        count++
                    }
                }
                if (count > 0) batch.commit().await()
            }
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addNoteReply(
        coupleId: String,
        memberUids: List<String>,
        noteId: String,
        authorName: String,
        message: String,
    ): Result<Unit> {
        val replyId = "rep_${UUID.randomUUID().toString().replace("-", "").take(12)}"
        val path = "couples/$coupleId/noteReplies/$replyId"
        return try {
            val uid = requireUserId()
            db.document(path).set(
                mapOf(
                    "memberUids" to memberUids,
                    "noteId" to noteId,
                    "authorId" to uid,
                    "authorName" to authorName.trim().ifBlank { "Sevgilim" }.take(40),
                    "message" to message.trim().take(400),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNoteReply(coupleId: String, replyId: String): Result<Unit> {
        val path = "couples/$coupleId/noteReplies/$replyId"
        return try {
            requireUserId()
            db.document(path).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun CloudLevel.toDomain() = MilestoneLevel(
        id = id,
        levelNumber = levelNumber.toInt(),
        title = title,
        requiredSeconds = requiredSeconds,
        subtitle = subtitle,
        loveLetter = loveLetter,
        iconKey = iconKey,
        isCustom = custom,
        isClaimed = claimed,
        customNote = customNote,
    )

    private fun CloudMemory.toDomain() = MemoryPhoto(
        id = id.hashCode().toLong(),
        cloudId = id,
        filePath = photoDataUrl,
        caption = caption,
        location = location,
        dateEpochMillis = dateEpochMillis,
        levelId = levelId,
        isFavorite = favorite,
        createdAt = createdAt?.toDate()?.time ?: dateEpochMillis,
    )

    private fun CloudCoupleNote.toDomain() = CoupleNote(
        id = id,
        authorId = authorId,
        authorName = authorName,
        message = message,
        mood = NoteMood.fromKey(mood),
        durationMinutes = durationMinutes,
        expiresAtMillis = expiresAtMillis,
        isPinned = pinned,
        createdAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
    )

    private fun CloudNoteReply.toDomain() = NoteReply(
        id = id,
        noteId = noteId,
        authorId = authorId,
        authorName = authorName,
        message = message,
        createdAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
    )
}
