package com.hermes.android.app.ui.components

import com.hermes.android.core.model.SessionRecord
import java.util.Calendar

/** One titled block of the drawer history list ("Today", "Last 7 Days", ...). */
data class SessionGroup(val label: String, val sessions: List<SessionRecord>)

private fun startOfToday(now: Long): Long {
    val cal = Calendar.getInstance().apply {
        timeInMillis = now
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}

private const val DAY_MS = 24L * 60L * 60L * 1000L

/**
 * Buckets sessions the way the reference drawer does: Today, Last 7 Days, Last 30 Days, Older.
 * Chats and scheduled runs are grouped together but runs keep their [sourceTag] prefix on the row,
 * so the list stays one flat "history" surface instead of two competing ones.
 */
fun groupSessionsByRecency(
    sessions: List<SessionRecord>,
    now: Long = System.currentTimeMillis(),
): List<SessionGroup> {
    val todayStart = startOfToday(now)
    val today = mutableListOf<SessionRecord>()
    val week = mutableListOf<SessionRecord>()
    val month = mutableListOf<SessionRecord>()
    val older = mutableListOf<SessionRecord>()

    for (s in sessions) {
        when {
            s.updatedAt >= todayStart -> today += s
            s.updatedAt >= todayStart - 6 * DAY_MS -> week += s
            s.updatedAt >= todayStart - 29 * DAY_MS -> month += s
            else -> older += s
        }
    }

    return buildList {
        if (today.isNotEmpty()) add(SessionGroup("Today", today))
        if (week.isNotEmpty()) add(SessionGroup("Last 7 Days", week))
        if (month.isNotEmpty()) add(SessionGroup("Last 30 Days", month))
        if (older.isNotEmpty()) add(SessionGroup("Older", older))
    }
}
