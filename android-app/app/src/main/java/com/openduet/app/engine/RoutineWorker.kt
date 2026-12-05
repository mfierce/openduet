package com.openduet.app.engine

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.openduet.app.OpenDuetApp
import java.time.Instant

/**
 * Periodic Android WorkManager worker that evaluates enabled on-device routines whose `nextRunAt`
 * has fallen due and runs them directly via `AgentEngine` even when chat is idle.
 */
class RoutineWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? OpenDuetApp ?: return Result.success()
        val now = Instant.now()
        val routines = app.db.listRoutines()
        for (i in 0 until routines.length()) {
            val r = routines.optJSONObject(i) ?: continue
            if (!r.optBoolean("enabled", false)) continue
            val nextAtStr = r.optString("nextRunAt")
            val nextAt = try { Instant.parse(nextAtStr) } catch (_: Throwable) { null }
            if (nextAt == null || !nextAt.isAfter(now)) {
                app.agentEngine.runRoutineAsync(r)
            }
        }
        return Result.success()
    }
}
