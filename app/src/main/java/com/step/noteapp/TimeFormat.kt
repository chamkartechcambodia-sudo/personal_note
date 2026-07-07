package com.step.noteapp

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Turns a timestamp into a short relative label, like the prototype ("2h ago", "May 18"). */
object TimeFormat {
    fun relative(ts: Long): String {
        val diff = System.currentTimeMillis() - ts
        val minutes = diff / 60_000
        val hours = diff / 3_600_000
        val days = diff / 86_400_000
        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "$minutes min ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            else -> SimpleDateFormat("MMM d", Locale.ENGLISH).format(Date(ts))
        }
    }
}
