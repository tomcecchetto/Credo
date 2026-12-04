package com.tom.romcom.notifications

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.tom.romcom.R


fun showBirthdayNotification(
    context: Context,
    message: String,
    notificationId: Int
) {
    val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS
    ) == PackageManager.PERMISSION_GRANTED
    if (!granted) return

    val notification = NotificationCompat.Builder(context, BIRTHDAY_CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_heart)
        .setContentTitle("💜 Things I love about you 💜")
        .setContentText(message)
        .setStyle(NotificationCompat.BigTextStyle().bigText(message))
        .build()
    NotificationManagerCompat.from(context).notify(notificationId, notification)
}
