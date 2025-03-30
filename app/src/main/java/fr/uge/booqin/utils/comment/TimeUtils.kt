package fr.uge.booqin.utils.comment

import android.annotation.SuppressLint
import android.content.Context
import fr.uge.booqin.R
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object TimeUtils {
    @SuppressLint("NewApi")
    fun formatTimeAgo(isoDate: String, context: Context): String {
        return try {
            val formatter = DateTimeFormatter.ISO_DATE_TIME
            val dateTime = LocalDateTime.parse(isoDate, formatter)
            val instant = dateTime.atZone(ZoneId.systemDefault()).toInstant()
            val now = Instant.now()
            val duration = Duration.between(instant, now)
            
            when {
                duration.toMinutes() < 1 -> context.getString(R.string.just_now)
                duration.toHours() < 1 -> context.resources.getQuantityString(
                    R.plurals.minutes_ago,
                    duration.toMinutes().toInt(),
                    duration.toMinutes().toInt()
                )
                duration.toDays() < 1 -> context.resources.getQuantityString(
                    R.plurals.hours_ago,
                    duration.toHours().toInt(),
                    duration.toHours().toInt()
                )
                duration.toDays() < 30 -> context.resources.getQuantityString(
                    R.plurals.days_ago,
                    duration.toDays().toInt(),
                    duration.toDays().toInt()
                )
                duration.toDays() < 365 -> context.resources.getQuantityString(
                    R.plurals.months_ago,
                    (duration.toDays() / 30).toInt(),
                    (duration.toDays() / 30).toInt()
                )
                else -> context.resources.getQuantityString(
                    R.plurals.years_ago,
                    (duration.toDays() / 365).toInt(),
                    (duration.toDays() / 365).toInt()
                )
            }
        } catch (e: Exception) {
            context.getString(R.string.unknown_time)
        }
    }
}