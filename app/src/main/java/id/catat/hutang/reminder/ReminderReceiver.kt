package id.catat.hutang.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import id.catat.hutang.DebtApp
import id.catat.hutang.MainActivity
import id.catat.hutang.R
import id.catat.hutang.data.preferences.AppLanguage
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.ui.i18n.resolveAppStrings
import id.catat.hutang.util.FormatUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.ensureChannel(context)
        val debtId = intent.getLongExtra(ReminderScheduler.EXTRA_DEBT_ID, -1L)
        val rawName = intent.getStringExtra(ReminderScheduler.EXTRA_DEBT_NAME).orEmpty()
        val rawType = intent.getStringExtra(ReminderScheduler.EXTRA_DEBT_TYPE).orEmpty()
        val amount = intent.getLongExtra(ReminderScheduler.EXTRA_DEBT_AMOUNT, 0L)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val pendingResult = goAsync()
        val app = context.applicationContext as? DebtApp
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = app?.preferencesRepository?.preferencesFlow?.first()
                val strings = resolveAppStrings(prefs?.language ?: AppLanguage.SYSTEM)
                val currency = prefs?.currency ?: CurrencyOption.IDR
                val isHutang = rawType.equals("Hutang", ignoreCase = true) || rawType.equals("HUTANG", ignoreCase = true)
                val typeLabel = if (isHutang) strings.debtWord else strings.receivableWord
                val name = rawName.ifBlank { strings.ledgerTitle }
                val formattedAmount = FormatUtils.formatMoney(amount, currency)

                val title = strings.reminderNotificationTitle(typeLabel, name)
                val body = strings.reminderNotificationBody(
                    isHutang = isHutang,
                    typeLabel = typeLabel,
                    name = name,
                    formattedAmount = formattedAmount
                )

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    if (debtId > 0L) putExtra(ReminderScheduler.EXTRA_DEBT_ID, debtId)
                }
                val contentIntent = PendingIntent.getActivity(
                    context,
                    debtId.toInt(),
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(contentIntent)
                    .build()

                NotificationManagerCompat.from(context).notify(
                    if (debtId > 0L) debtId.toInt() else 1001,
                    notification
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        val app = context.applicationContext as? DebtApp ?: run {
            pendingResult.finish()
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = app.preferencesRepository.preferencesFlow.first()
                val active = app.debtRepository.getActiveReminders()
                active.forEach { debt ->
                    ReminderScheduler.scheduleForDebt(
                        context = context,
                        debt = debt,
                        reminderHour = prefs.reminderHour,
                        reminderMinute = prefs.reminderMinute
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
