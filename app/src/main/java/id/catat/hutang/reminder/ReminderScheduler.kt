package id.catat.hutang.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import id.catat.hutang.data.local.DebtEntity
import id.catat.hutang.data.local.DebtType
import java.util.Calendar

object ReminderScheduler {

    const val CHANNEL_ID = "debt_due_reminders"
    const val EXTRA_DEBT_ID = "extra_debt_id"
    const val EXTRA_DEBT_NAME = "extra_debt_name"
    const val EXTRA_DEBT_TYPE = "extra_debt_type"
    const val EXTRA_DEBT_AMOUNT = "extra_debt_amount"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Pengingat Jatuh Tempo",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi pengingat jadwal bayar atau tagih hutang piutang"
            }
            val nm = context.getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }

    fun scheduleForDebt(
        context: Context,
        debt: DebtEntity,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        val dueMillis = debt.dueDateMillis
        if (!debt.reminderEnabled || debt.isSettled || dueMillis == null) {
            cancelForDebt(context, debt.id)
            return
        }
        ensureChannel(context)
        val triggerAt = computeTriggerTimeMillis(dueMillis, reminderHour, reminderMinute)
        if (triggerAt <= System.currentTimeMillis()) {
            return
        }
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = buildPendingIntent(context, debt)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    fun cancelForDebt(context: Context, debtId: Long) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            debtId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun computeTriggerTimeMillis(dueDateMillis: Long, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = dueDateMillis
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    private fun buildPendingIntent(context: Context, debt: DebtEntity): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_DEBT_ID, debt.id)
            putExtra(EXTRA_DEBT_NAME, debt.personName)
            putExtra(EXTRA_DEBT_TYPE, if (debt.type == DebtType.HUTANG) "Hutang" else "Piutang")
            putExtra(EXTRA_DEBT_AMOUNT, debt.amount)
        }
        return PendingIntent.getBroadcast(
            context,
            debt.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
