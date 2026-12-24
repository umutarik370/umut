package com.example.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

enum class AppThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Aydınlık"),
    DARK("Karanlık"),
}

data class RelationshipSettings(
    val partnerOne: String = "Sen",
    val partnerTwo: String = "Ben",
    val motto: String = "Her geçen saniye, seninle daha güzel.",
    val startEpochMillis: Long = defaultStartEpochMillis(),
    val coverPhotoPath: String? = null,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val hasCustomizedDate: Boolean = false,
) {
    val coupleDisplayTitle: String
        get() = "$partnerOne & $partnerTwo"

    companion object {
        fun defaultStartEpochMillis(): Long {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -45)
            cal.set(Calendar.HOUR_OF_DAY, 20)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }
    }
}

data class ElapsedBreakdown(
    val years: Int,
    val months: Int,
    val days: Int,
    val hours: Int,
    val minutes: Int,
    val seconds: Int,
    val totalDays: Long,
    val totalHours: Long,
    val totalMinutes: Long,
    val totalSeconds: Long,
    val totalWeeks: Long,
    val estimatedHeartbeats: Long,
    val isFuture: Boolean,
)

enum class LevelStatus {
    LOCKED,
    READY_TO_CLAIM,
    UNLOCKED,
}

data class MilestoneLevel(
    val id: String,
    val levelNumber: Int,
    val title: String,
    val requiredSeconds: Long,
    val subtitle: String,
    val loveLetter: String,
    val iconKey: String,
    val isCustom: Boolean = false,
    val isClaimed: Boolean = false,
    val customNote: String = "",
)

data class LevelUiModel(
    val level: MilestoneLevel,
    val status: LevelStatus,
    val progress: Float,
    val remainingSeconds: Long,
    val unlockEpochMillis: Long,
    val photoCount: Int,
)

