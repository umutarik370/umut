package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.CoupleNote
import com.example.model.NoteReply

class NoteNotificationHelper(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    init {
        ensureChannel()
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Sevgili Notları",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Sevgilin yeni bir not bıraktığında veya cevabını yazdığında haber verir."
                enableVibration(true)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun wasNoteNotified(noteId: String): Boolean =
        prefs.getStringSet(KEY_NOTIFIED_NOTES, emptySet())?.contains(noteId) == true

    fun markNoteNotified(noteId: String) {
        val current = (prefs.getStringSet(KEY_NOTIFIED_NOTES, emptySet()) ?: emptySet()).toMutableSet()
        current.add(noteId)
        // Keep set bounded so SharedPreferences stays lightweight
        val trimmed = if (current.size > 200) current.toList().takeLast(200).toSet() else current
        prefs.edit().putStringSet(KEY_NOTIFIED_NOTES, trimmed).apply()
    }

    fun wasReplyNotified(replyId: String): Boolean =
        prefs.getStringSet(KEY_NOTIFIED_REPLIES, emptySet())?.contains(replyId) == true

    fun markReplyNotified(replyId: String) {
        val current = (prefs.getStringSet(KEY_NOTIFIED_REPLIES, emptySet()) ?: emptySet()).toMutableSet()
        current.add(replyId)
        val trimmed = if (current.size > 300) current.toList().takeLast(300).toSet() else current
        prefs.edit().putStringSet(KEY_NOTIFIED_REPLIES, trimmed).apply()
    }

    fun showNewNoteNotification(note: CoupleNote) {
        if (wasNoteNotified(note.id)) return
        markNoteNotified(note.id)
        if (!hasNotificationPermission()) return

        ensureChannel()
        val durationHint = if (note.isPermanent) {
            "Kalıcı not"
        } else {
            "${formatDurationShort(note.durationMinutes)} süreli not"
        }
        val title = "${note.mood.emoji} ${note.authorName.ifBlank { "Sevgilin" }} bir not bıraktı"
        val preview = "$durationHint • ${note.message}"
        postNotification(
            notificationId = note.id.hashCode(),
            title = title,
            body = preview,
            bigText = "${note.message}\n($durationHint)",
        )
    }

    fun showNewReplyNotification(reply: NoteReply, parentNoteMessage: String?) {
        if (wasReplyNotified(reply.id)) return
        markReplyNotified(reply.id)
        if (!hasNotificationPermission()) return

        ensureChannel()
        val title = "💌 ${reply.authorName.ifBlank { "Sevgilin" }} notuna cevap yazdı"
        val contextLine = if (!parentNoteMessage.isNullOrBlank()) {
            "“${parentNoteMessage.take(45)}” → ${reply.message}"
        } else {
            reply.message
        }
        postNotification(
            notificationId = reply.id.hashCode(),
            title = title,
            body = reply.message,
            bigText = contextLine,
        )
    }

    private fun postNotification(
        notificationId: Int,
        title: String,
        body: String,
        bigText: String,
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_NOTES)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    private fun formatDurationShort(minutes: Long): String = when {
        minutes <= 0L -> "Kalıcı"
        minutes % 10_080L == 0L -> "${minutes / 10_080L} hafta"
        minutes % 1_440L == 0L -> "${minutes / 1_440L} gün"
        minutes % 60L == 0L -> "${minutes / 60L} saat"
        else -> "$minutes dk"
    }

    companion object {
        const val CHANNEL_ID = "couple_notes_channel"
        const val EXTRA_OPEN_TAB = "open_tab"
        const val TAB_NOTES = "notes"
        private const val PREFS_NAME = "note_notification_prefs"
        private const val KEY_NOTIFIED_NOTES = "notified_note_ids"
        private const val KEY_NOTIFIED_REPLIES = "notified_reply_ids"
    }
}
