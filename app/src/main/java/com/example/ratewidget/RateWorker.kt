package com.example.ratewidget

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

/**
 * 后台任务：在联网状态下抓取最新汇率并保存到本地，然后通知桌面小组件刷新。
 * 失败时保留上一次的缓存数据，并让系统稍后重试。
 */
class RateWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val prefs = RatePrefs(applicationContext)
            val base = prefs.baseCurrency
            val watched = prefs.watchedCurrencies.toList()
            if (watched.isEmpty()) return@withContext Result.success()

            val result = RateRepository.fetchRates(base, watched)
            prefs.rates = result.rates
            prefs.updateDate = result.date

            RateWidgetProvider.refreshWidgets(applicationContext)
            Result.success()
        } catch (e: Exception) {
            // 抓不到就先保留旧数据，系统会自动重试
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "daily_rate_update"

        /** 安排一个「每天一次、仅在联网时执行」的周期性任务 */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = PeriodicWorkRequestBuilder<RateWorker>(1, TimeUnit.DAYS)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext)
                .enqueueUniquePeriodicWork(
                    WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
        }

        /** 立即更新一次（用户点按钮、或首次安装时用） */
        fun runOnce(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = OneTimeWorkRequestBuilder<RateWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueue(request)
        }
    }
}
