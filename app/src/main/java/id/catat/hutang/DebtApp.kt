package id.catat.hutang

import android.app.Application
import id.catat.hutang.data.DebtRepository
import id.catat.hutang.data.local.DebtDatabase
import id.catat.hutang.data.preferences.UserPreferencesRepository
import id.catat.hutang.reminder.ReminderScheduler

class DebtApp : Application() {

    lateinit var database: DebtDatabase
        private set

    lateinit var debtRepository: DebtRepository
        private set

    lateinit var preferencesRepository: UserPreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = DebtDatabase.getInstance(this)
        debtRepository = DebtRepository(database.debtDao())
        preferencesRepository = UserPreferencesRepository(this)
        ReminderScheduler.ensureChannel(this)
    }
}
