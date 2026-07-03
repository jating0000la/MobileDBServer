package com.muxrotechnologies.muxrodatabase.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.muxrotechnologies.muxrodatabase.domain.model.LogEntry
import com.muxrotechnologies.muxrodatabase.domain.model.LogLevel
import com.muxrotechnologies.muxrodatabase.domain.repository.LogRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.MonitoringRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class MonitoringWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val monitoringRepository: MonitoringRepository,
    private val logRepository: LogRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val cpu = monitoringRepository.getCpuUsage()
            val ram = monitoringRepository.getRamUsage()

            logRepository.addLog(
                LogEntry(
                    timestamp = System.currentTimeMillis(),
                    level = LogLevel.INFO,
                    source = "monitoring",
                    message = "CPU: ${cpu.toInt()}%, RAM: ${ram.toInt()}%"
                )
            )

            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
