package com.tom.romcom.notifications

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.tom.romcom.R

const val BREAK_NOTIFICATION_ID = 1

fun showBreakNotification(context: Context) {
    val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
    if (!granted) return

    val notification = NotificationCompat.Builder(context, BREAKS_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_timer)
        .setContentTitle(context.getString(R.string.break_title))
        .setContentText(context.getString(R.string.break_text))
        .build()
    NotificationManagerCompat.from(context).notify(BREAK_NOTIFICATION_ID, notification)
}
