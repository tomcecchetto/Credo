package com.tom.romcom.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

fun scheduleBirthdayNotifications(context: Context) {
    val messages = listOf(
        "Din unbeschriebliche Wille, dich z verbessere und vorwärts zmache. Da chönnd viel Lüüt viel lerne 💜",
        "Dini Liebi zu dine Mitmensche und Tier. Dich als Kollegin (oder Fründin) zha isch es absoluts Privileg 💜",
        "De Weg wo du hinder dir hesch und wie du hüt im Lebe stahsch. Die Person wo du trotz dinere Gschicht worde bisch isch ned selbstverständlich, und wehe du vergissisch das je 💜",
        "Wie du mich i minere schwierigste Ziit behandlet hesch. Kei Ahnig wie ich das verdient han, aber ich bin dir so unendlich dankbar, dass ich das han derfe erlebe. Danke tusig 💜",
        "Dis Umfeld und die tolle Lüüt wo du um dich hesch. En chline Chreis voller Lüüt wo dich sehr gern hend. Das passiert nur Lüüt wos au verdient hend 💜",
        "Dich. Ich han mini Traumfrau a minere Siite und ich will niemer andersch a minere Siite wie dich bis zu mim letzte Atemzug. I love you 💜",
        "Dass du genau weisch, was du willsch und trotz ned immer guete Erfahrige no immer dra glaubsch, dass es das au git. Ich hoffe, ich han dir chli chönne zeige, dass dini Wünsch und Erwartige ned z höch sind. Im Gegeteil 💜",
        "Last but not least i eim Wort: Bildhübsch. Supermodel. Engel. Du bisch perfekt so wie du bisch für mich. I love you vo ganzem Herze und freue mich, was alles no uf eus zuechunnt. Eis weissi: mit dir gits keis unmöglich. Usser dass ich unlustig bin. De Zug isch abgfahre hehe. I LOVE YOU 💜",
        "Was, doch no eppis? Sorry hehe han eppis vergesse. I LOVE YOUUUUUUUUUUUUUUUUUU 💜")
    val alarmManager = context.getSystemService(AlarmManager::class.java)
    val today = LocalDate.now()
    val firstTime = LocalDateTime.now()
        .truncatedTo(ChronoUnit.HOURS)
        .plusHours(1)

    messages.forEachIndexed { index, message ->
        val triggerTime = if (index == messages.lastIndex) {
            firstTime.plusMinutes(45L * (index - 1) + 4)
        } else {
            firstTime.plusMinutes(45L * index)
        }
        if (triggerTime.toLocalDate() != today) return@forEachIndexed

        val triggerAtMillis = triggerTime
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            birthdayPendingIntent(context, message, index))
    }
}

fun birthdayPendingIntent(
    context: Context,
    message: String,
    index: Int
): PendingIntent {
    val intent = Intent(context, BirthdayReceiver::class.java)
    intent.putExtra(BIRTHDAY_MESSAGE_EXTRA, message)
    intent.putExtra(BIRTHDAY_ID_EXTRA, 100 + index)
    return PendingIntent.getBroadcast(
        context,
        100 + index,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}
