package com.example.update

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.BuildConfig
import com.example.R
import com.example.data.AppReleaseRepository
import com.example.data.LocalPreferencesStore
import com.example.ui.i18n.AppLang
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit

class UpdateCheckWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = runCatching {
            FirebaseFirestore.getInstance(
                applicationContext.getString(R.string.firestore_database_id)
            )
        }.getOrNull() ?: return Result.retry()

        val releaseRepo = AppReleaseRepository(db)
        val latest = releaseRepo.fetchLatestRelease() ?: return Result.success()
        if (!latest.isNewerThan(BuildConfig.VERSION_CODE)) {
            return Result.success()
        }

        val localStore = LocalPreferencesStore(applicationContext)
        val lastNotified = localStore.getLastNotifiedVersion()
        if (latest.latestVersionCode > lastNotified) {
            val posted = AppUpdateNotifier.showUpdateNotification(
                context = applicationContext,
                release = latest,
                systemLang = AppLang.fromSystemLocale()
            )
            if (posted) {
                localStore.setLastNotifiedVersion(latest.latestVersionCode)
            }
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "babla_periodic_update_check"
        private const val IMMEDIATE_WORK_NAME = "babla_immediate_update_check"

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()

            runCatching {
                WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                    UNIQUE_WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
            }
        }

        fun checkNow(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<UpdateCheckWorker>()
                .setConstraints(constraints)
                .build()

            runCatching {
                WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                    IMMEDIATE_WORK_NAME,
                    ExistingWorkPolicy.REPLACE,
                    request
                )
            }
        }
    }
}
