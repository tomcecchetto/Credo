package com.tom.romcom.notifications

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.tom.romcom.R

const val BREAK_NOTIFICATION_ID = 1

fun showBreakNotification(context: Context, minutes: Int) {
    val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
    if (!granted) return

    val title = when {
        minutes < 120 -> context.getString(R.string.break_title)
        minutes < 180 -> context.getString(R.string.break_title_2)
        else -> context.getString(R.string.break_title_3)
    }

    val text = when {
        minutes < 120 -> context.getString(R.string.break_text, minutes)
        minutes < 180 -> context.getString(R.string.break_text_2, minutes / 60)
        else -> context.getString(R.string.break_text_3, minutes / 60)
    }

    val notification = NotificationCompat.Builder(context, BREAKS_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_timer)
        .setContentTitle(title)
        .setContentText(text)
        .build()
    NotificationManagerCompat.from(context).notify(BREAK_NOTIFICATION_ID, notification)
}
