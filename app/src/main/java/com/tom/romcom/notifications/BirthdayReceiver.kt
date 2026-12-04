package com.tom.romcom.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

const val BIRTHDAY_MESSAGE_EXTRA = "birthday_message"
const val BIRTHDAY_ID_EXTRA = "birthday_id"

class BirthdayReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val message = intent.getStringExtra(BIRTHDAY_MESSAGE_EXTRA) ?: return
        val notificationId = intent.getIntExtra(BIRTHDAY_ID_EXTRA, 100)
        showBirthdayNotification(
            context = context,
            message = message,
            notificationId = notificationId

        )
    }
}
