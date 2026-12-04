package com.example.update

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppRelease
import com.example.ui.i18n.AppLang
import com.example.ui.i18n.AppStringsTable

object AppUpdateNotifier {
    const val CHANNEL_ID = "babla_app_updates"
    const val NOTIFICATION_ID = 7001
    const val EXTRA_OPEN_UPDATE_DIALOG = "babla_extra_open_update_dialog"

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannel(
        context: Context,
        systemLang: AppLang = AppLang.fromSystemLocale()
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val strings = AppStringsTable.forLang(systemLang)
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            strings.updateChannelName,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = strings.updateChannelDesc
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    fun showUpdateNotification(
        context: Context,
        release: AppRelease,
        systemLang: AppLang = AppLang.fromSystemLocale()
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context, systemLang)

        val strings = AppStringsTable.forLang(systemLang)
        val title = "${strings.brandMain} ${strings.brandSub} v${release.latestVersionName} • ${strings.updateAvailableTitle}"
        val body = release.releaseNotes.ifBlank { strings.updateAvailableBody }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_UPDATE_DIALOG, true)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val downloadIntent = Intent(Intent.ACTION_VIEW, Uri.parse(release.downloadUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val actionPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID + 1,
            downloadIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_update)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .addAction(0, strings.updateNow, actionPendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