data class MemoryPhoto(
    val id: Long = 0,
    val cloudId: String = "",
    val filePath: String,
    val caption: String,
    val location: String,
    val dateEpochMillis: Long,
    val levelId: String?,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

enum class NoteMood(val key: String, val label: String, val emoji: String) {
    LOVE("love", "Aşk", "♥"),
    MISS("miss", "Özledim", "💭"),
    SMILE("smile", "Gülümse", "😊"),
    HUG("hug", "Sarıl", "🤗"),
    KISS("kiss", "Öpücük", "😘"),
    STAR("star", "İyi ki", "✨");

    companion object {
        fun fromKey(key: String): NoteMood = entries.firstOrNull { it.key == key } ?: LOVE
    }
}

enum class NoteDurationOption(val minutes: Long, val label: String, val shortLabel: String) {
    TEN_MINUTES(10L, "10 Dakika", "10 dk"),
    ONE_HOUR(60L, "1 Saat", "1 saat"),
    SIX_HOURS(360L, "6 Saat", "6 saat"),
    ONE_DAY(1440L, "24 Saat", "24 saat"),
    ONE_WEEK(10080L, "1 Hafta", "1 hafta"),
    PERMANENT(0L, "Kalıcı", "Kalıcı"),
}

data class CoupleNote(
    val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val message: String = "",
    val mood: NoteMood = NoteMood.LOVE,
    val durationMinutes: Long = 0L,
    val expiresAtMillis: Long = 0L,
    val isPinned: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    val isPermanent: Boolean get() = durationMinutes <= 0L || expiresAtMillis <= 0L

    fun isExpired(nowMillis: Long): Boolean = !isPermanent && nowMillis >= expiresAtMillis

    fun remainingSeconds(nowMillis: Long): Long =
        if (isPermanent) Long.MAX_VALUE else ((expiresAtMillis - nowMillis) / 1000L).coerceAtLeast(0L)

    fun progressRemaining(nowMillis: Long): Float {
        if (isPermanent) return 1f
        val totalMs = (durationMinutes * 60_000L).coerceAtLeast(1L)
        return ((expiresAtMillis - nowMillis).toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
    }
}

data class NoteReply(
    val id: String = "",
    val noteId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val message: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

object TimeCalculator {
    private const val SECONDS_PER_MINUTE = 60L
    private const val SECONDS_PER_HOUR = 3600L
    private const val SECONDS_PER_DAY = 86_400L

    private val turkishLocale: Locale = Locale.forLanguageTag("tr-TR")

    fun calculateElapsed(startEpochMillis: Long, nowEpochMillis: Long): ElapsedBreakdown {
        val diffMillis = nowEpochMillis - startEpochMillis
        val isFuture = diffMillis < 0
        val absSeconds = kotlin.math.abs(diffMillis) / 1000L

        val startCal = Calendar.getInstance().apply {
            timeInMillis = if (isFuture) nowEpochMillis else startEpochMillis
        }
        val endCal = Calendar.getInstance().apply {
            timeInMillis = if (isFuture) startEpochMillis else nowEpochMillis
        }

        var years = endCal.get(Calendar.YEAR) - startCal.get(Calendar.YEAR)
        var months = endCal.get(Calendar.MONTH) - startCal.get(Calendar.MONTH)
        var days = endCal.get(Calendar.DAY_OF_MONTH) - startCal.get(Calendar.DAY_OF_MONTH)
        var hours = endCal.get(Calendar.HOUR_OF_DAY) - startCal.get(Calendar.HOUR_OF_DAY)
        var minutes = endCal.get(Calendar.MINUTE) - startCal.get(Calendar.MINUTE)
        var seconds = endCal.get(Calendar.SECOND) - startCal.get(Calendar.SECOND)

        if (seconds < 0) {
            seconds += 60
            minutes -= 1
        }
        if (minutes < 0) {
            minutes += 60
            hours -= 1
        }
        if (hours < 0) {
            hours += 24
            days -= 1
        }
        if (days < 0) {
            val prevMonthCal = Calendar.getInstance().apply {
                timeInMillis = endCal.timeInMillis
                add(Calendar.MONTH, -1)
            }
            days += prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
            months -= 1
        }
        if (months < 0) {
            months += 12
            years -= 1
        }

        val totalDays = absSeconds / SECONDS_PER_DAY
        val totalHours = absSeconds / SECONDS_PER_HOUR
        val totalMinutes = absSeconds / SECONDS_PER_MINUTE
        val totalWeeks = totalDays / 7L
        // Average resting heart rate ~72 bpm (1.2 beats/sec) for a poetic stat
        val estimatedHeartbeats = (totalMinutes * 72L)

        return ElapsedBreakdown(
            years = max(0, years),
            months = max(0, months),
            days = max(0, days),
            hours = max(0, hours),
            minutes = max(0, minutes),
            seconds = max(0, seconds),
            totalDays = totalDays,
            totalHours = totalHours,
            totalMinutes = totalMinutes,
            totalSeconds = absSeconds,
            totalWeeks = totalWeeks,
            estimatedHeartbeats = estimatedHeartbeats,
            isFuture = isFuture,
        )
    }

    fun evaluateLevels(
        levels: List<MilestoneLevel>,
        startEpochMillis: Long,
        nowEpochMillis: Long,
        photoCountByLevel: Map<String, Int>,
    ): List<LevelUiModel> {
        val elapsedSeconds = max(0L, (nowEpochMillis - startEpochMillis) / 1000L)
        val sorted = levels.sortedWith(compareBy<MilestoneLevel> { it.requiredSeconds }.thenBy { it.levelNumber })
        return sorted.mapIndexed { index, level ->
            val unlockEpoch = startEpochMillis + level.requiredSeconds * 1000L
            val reached = elapsedSeconds >= level.requiredSeconds
            val prevThreshold = if (index == 0) 0L else sorted[index - 1].requiredSeconds
            val progress = when {
                reached -> 1f
                level.requiredSeconds <= 0L -> 1f
                else -> {
                    val span = max(1L, level.requiredSeconds - prevThreshold)
                    val done = (elapsedSeconds - prevThreshold).coerceIn(0L, span)
                    (done.toFloat() / span.toFloat()).coerceIn(0f, 1f)
                }
            }
            val status = when {
                reached && level.isClaimed -> LevelStatus.UNLOCKED
                reached && !level.isClaimed -> LevelStatus.READY_TO_CLAIM
                else -> LevelStatus.LOCKED
            }
            LevelUiModel(
                level = level.copy(levelNumber = index + 1),
                status = status,
                progress = progress,
                remainingSeconds = max(0L, level.requiredSeconds - elapsedSeconds),
                unlockEpochMillis = unlockEpoch,
                photoCount = photoCountByLevel[level.id] ?: 0,
            )
        }
    }

    fun formatRemainingTurkish(remainingSeconds: Long): String {
        if (remainingSeconds <= 0L) return "Açılmaya hazır"
        val days = remainingSeconds / SECONDS_PER_DAY
        val hours = (remainingSeconds % SECONDS_PER_DAY) / SECONDS_PER_HOUR
        val minutes = (remainingSeconds % SECONDS_PER_HOUR) / SECONDS_PER_MINUTE
        val seconds = remainingSeconds % SECONDS_PER_MINUTE
        return when {
            days > 0 -> "${days}g ${hours}s ${minutes}d kaldı"
            hours > 0 -> "${hours}s ${minutes}d ${seconds}sn kaldı"
            minutes > 0 -> "${minutes}d ${seconds}sn kaldı"
            else -> "${seconds}sn kaldı"
        }
    }

    fun formatRequiredDurationTurkish(requiredSeconds: Long): String {
        val days = requiredSeconds / SECONDS_PER_DAY
        return when {
            days == 0L -> "Başlangıç"
            days == 1L -> "1. Gün"
            days == 7L -> "1. Hafta"
            days == 30L -> "1. Ay"
            days == 60L -> "2. Ay"
            days == 180L -> "6. Ay"
            days == 365L -> "1. Yıl"
            days == 730L -> "2. Yıl"
            days == 1095L -> "3. Yıl"
            days == 1825L -> "5. Yıl"
            else -> "$days. Gün"
        }
    }

    fun formatDateTurkish(epochMillis: Long): String {
        val formatter = SimpleDateFormat("d MMMM yyyy", turkishLocale)
        return formatter.format(Date(epochMillis))
    }

    fun formatDateShortTurkish(epochMillis: Long): String {
        val formatter = SimpleDateFormat("d MMM yyyy", turkishLocale)
        return formatter.format(Date(epochMillis))
    }

    fun formatTimeTurkish(epochMillis: Long): String {
        val formatter = SimpleDateFormat("HH:mm", turkishLocale)
        return formatter.format(Date(epochMillis))
    }

    fun formatNumberTurkish(value: Long): String {
        return String.format(turkishLocale, "%,d", value)
    }

    fun daysUntilNextAnniversary(startEpochMillis: Long, nowEpochMillis: Long): Pair<Long, Long> {
        val startCal = Calendar.getInstance().apply { timeInMillis = startEpochMillis }
        val nowCal = Calendar.getInstance().apply { timeInMillis = nowEpochMillis }
        val nextAnniv = Calendar.getInstance().apply {
            set(Calendar.YEAR, nowCal.get(Calendar.YEAR))
            set(Calendar.MONTH, startCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, startCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (nextAnniv.timeInMillis <= nowEpochMillis) {
            nextAnniv.add(Calendar.YEAR, 1)
        }
        val daysLeft = max(0L, (nextAnniv.timeInMillis - nowEpochMillis) / (SECONDS_PER_DAY * 1000L))
        return daysLeft to nextAnniv.timeInMillis
    }
}
