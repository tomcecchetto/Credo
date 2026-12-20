package com.tom.romcom.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

private const val BREAK_MINUTES_EXTRA = "break_minutes"
const val BREAK_FIRST_MINUTES = 90
private const val BREAK_STEP_MINUTES = 45

class BreakReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val minutes = intent.getIntExtra(BREAK_MINUTES_EXTRA, BREAK_FIRST_MINUTES)
        showBreakNotification(context, minutes)
        scheduleBreakReminder(
            context,
            System.currentTimeMillis() + BREAK_STEP_MINUTES * 60 * 1000,
            minutes + BREAK_STEP_MINUTES)
    }
}

private fun breakReminderPendingIntent(
    context: Context,
    minutes: Int? = null
): PendingIntent {
    val intent = Intent(context, BreakReminderReceiver::class.java)
    if (minutes != null) intent.putExtra(BREAK_MINUTES_EXTRA, minutes)
    return PendingIntent.getBroadcast(
        context,
        0,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

fun scheduleBreakReminder(
    context: Context,
    triggerAtMillis: Long,
    minutes: Int
) {
    val pendingIntent = breakReminderPendingIntent(context, minutes)
    val alarmManager = context.getSystemService(AlarmManager::class.java)
    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
}

fun cancelBreakReminder(context: Context) {
    val pendingIntent = breakReminderPendingIntent(context)
    val alarmManager = context.getSystemService(AlarmManager::class.java)
    alarmManager.cancel(pendingIntent)
}

