package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val coupleId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudCoupleSpace(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val memberUids: List<String> = emptyList(),
    val partnerOne: String = "Sen",
    val partnerTwo: String = "Ben",
    val motto: String = "Seni çok seviyorum sevgilim",
    val startEpochMillis: Long = 0L,
    val coverPhotoDataUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudLevel(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val levelNumber: Long = 1L,
    val title: String = "",
    val requiredSeconds: Long = 0L,
    val subtitle: String = "",
    val loveLetter: String = "",
    val iconKey: String = "petal",
    val custom: Boolean = false,
    val claimed: Boolean = false,
    val customNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudMemory(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val authorId: String = "",
    val photoDataUrl: String = "",
    val caption: String = "",
    val location: String = "",
    val dateEpochMillis: Long = 0L,
    val levelId: String? = null,
    val favorite: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudCoupleNote(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val authorId: String = "",
    val authorName: String = "",
    val message: String = "",
    val mood: String = "love",
    val durationMinutes: Long = 0L,
    val expiresAtMillis: Long = 0L,
    val pinned: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudNoteReply(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val noteId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val message: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
