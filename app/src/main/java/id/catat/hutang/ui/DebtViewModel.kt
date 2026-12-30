package id.catat.hutang.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.catat.hutang.DebtApp
import id.catat.hutang.data.backup.BackupSerializer
import id.catat.hutang.data.local.DebtEntity
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.local.DebtWithPayments
import id.catat.hutang.data.local.PaymentEntity
import id.catat.hutang.data.preferences.AppLanguage
import id.catat.hutang.data.preferences.ThemeMode
import id.catat.hutang.data.preferences.UserPreferences
import id.catat.hutang.data.preferences.UserPreferencesRepository
import id.catat.hutang.reminder.ReminderScheduler
import id.catat.hutang.ui.components.AppTourState
import id.catat.hutang.ui.i18n.AppStrings
import id.catat.hutang.ui.i18n.resolveAppStrings
import id.catat.hutang.util.FormatUtils
import id.catat.hutang.util.ProofImageStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

enum class DebtStatusFilter(val label: String) {
    ALL("Semua"),
    ACTIVE("Aktif"),
    SETTLED("Lunas"),
    OVERDUE("Terlambat")
}

enum class LedgerTypeFilter(val label: String) {
    ALL("Semua"),
    HUTANG("Hutang"),
    PIUTANG("Piutang")
}

enum class LedgerViewMode(val label: String) {
    TRANSACTIONS("Transaksi"),
    PEOPLE("Per Orang")
}

enum class DebtSortOption(val label: String) {
    NEWEST("Terbaru"),
    HIGHEST_REMAINING("Sisa Terbesar"),
    HIGHEST_AMOUNT("Nominal Terbesar"),
    DUE_SOON("Jatuh Tempo Terdekat"),
    NAME_ASC("Nama A-Z")
}

data class HomeSummary(
    val activeHutangTotal: Long = 0L,
    val activeHutangCount: Int = 0,
    val activePiutangTotal: Long = 0L,
    val activePiutangCount: Int = 0,
    val overdueCount: Int = 0,
    val hasAnyRecords: Boolean = false,
    val todayStartMillis: Long = FormatUtils.startOfDayMillis(),
    val currentHourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
    val upcomingItems: List<DebtWithPayments> = emptyList(),
    val recentItems: List<DebtWithPayments> = emptyList()
) {
    val netPosition: Long
        get() = activePiutangTotal - activeHutangTotal

    val activeTotalCount: Int
        get() = activeHutangCount + activePiutangCount
}

data class ListFilterState(
    val query: String = "",
    val status: DebtStatusFilter = DebtStatusFilter.ALL,
    val sort: DebtSortOption = DebtSortOption.NEWEST,
    val typeFilter: LedgerTypeFilter = LedgerTypeFilter.ALL,
    val viewMode: LedgerViewMode = LedgerViewMode.PEOPLE
)

data class ContactSuggestion(
    val personKey: String,
    val displayName: String,
    val phoneNumber: String,
    val recordCount: Int,
    val lastUpdatedMillis: Long
)

data class PersonSummary(
    val personKey: String,
    val displayName: String,
    val phoneNumber: String,
    val activeHutangTotal: Long,
    val activePiutangTotal: Long,
    val activeHutangCount: Int,
    val activePiutangCount: Int,
    val overdueCount: Int,
    val totalRecords: Int,
    val lastUpdatedMillis: Long,
    val records: List<DebtWithPayments>
) {
    val netPosition: Long
        get() = activePiutangTotal - activeHutangTotal

    val activeCount: Int
        get() = activeHutangCount + activePiutangCount

    val totalActiveExposure: Long
        get() = activeHutangTotal + activePiutangTotal
}

sealed interface DetailUiState<out T> {
    data object Loading : DetailUiState<Nothing>
    data class Ready<T>(val data: T) : DetailUiState<T>
    data object NotFound : DetailUiState<Nothing>
}

data class SnackbarNotice(
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null
)

class DebtViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as DebtApp
    private val repository = app.debtRepository
    private val prefsRepo = app.preferencesRepository

    private val _preferencesLoaded = MutableStateFlow(false)
    val preferencesLoaded: StateFlow<Boolean> = _preferencesLoaded.asStateFlow()

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .onEach { _preferencesLoaded.value = true }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    private fun currentStrings(): AppStrings = resolveAppStrings(preferences.value.language)

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _tourState = MutableStateFlow(AppTourState())
    val tourState: StateFlow<AppTourState> = _tourState.asStateFlow()
    private var hasEvaluatedAutoTour: Boolean = false

    val allDebts: StateFlow<List<DebtWithPayments>> = repository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _ledgerFilter = MutableStateFlow(ListFilterState())
    val ledgerFilter: StateFlow<ListFilterState> = _ledgerFilter.asStateFlow()

    private val _hutangFilter = MutableStateFlow(ListFilterState(typeFilter = LedgerTypeFilter.HUTANG))
    val hutangFilter: StateFlow<ListFilterState> = _hutangFilter.asStateFlow()

    private val _piutangFilter = MutableStateFlow(ListFilterState(typeFilter = LedgerTypeFilter.PIUTANG))
    val piutangFilter: StateFlow<ListFilterState> = _piutangFilter.asStateFlow()

    private val _snackbarNotice = MutableSharedFlow<SnackbarNotice>(extraBufferCapacity = 8)
    val snackbarNotice: SharedFlow<SnackbarNotice> = _snackbarNotice.asSharedFlow()

    private fun emitMessage(
        message: String,
        actionLabel: String? = null,
        onAction: (() -> Unit)? = null
    ) {
        _snackbarNotice.tryEmit(SnackbarNotice(message, actionLabel, onAction))
    }

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _todayStartMillis = MutableStateFlow(FormatUtils.startOfDayMillis())
    private val _currentHourOfDay = MutableStateFlow(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))

    fun refreshTodayAnchor() {
        val current = FormatUtils.startOfDayMillis()
        if (_todayStartMillis.value != current) {
            _todayStartMillis.value = current
        }
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (_currentHourOfDay.value != currentHour) {
            _currentHourOfDay.value = currentHour
        }
    }

    val homeSummary: StateFlow<HomeSummary> = combine(
        repository.observeAll(),
        preferences,
        _todayStartMillis,
        _currentHourOfDay
    ) { list, _, todayStart, hourOfDay ->
        _isLoading.value = false
        buildHomeSummary(
            items = list,
            startOfTodayMillis = todayStart,
            hourOfDay = hourOfDay
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeSummary())

    val filteredLedger: StateFlow<List<DebtWithPayments>> = combine(
        repository.observeAll(),
        _ledgerFilter
    ) { items, filter ->
        applyFilterAndSort(items, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredPeople: StateFlow<List<PersonSummary>> = combine(
        filteredLedger,
        _ledgerFilter
    ) { items, filter ->
        groupByPerson(
            items = items,
            sort = filter.sort,
            startOfTodayMillis = FormatUtils.startOfDayMillis()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val contactSuggestions: StateFlow<List<ContactSuggestion>> = repository.observeAll()
        .map { list -> buildContactSuggestions(list) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredHutang: StateFlow<List<DebtWithPayments>> = combine(
        repository.observeByType(DebtType.HUTANG),
        _hutangFilter
    ) { items, filter ->
        applyFilterAndSort(items, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredPiutang: StateFlow<List<DebtWithPayments>> = combine(
        repository.observeByType(DebtType.PIUTANG),
        _piutangFilter
    ) { items, filter ->
        applyFilterAndSort(items, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun observeDetail(debtId: Long): Flow<DebtWithPayments?> = repository.observeDetail(debtId)

    fun observeDetailState(debtId: Long): Flow<DetailUiState<DebtWithPayments>> =
        repository.observeDetail(debtId).map { detail ->
            if (detail == null) DetailUiState.NotFound else DetailUiState.Ready(detail)
        }

    fun observePersonSummary(personKey: String): Flow<PersonSummary?> =
        repository.observeAll().map { list ->
            val normalized = FormatUtils.personKey(personKey)
            val matching = list.filter { FormatUtils.personKey(it.debt.personName) == normalized }
            if (matching.isEmpty()) {
                null
            } else {
                groupByPerson(
                    items = matching,
                    sort = DebtSortOption.NEWEST,
                    startOfTodayMillis = FormatUtils.startOfDayMillis()
                ).firstOrNull()
            }
        }

    fun observePersonState(personKey: String): Flow<DetailUiState<PersonSummary>> =
        observePersonSummary(personKey).map { summary ->
            if (summary == null) DetailUiState.NotFound else DetailUiState.Ready(summary)
        }

    suspend fun getDetailOnce(debtId: Long): DebtWithPayments? = repository.getDetail(debtId)

    fun updateLedgerFilter(transform: (ListFilterState) -> ListFilterState) {
        _ledgerFilter.value = transform(_ledgerFilter.value)
    }

    fun openLedgerForType(typeFilter: LedgerTypeFilter) {
        _ledgerFilter.value = _ledgerFilter.value.copy(
            typeFilter = typeFilter
        )
    }

    fun openLedgerUpcoming() {
        _ledgerFilter.value = _ledgerFilter.value.copy(
            typeFilter = LedgerTypeFilter.ALL,
            status = DebtStatusFilter.ACTIVE,
            sort = DebtSortOption.DUE_SOON,
            viewMode = LedgerViewMode.TRANSACTIONS
        )
    }

    fun updateFilter(type: DebtType, transform: (ListFilterState) -> ListFilterState) {
        if (type == DebtType.HUTANG) {
            _hutangFilter.value = transform(_hutangFilter.value)
        } else {
            _piutangFilter.value = transform(_piutangFilter.value)
        }
    }

    fun saveDebt(
        editingDebtId: Long?,
        type: DebtType,
        personName: String,
        phoneNumber: String,
        amount: Long,
        description: String,
        createdAtMillis: Long,
        dueDateMillis: Long?,
        reminderEnabled: Boolean,
        proofImagePath: String?,
        onSaved: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val prefs = preferences.value
            val saved: DebtEntity = if (editingDebtId == null) {
                repository.createDebt(
                    type = type,
                    personName = personName,
                    phoneNumber = phoneNumber,
                    amount = amount,
                    description = description,
                    createdAtMillis = createdAtMillis,
                    dueDateMillis = dueDateMillis,
                    reminderEnabled = reminderEnabled,
                    proofImagePath = proofImagePath
                )
            } else {
                val existing = repository.getDetail(editingDebtId)?.debt ?: return@launch
                if (existing.proofImagePath != proofImagePath) {
                    ProofImageStorage.deleteIfOwned(app, existing.proofImagePath)
                }
                repository.updateDebt(
                    existing = existing,
                    type = type,
                    personName = personName,
                    phoneNumber = phoneNumber,
                    amount = amount,
                    description = description,
                    createdAtMillis = createdAtMillis,
                    dueDateMillis = dueDateMillis,
                    reminderEnabled = reminderEnabled,
                    proofImagePath = proofImagePath,
                    autoCompleteOnFullPayment = prefs.autoCompleteOnFullPayment
                )
            }
            ReminderScheduler.scheduleForDebt(
                context = app,
                debt = saved,
                reminderHour = prefs.reminderHour,
                reminderMinute = prefs.reminderMinute
            )
            val strings = currentStrings()
            emitMessage(
                if (editingDebtId == null) strings.snackAdded else strings.snackUpdated
            )
            onSaved(saved.id)
        }
    }

    fun deleteDebt(debtId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            val detail = repository.getDetail(debtId)
            detail?.let { item ->
                ProofImageStorage.deleteIfOwned(app, item.debt.proofImagePath)
                item.payments.forEach { ProofImageStorage.deleteIfOwned(app, it.proofImagePath) }
            }
            ReminderScheduler.cancelForDebt(app, debtId)
            repository.deleteDebt(debtId)
            emitMessage(currentStrings().snackDeleted)
            onDeleted()
        }
    }

    fun toggleSettled(debtId: Long, settled: Boolean, allowUndo: Boolean = true) {
        viewModelScope.launch {
            val updated = repository.setSettled(debtId, settled) ?: return@launch
            val prefs = preferences.value
            ReminderScheduler.scheduleForDebt(app, updated, prefs.reminderHour, prefs.reminderMinute)
            val strings = currentStrings()
            val message = if (settled) strings.snackMarkedSettled else strings.snackMarkedUnsettled
            if (allowUndo) {
                emitMessage(
                    message = message,
                    actionLabel = strings.undo,
                    onAction = { toggleSettled(debtId, !settled, allowUndo = false) }
                )
            } else {
                emitMessage(message)
            }
        }
    }

    fun addOrUpdatePayment(
        editingPayment: PaymentEntity?,
        debtId: Long,
        amount: Long,
        paidAtMillis: Long,
        paymentMethod: String,
        note: String,
        proofImagePath: String?,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val prefs = preferences.value
            val updatedDebt = if (editingPayment == null) {
                repository.addPayment(
                    debtId = debtId,
                    amount = amount,
                    paidAtMillis = paidAtMillis,
                    paymentMethod = paymentMethod,
                    note = note,
                    proofImagePath = proofImagePath,
                    autoCompleteOnFullPayment = prefs.autoCompleteOnFullPayment
                )
            } else {
                if (editingPayment.proofImagePath != proofImagePath) {
                    ProofImageStorage.deleteIfOwned(app, editingPayment.proofImagePath)
                }
                repository.updatePayment(
                    payment = editingPayment,
                    amount = amount,
                    paidAtMillis = paidAtMillis,
                    paymentMethod = paymentMethod,
                    note = note,
                    proofImagePath = proofImagePath,
                    autoCompleteOnFullPayment = prefs.autoCompleteOnFullPayment
                )
            }
            updatedDebt?.let {
                ReminderScheduler.scheduleForDebt(app, it, prefs.reminderHour, prefs.reminderMinute)
                val strings = currentStrings()
                val msg = if (it.isSettled) strings.snackPaymentSettled
                else if (editingPayment == null) strings.snackPaymentAdded
                else strings.snackPaymentUpdated
                emitMessage(msg)
            }
            onDone()
        }
    }

    fun deletePayment(payment: PaymentEntity) {
        viewModelScope.launch {
            ProofImageStorage.deleteIfOwned(app, payment.proofImagePath)
            val prefs = preferences.value
            val updatedDebt = repository.deletePayment(payment, prefs.autoCompleteOnFullPayment)
            updatedDebt?.let {
                ReminderScheduler.scheduleForDebt(app, it, prefs.reminderHour, prefs.reminderMinute)
            }
            emitMessage(currentStrings().snackPaymentDeleted)
        }
    }

    suspend fun importProofImage(uri: Uri): String? = ProofImageStorage.copyFromUri(app, uri)

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(language)
            val targetStrings = resolveAppStrings(language)
            emitMessage(targetStrings.snackLanguageChanged)
        }
    }

    fun evaluateAutoTour(hasInitialDeepLink: Boolean) {
        if (hasEvaluatedAutoTour) return
        hasEvaluatedAutoTour = true
        if (!preferences.value.hasCompletedTour && !hasInitialDeepLink) {
            _tourState.value = AppTourState(active = true, stepIndex = 0, fromSettingsReplay = false)
        }
    }

    fun startTourReplay() {
        _tourState.value = AppTourState(active = true, stepIndex = 0, fromSettingsReplay = true)
    }

    fun previousTourStep() {
        _tourState.value = _tourState.value.previous()
    }

    fun advanceOrFinishTour(onFinished: (wasReplay: Boolean) -> Unit) {
        val current = _tourState.value
        if (current.isLastStep) {
            finishOrSkipTour(onFinished)
        } else {
            _tourState.value = current.next()
        }
    }

    fun finishOrSkipTour(onFinished: (wasReplay: Boolean) -> Unit) {
        val wasReplay = _tourState.value.fromSettingsReplay
        _tourState.value = AppTourState(active = false, stepIndex = 0, fromSettingsReplay = false)
        markTourCompleted()
        onFinished(wasReplay)
    }

    fun markTourCompleted() {
        viewModelScope.launch { prefsRepo.setTourCompleted(true) }
    }

    fun setCurrencyCode(code: String) {
        viewModelScope.launch {
            prefsRepo.setCurrencyCode(code)
            emitMessage(currentStrings().snackCurrencyChanged(code))
        }
    }

    fun setAutoComplete(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoComplete(enabled) }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            prefsRepo.setReminderTime(hour, minute)
            val active = repository.getActiveReminders()
            active.forEach { ReminderScheduler.scheduleForDebt(app, it, hour, minute) }
            emitMessage(
                currentStrings().snackReminderTimeSet(FormatUtils.formatTime(hour, minute))
            )
        }
    }

    fun setPin(rawPin: String) {
        viewModelScope.launch {
            prefsRepo.setPin(rawPin)
            _isUnlocked.value = true
            emitMessage(currentStrings().snackPinEnabled)
        }
    }

    fun clearPin() {
        viewModelScope.launch {
            prefsRepo.clearPin()
            _isUnlocked.value = true
            emitMessage(currentStrings().snackPinDisabled)
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setBiometricEnabled(enabled)
            val strings = currentStrings()
            emitMessage(
                if (enabled) strings.snackBioEnabled else strings.snackBioDisabled
            )
        }
    }

    fun showMessage(message: String) {
        emitMessage(message)
    }

    fun unlockWithBiometric() {
        _isUnlocked.value = true
    }

    fun verifyPin(rawPin: String): Boolean {
        val ok = UserPreferencesRepository.verifyPin(rawPin, preferences.value.pinHash)
        if (ok) _isUnlocked.value = true
        return ok
    }

    fun exportBackupJson(uri: Uri) {
        viewModelScope.launch {
            val strings = currentStrings()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val items = repository.getAllOnce()
                    val jsonText = BackupSerializer.toJson(items)
                    app.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(jsonText.toByteArray(Charsets.UTF_8))
                    } ?: error("I/O")
                    items.size
                }
            }
            result.onSuccess { count ->
                emitMessage(strings.snackBackupExported(count))
            }.onFailure { err ->
                emitMessage(strings.snackBackupExportFailed(err.message))
            }
        }
    }

    fun importBackupJson(uri: Uri) {
        viewModelScope.launch {
            val strings = currentStrings()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val raw = app.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)
                        ?.use { it.readText() }
                        ?: error("I/O")
                    val (debts, payments) = BackupSerializer.fromJson(raw)
                    repository.replaceAllData(debts, payments)
                    val prefs = prefsRepo.preferencesFlow.first()
                    debts.forEach { debt ->
                        ReminderScheduler.scheduleForDebt(app, debt, prefs.reminderHour, prefs.reminderMinute)
                    }
                    debts.size
                }
            }
            result.onSuccess { count ->
                emitMessage(strings.snackBackupRestored(count))
            }.onFailure { err ->
                emitMessage(strings.snackBackupInvalid(err.message))
            }
        }
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            val strings = currentStrings()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val items = repository.getAllOnce()
                    val csvText = BackupSerializer.toCsv(items, preferences.value.currency)
                    app.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csvText.toByteArray(Charsets.UTF_8))
                    } ?: error("I/O")
                    items.size
                }
            }
            result.onSuccess { count ->
                emitMessage(strings.snackCsvExported(count))
            }.onFailure { err ->
                emitMessage(strings.snackCsvExportFailed(err.message))
            }
        }
    }

    companion object {
        fun buildHomeSummary(
            items: List<DebtWithPayments>,
            startOfTodayMillis: Long = FormatUtils.startOfDayMillis(),
            hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        ): HomeSummary {
            val hutangActive = items.filter { it.debt.type == DebtType.HUTANG && !it.effectiveSettled }
            val piutangActive = items.filter { it.debt.type == DebtType.PIUTANG && !it.effectiveSettled }
            val overdue = items.filter { it.isOverdue(startOfTodayMillis) }
            val dueSoon = items
                .filter { it.isOverdue(startOfTodayMillis) || it.isDueSoon(startOfTodayMillis, withinDays = 7) }
                .sortedBy { it.debt.dueDateMillis ?: Long.MAX_VALUE }
                .take(4)
            val upcomingIds = dueSoon.map { it.debt.id }.toSet()
            val recent = items
                .filterNot { it.debt.id in upcomingIds }
                .sortedByDescending { it.debt.updatedAtMillis }
                .take(4)
            return HomeSummary(
                activeHutangTotal = hutangActive.sumOf { it.remaining },
                activeHutangCount = hutangActive.size,
                activePiutangTotal = piutangActive.sumOf { it.remaining },
                activePiutangCount = piutangActive.size,
                overdueCount = overdue.size,
                hasAnyRecords = items.isNotEmpty(),
                todayStartMillis = startOfTodayMillis,
                currentHourOfDay = hourOfDay,
                upcomingItems = dueSoon,
                recentItems = recent
            )
        }

        fun applyFilterAndSort(
            items: List<DebtWithPayments>,
            filter: ListFilterState,
            startOfTodayMillis: Long = FormatUtils.startOfDayMillis()
        ): List<DebtWithPayments> {
            val q = filter.query.trim().lowercase()
            val filtered = items.filter { item ->
                val matchesType = when (filter.typeFilter) {
                    LedgerTypeFilter.ALL -> true
                    LedgerTypeFilter.HUTANG -> item.debt.type == DebtType.HUTANG
                    LedgerTypeFilter.PIUTANG -> item.debt.type == DebtType.PIUTANG
                }
                val matchesQuery = q.isEmpty() ||
                    item.debt.personName.lowercase().contains(q) ||
                    item.debt.description.lowercase().contains(q) ||
                    item.debt.code.lowercase().contains(q)
                val matchesStatus = when (filter.status) {
                    DebtStatusFilter.ALL -> true
                    DebtStatusFilter.ACTIVE -> !item.effectiveSettled
                    DebtStatusFilter.SETTLED -> item.effectiveSettled
                    DebtStatusFilter.OVERDUE -> item.isOverdue(startOfTodayMillis)
                }
                matchesType && matchesQuery && matchesStatus
            }
            return when (filter.sort) {
                DebtSortOption.NEWEST -> filtered.sortedWith(
                    compareBy<DebtWithPayments> { it.effectiveSettled }
                        .thenByDescending { it.debt.createdAtMillis }
                        .thenByDescending { it.debt.id }
                )
                DebtSortOption.HIGHEST_REMAINING -> filtered.sortedWith(
                    compareBy<DebtWithPayments> { it.effectiveSettled }
                        .thenByDescending { it.remaining }
                )
                DebtSortOption.HIGHEST_AMOUNT -> filtered.sortedByDescending { it.debt.amount }
                DebtSortOption.DUE_SOON -> filtered.sortedWith(
                    compareBy<DebtWithPayments> { it.effectiveSettled }
                        .thenBy { it.debt.dueDateMillis ?: Long.MAX_VALUE }
                )
                DebtSortOption.NAME_ASC -> filtered.sortedBy { it.debt.personName.lowercase() }
            }
        }

        fun groupByPerson(
            items: List<DebtWithPayments>,
            sort: DebtSortOption = DebtSortOption.NEWEST,
            startOfTodayMillis: Long = FormatUtils.startOfDayMillis()
        ): List<PersonSummary> {
            if (items.isEmpty()) return emptyList()
            val grouped = items.groupBy { FormatUtils.personKey(it.debt.personName) }
            val summaries = grouped.map { (key, records) ->
                val sortedRecords = records.sortedWith(
                    compareBy<DebtWithPayments> { it.effectiveSettled }
                        .thenByDescending { it.debt.updatedAtMillis }
                        .thenByDescending { it.debt.id }
                )
                val latestRecord = records.maxWith(
                    compareBy<DebtWithPayments> { it.debt.updatedAtMillis }.thenBy { it.debt.id }
                )
                val phone = records
                    .sortedByDescending { it.debt.updatedAtMillis }
                    .firstOrNull { it.debt.phoneNumber.isNotBlank() }
                    ?.debt?.phoneNumber.orEmpty()
                val activeHutang = records.filter { it.debt.type == DebtType.HUTANG && !it.effectiveSettled }
                val activePiutang = records.filter { it.debt.type == DebtType.PIUTANG && !it.effectiveSettled }
                val overdue = records.count { it.isOverdue(startOfTodayMillis) }

                PersonSummary(
                    personKey = key,
                    displayName = latestRecord.debt.personName.trim(),
                    phoneNumber = phone,
                    activeHutangTotal = activeHutang.sumOf { it.remaining },
                    activePiutangTotal = activePiutang.sumOf { it.remaining },
                    activeHutangCount = activeHutang.size,
                    activePiutangCount = activePiutang.size,
                    overdueCount = overdue,
                    totalRecords = records.size,
                    lastUpdatedMillis = latestRecord.debt.updatedAtMillis,
                    records = sortedRecords
                )
            }

            return when (sort) {
                DebtSortOption.NEWEST -> summaries.sortedWith(
                    compareBy<PersonSummary> { it.activeCount == 0 }
                        .thenByDescending { it.lastUpdatedMillis }
                )
                DebtSortOption.HIGHEST_REMAINING -> summaries.sortedWith(
                    compareBy<PersonSummary> { it.activeCount == 0 }
                        .thenByDescending { it.totalActiveExposure }
                )
                DebtSortOption.HIGHEST_AMOUNT -> summaries.sortedByDescending { p ->
                    p.records.sumOf { it.debt.amount }
                }
                DebtSortOption.DUE_SOON -> summaries.sortedWith(
                    compareBy<PersonSummary> { it.activeCount == 0 }
                        .thenBy { p ->
                            p.records.filter { !it.effectiveSettled }
                                .mapNotNull { it.debt.dueDateMillis }
                                .minOrNull() ?: Long.MAX_VALUE
                        }
                )
                DebtSortOption.NAME_ASC -> summaries.sortedBy { it.displayName.lowercase() }
            }
        }

        fun buildContactSuggestions(items: List<DebtWithPayments>): List<ContactSuggestion> {
            if (items.isEmpty()) return emptyList()
            return items
                .groupBy { FormatUtils.personKey(it.debt.personName) }
                .filterKeys { it.isNotBlank() }
                .map { (key, records) ->
                    val latest = records.maxWith(
                        compareBy<DebtWithPayments> { it.debt.updatedAtMillis }.thenBy { it.debt.id }
                    )
                    val phone = records
                        .sortedByDescending { it.debt.updatedAtMillis }
                        .firstOrNull { it.debt.phoneNumber.isNotBlank() }
                        ?.debt?.phoneNumber.orEmpty()
                    ContactSuggestion(
                        personKey = key,
                        displayName = latest.debt.personName.trim(),
                        phoneNumber = phone,
                        recordCount = records.size,
                        lastUpdatedMillis = latest.debt.updatedAtMillis
                    )
                }
                .sortedByDescending { it.lastUpdatedMillis }
        }
    }
}
