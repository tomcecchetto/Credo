package com.tom.romcom.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.tom.romcom.R

const val BREAKS_CHANNEL_ID = "breaks_channel_id"
const val DEADLINES_CHANNEL_ID = "deadlines_channel_id"
const val BIRTHDAY_CHANNEL_ID = "birthday_channel_id"

fun createNotificationChannels(context: Context) {
    val breaksChannel = NotificationChannel(
        BREAKS_CHANNEL_ID,
        context.getString(R.string.breaks),
        NotificationManager.IMPORTANCE_HIGH
    )
    breaksChannel.description = context.getString(R.string.breaks_description)

    val deadlinesChannel = NotificationChannel(
        DEADLINES_CHANNEL_ID,
        context.getString(R.string.deadlines),
        NotificationManager.IMPORTANCE_DEFAULT
    )
    deadlinesChannel.description = context.getString(R.string.deadlines_description)

    val birthdayChannel = NotificationChannel(
        BIRTHDAY_CHANNEL_ID,
        context.getString(R.string.birthday_secret),
        NotificationManager.IMPORTANCE_HIGH
    )
    birthdayChannel.description = context.getString(R.string.birthday_secret_description)

    val manager = context.getSystemService(NotificationManager::class.java)
    manager.createNotificationChannel(breaksChannel)
    manager.createNotificationChannel(deadlinesChannel)
    manager.createNotificationChannel(birthdayChannel)


}
