package id.catat.hutang.ui.i18n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.preferences.AppLanguage
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.data.preferences.ThemeMode
import id.catat.hutang.ui.DebtSortOption
import id.catat.hutang.ui.DebtStatusFilter
import id.catat.hutang.ui.LedgerTypeFilter
import id.catat.hutang.ui.LedgerViewMode
import java.util.Locale

@Immutable
data class AppStrings(
    val language: AppLanguage,
    val dateLocale: Locale,
    // Common
    val appTitle: String,
    val debtWord: String,
    val receivableWord: String,
    val back: String,
    val cancel: String,
    val close: String,
    val save: String,
    val choose: String,
    val delete: String,
    val edit: String,
    val undo: String,
    val loadingLabel: String,
    val settled: String,
    val active: String,
    val overdue: String,
    val dueSoon: String,
    val all: String,
    // Bottom navigation
    val navHome: String,
    val navLedger: String,
    val navSettings: String,
    // Home
    val homeTitle: String,
    val homeNoActiveSummary: String,
    val homeRecordCta: String,
    val homeNetPositionLabel: String,
    val homeNetEmptyStatus: String,
    val homeNetPositiveStatus: String,
    val homeNetNegativeStatus: String,
    val homeNetBalancedStatus: String,
    val homeUpcomingTitle: String,
    val homeSeeAll: String,
    val homeRecentTitle: String,
    val homeOpenLedger: String,
    val homeEmptyTitle: String,
    val homeEmptySubtitle: String,
    val homeAddDebt: String,
    val homeAddReceivable: String,
    // Ledger list
    val ledgerTitle: String,
    val ledgerAddNew: String,
    val ledgerSearchOpen: String,
    val ledgerSearchClose: String,
    val ledgerSortAction: String,
    val ledgerSearchPlaceholder: String,
    val ledgerClearSearch: String,
    val ledgerEmptyNoContacts: String,
    val ledgerEmptyNoDebt: String,
    val ledgerEmptyNoReceivable: String,
    val ledgerEmptyNoActive: String,
    val ledgerEmptyFilteredTitle: String,
    val ledgerEmptyFilteredSubtitle: String,
    val ledgerEmptyDefaultTitle: String,
    val ledgerEmptyDefaultSubtitle: String,
    val ledgerResetFilter: String,
    val ledgerNewRecordCta: String,
    val ledgerSortSheetTitle: String,
    val ledgerDeleteTitle: String,
    val ledgerViewToggleDesc: String,
    val ledgerAllSettledStatus: String,
    val ledgerStatusAllRecords: String,
    // Record card & metrics
    val metricAmount: String,
    val metricPaid: String,
    val metricRemaining: String,
    val cardTotalSettled: String,
    val cardRemainingDebt: String,
    val cardRemainingReceivable: String,
    val cardAddInstallment: String,
    val cardMarkUnsettled: String,
    val cardMarkSettled: String,
    val cardEditRecord: String,
    val cardHasProofDesc: String,
    val cardCloseImageDesc: String,
    // Person detail
    val personDetailTitle: String,
    val personNotFoundTitle: String,
    val personNotFoundSubtitle: String,
    val personRecordsListPrefix: String,
    // Debt detail
    val detailTitleFallback: String,
    val detailNotFoundTitle: String,
    val detailNotFoundSubtitle: String,
    val detailShareSummary: String,
    val detailShareChooser: String,
    val detailContactDialDesc: String,
    val detailRecordOptions: String,
    val detailDeleteRecord: String,
    val detailAddPaymentFab: String,
    val detailProgressLabel: String,
    val detailProofTitle: String,
    val detailProofSubtitle: String,
    val detailPaymentHistoryTitle: String,
    val detailNoPaymentsTitle: String,
    val detailNoPaymentsSubtitle: String,
    val detailDeletePaymentTitle: String,
    val detailPaymentOptions: String,
    val detailEditPayment: String,
    val detailViewProof: String,
    val detailPaymentSheetNew: String,
    val detailPaymentSheetEdit: String,
    val detailPaymentDateLabel: String,
    val detailPaymentDatePickDesc: String,
    val detailPaymentMethodLabel: String,
    val detailPaymentMethodPlaceholder: String,
    val detailPaymentNoteLabel: String,
    val detailAttachProof: String,
    val detailChangeProof: String,
    val detailRemoveProof: String,
    val detailPaymentAmountError: String,
    val detailSavePayment: String,
    val defaultPaymentMethod: String,
    val quickPaymentMethods: List<String>,
    // Form
    val formTitleCreate: String,
    val formLenderLabel: String,
    val formBorrowerLabel: String,
    val formSaveChanges: String,
    val formSaveDebt: String,
    val formSaveReceivable: String,
    val formAmountDebtLabel: String,
    val formAmountReceivableLabel: String,
    val formPartySectionTitle: String,
    val formNamePlaceholder: String,
    val formNameRequiredError: String,
    val formAmountPositiveError: String,
    val formSuggestionsLabel: String,
    val formPhoneLabel: String,
    val formPhonePlaceholder: String,
    val formDescLabel: String,
    val formDescPlaceholder: String,
    val formScheduleSectionTitle: String,
    val formLoanDateLabel: String,
    val formDueDateLabel: String,
    val formDueDatePlaceholder: String,
    val formClearDateDesc: String,
    val formReminderTitle: String,
    val formReminderNeedDueDate: String,
    val formProofOptionalTitle: String,
    val formProofAttachedTitle: String,
    val formProofPickHint: String,
    val formProofReplaceHint: String,
    val formOptionalDetailsLabel: String,
    val formDiscardTitle: String,
    val formDiscardBody: String,
    val formDiscardConfirm: String,
    val formKeepEditing: String,
    // Settings
    val settingsTitle: String,
    val settingsSectionAppearance: String,
    val settingsThemeTitle: String,
    val settingsLanguageTitle: String,
    val settingsCurrencyTitle: String,
    val settingsAutoCompleteTitle: String,
    val settingsAutoCompleteSubtitle: String,
    val settingsReminderTimeTitle: String,
    val settingsSectionSecurity: String,
    val settingsPinTitle: String,
    val settingsPinActive: String,
    val settingsPinInactive: String,
    val settingsBiometricTitle: String,
    val settingsBiometricNeedPin: String,
    val settingsBiometricUnavailable: String,
    val settingsBiometricNotEnrolled: String,
    val settingsBiometricActiveSubtitle: String,
    val settingsBiometricInactiveSubtitle: String,
    val settingsSectionBackup: String,
    val settingsExportJsonTitle: String,
    val settingsExportJsonSubtitle: String,
    val settingsImportJsonTitle: String,
    val settingsImportJsonSubtitle: String,
    val settingsExportCsvTitle: String,
    val settingsExportCsvSubtitle: String,
    val settingsSectionHelpAbout: String,
    val settingsTourTitle: String,
    val settingsTourSubtitle: String,
    val settingsAboutSubtitle: String,
    val settingsThemeDialogTitle: String,
    val settingsLanguageDialogTitle: String,
    val settingsCurrencyDialogTitle: String,
    val settingsReminderDialogTitle: String,
    val settingsPinDialogTitle: String,
    val settingsPinDialogBody: String,
    val settingsPinChange: String,
    val settingsPinDisable: String,
    val settingsImportDialogTitle: String,
    val settingsImportDialogBody: String,
    val settingsImportConfirm: String,
    // PIN & Biometric
    val pinUnlockTitle: String,
    val pinUnlockWithBioSubtitle: String,
    val pinUnlockPinOnlySubtitle: String,
    val pinWrongError: String,
    val pinCreateTitle: String,
    val pinCreateSubtitle: String,
    val pinConfirmTitle: String,
    val pinConfirmSubtitle: String,
    val pinMismatchError: String,
    val pinUsePinButton: String,
    val pinBioPromptTitle: String,
    val pinBioPromptSubtitle: String,
    val pinBioEnableTitle: String,
    val pinBioEnableSubtitle: String,
    val pinBioButtonDesc: String,
    val pinDeleteDigitDesc: String,
    // Guided Tour
    val tourSkip: String,
    val tourPrevious: String,
    val tourNext: String,
    val tourFinish: String,
    val tourStep1Title: String,
    val tourStep1Body: String,
    val tourStep2Title: String,
    val tourStep2Body: String,
    val tourStep3Title: String,
    val tourStep3Body: String,
    val tourStep4Title: String,
    val tourStep4Body: String,
    val tourStep5Title: String,
    val tourStep5Body: String,
    // Snackbars & reminders
    val snackAdded: String,
    val snackUpdated: String,
    val snackDeleted: String,
    val snackMarkedSettled: String,
    val snackMarkedUnsettled: String,
    val snackPaymentSettled: String,
    val snackPaymentAdded: String,
    val snackPaymentUpdated: String,
    val snackPaymentDeleted: String,
    val snackPinEnabled: String,
    val snackPinDisabled: String,
    val snackBioEnabled: String,
    val snackBioDisabled: String,
    val snackLanguageChanged: String
) {
    fun typeWord(type: DebtType): String = if (type == DebtType.HUTANG) debtWord else receivableWord

    fun homeGreeting(hourOfDay: Int): String = when (language) {
        AppLanguage.EN -> when (hourOfDay) {
            in 4..11 -> "Good Morning!"
            in 12..16 -> "Good Afternoon!"
            in 17..20 -> "Good Evening!"
            else -> "Good Night!"
        }
        AppLanguage.MS -> when (hourOfDay) {
            in 4..11 -> "Halo, Selamat Pagi!"
            in 12..14 -> "Halo, Selamat Tengah Hari!"
            in 15..18 -> "Halo, Selamat Petang!"
            else -> "Halo, Selamat Malam!"
        }
        AppLanguage.ZH_CN -> when (hourOfDay) {
            in 4..10 -> "早上好！"
            in 11..13 -> "中午好！"
            in 14..17 -> "下午好！"
            else -> "晚上好！"
        }
        AppLanguage.FR -> when (hourOfDay) {
            in 4..17 -> "Bonjour !"
            else -> "Bonsoir !"
        }
        AppLanguage.DE -> when (hourOfDay) {
            in 4..10 -> "Guten Morgen!"
            in 11..17 -> "Guten Tag!"
            else -> "Guten Abend!"
        }
        AppLanguage.PT_BR -> when (hourOfDay) {
            in 4..11 -> "Olá, Bom Dia!"
            in 12..17 -> "Olá, Boa Tarde!"
            else -> "Olá, Boa Noite!"
        }
        else -> when (hourOfDay) {
            in 4..10 -> "Halo, Selamat Pagi!"
            in 11..14 -> "Halo, Selamat Siang!"
            in 15..17 -> "Halo, Selamat Sore!"
            else -> "Halo, Selamat Malam!"
        }
    }

    fun activeRecordsCount(count: Int): String = when (language) {
        AppLanguage.EN -> "$count active ${if (count == 1) "record" else "records"}"
        AppLanguage.MS -> "$count rekod aktif"
        AppLanguage.ZH_CN -> "${count}笔进行中"
        AppLanguage.FR -> "$count ${if (count == 1) "entrée active" else "entrées actives"}"
        AppLanguage.DE -> "$count ${if (count == 1) "aktiver Eintrag" else "aktive Einträge"}"
        AppLanguage.PT_BR -> "$count ${if (count == 1) "registro ativo" else "registros ativos"}"
        else -> "$count catatan aktif"
    }

    fun overdueBadge(count: Int): String = when (language) {
        AppLanguage.EN -> "$count overdue"
        AppLanguage.MS -> "$count tertunggak"
        AppLanguage.ZH_CN -> "${count}笔逾期"
        AppLanguage.FR -> "$count en retard"
        AppLanguage.DE -> "$count überfällig"
        AppLanguage.PT_BR -> "$count ${if (count == 1) "atrasado" else "atrasados"}"
        else -> "$count terlambat"
    }

    fun overdueShortBadge(count: Int): String = overdueBadge(count)

    fun receivableBucket(count: Int): String = "$receivableWord ($count)"
    fun debtBucket(count: Int): String = "$debtWord ($count)"

    fun activeReceivableBucket(count: Int): String = when (language) {
        AppLanguage.EN -> "Active receivables ($count)"
        AppLanguage.MS -> "Piutang aktif ($count)"
        AppLanguage.ZH_CN -> "进行中应收 ($count)"
        AppLanguage.FR -> "Créances actives ($count)"
        AppLanguage.DE -> "Aktive Forderungen ($count)"
        AppLanguage.PT_BR -> "A receber ativo ($count)"
        else -> "Piutang aktif ($count)"
    }

    fun activeDebtBucket(count: Int): String = when (language) {
        AppLanguage.EN -> "Active debts ($count)"
        AppLanguage.MS -> "Hutang aktif ($count)"
        AppLanguage.ZH_CN -> "进行中欠款 ($count)"
        AppLanguage.FR -> "Dettes actives ($count)"
        AppLanguage.DE -> "Aktive Schulden ($count)"
        AppLanguage.PT_BR -> "Dívidas ativas ($count)"
        else -> "Hutang aktif ($count)"
    }

    fun totalActiveReceivable(count: Int): String = when (language) {
        AppLanguage.EN -> "Total active receivables ($count)"
        AppLanguage.MS -> "Jumlah piutang aktif ($count)"
        AppLanguage.ZH_CN -> "进行中应收总额 ($count)"
        AppLanguage.FR -> "Total créances actives ($count)"
        AppLanguage.DE -> "Aktive Forderungen gesamt ($count)"
        AppLanguage.PT_BR -> "Total ativo a receber ($count)"
        else -> "Total piutang aktif ($count)"
    }

    fun totalActiveDebt(count: Int): String = when (language) {
        AppLanguage.EN -> "Total active debts ($count)"
        AppLanguage.MS -> "Jumlah hutang aktif ($count)"
        AppLanguage.ZH_CN -> "进行中欠款总额 ($count)"
        AppLanguage.FR -> "Total dettes actives ($count)"
        AppLanguage.DE -> "Aktive Schulden gesamt ($count)"
        AppLanguage.PT_BR -> "Total de dívidas ativas ($count)"
        else -> "Total hutang aktif ($count)"
    }

    fun peopleSummary(peopleCount: Int, activeRecords: Int): String = when (language) {
        AppLanguage.EN -> "$peopleCount ${if (peopleCount == 1) "person" else "people"} · $activeRecords active"
        AppLanguage.MS -> "$peopleCount orang · $activeRecords aktif"
        AppLanguage.ZH_CN -> "${peopleCount}人 · ${activeRecords}笔进行中"
        AppLanguage.FR -> "$peopleCount ${if (peopleCount == 1) "personne" else "personnes"} · $activeRecords ${if (activeRecords == 1) "actif" else "actifs"}"
        AppLanguage.DE -> "$peopleCount ${if (peopleCount == 1) "Person" else "Personen"} · $activeRecords aktiv"
        AppLanguage.PT_BR -> "$peopleCount ${if (peopleCount == 1) "pessoa" else "pessoas"} · $activeRecords ${if (activeRecords == 1) "ativo" else "ativos"}"
        else -> "$peopleCount orang · $activeRecords aktif"
    }

    fun peopleStatusSummary(
        peopleCount: Int,
        recordCount: Int,
        activeCount: Int,
        status: DebtStatusFilter
    ): String {
        val peoplePart = when (language) {
            AppLanguage.EN -> "$peopleCount ${if (peopleCount == 1) "person" else "people"}"
            AppLanguage.MS -> "$peopleCount orang"
            AppLanguage.ZH_CN -> "${peopleCount}人"
            AppLanguage.FR -> "$peopleCount ${if (peopleCount == 1) "personne" else "personnes"}"
            AppLanguage.DE -> "$peopleCount ${if (peopleCount == 1) "Person" else "Personen"}"
            AppLanguage.PT_BR -> "$peopleCount ${if (peopleCount == 1) "pessoa" else "pessoas"}"
            else -> "$peopleCount orang"
        }
        return when (status) {
            DebtStatusFilter.SETTLED -> when (language) {
                AppLanguage.EN -> "$peoplePart · $recordCount settled"
                AppLanguage.MS -> "$peoplePart · $recordCount selesai"
                AppLanguage.ZH_CN -> "$peoplePart · ${recordCount}笔已结清"
                AppLanguage.FR -> "$peoplePart · $recordCount ${if (recordCount == 1) "soldée" else "soldées"}"
                AppLanguage.DE -> "$peoplePart · $recordCount beglichen"
                AppLanguage.PT_BR -> "$peoplePart · $recordCount ${if (recordCount == 1) "quitado" else "quitados"}"
                else -> "$peoplePart · $recordCount lunas"
            }
            DebtStatusFilter.OVERDUE -> when (language) {
                AppLanguage.EN -> "$peoplePart · $recordCount overdue"
                AppLanguage.MS -> "$peoplePart · $recordCount tertunggak"
                AppLanguage.ZH_CN -> "$peoplePart · ${recordCount}笔逾期"
                AppLanguage.FR -> "$peoplePart · $recordCount en retard"
                AppLanguage.DE -> "$peoplePart · $recordCount überfällig"
                AppLanguage.PT_BR -> "$peoplePart · $recordCount ${if (recordCount == 1) "atrasado" else "atrasados"}"
                else -> "$peoplePart · $recordCount terlambat"
            }
            else -> {
                if (activeCount == 0 && recordCount > 0) {
                    when (language) {
                        AppLanguage.EN -> "$peoplePart · $recordCount settled"
                        AppLanguage.MS -> "$peoplePart · $recordCount selesai"
                        AppLanguage.ZH_CN -> "$peoplePart · ${recordCount}笔已结清"
                        AppLanguage.FR -> "$peoplePart · $recordCount ${if (recordCount == 1) "soldée" else "soldées"}"
                        AppLanguage.DE -> "$peoplePart · $recordCount beglichen"
                        AppLanguage.PT_BR -> "$peoplePart · $recordCount ${if (recordCount == 1) "quitado" else "quitados"}"
                        else -> "$peoplePart · $recordCount lunas"
                    }
                } else {
                    peopleSummary(peopleCount, activeCount)
                }
            }
        }
    }

    fun settledListSummary(formattedTotal: String, count: Int): String = when (language) {
        AppLanguage.EN -> "$formattedTotal ($count settled)"
        AppLanguage.MS -> "$formattedTotal ($count selesai)"
        AppLanguage.ZH_CN -> "$formattedTotal（${count}笔已结清）"
        AppLanguage.FR -> "$formattedTotal ($count ${if (count == 1) "soldée" else "soldées"})"
        AppLanguage.DE -> "$formattedTotal ($count beglichen)"
        AppLanguage.PT_BR -> "$formattedTotal ($count ${if (count == 1) "quitado" else "quitados"})"
        else -> "$formattedTotal ($count lunas)"
    }

    fun overdueListSummary(formattedTotal: String, count: Int): String = when (language) {
        AppLanguage.EN -> "$formattedTotal ($count overdue)"
        AppLanguage.MS -> "$formattedTotal ($count tertunggak)"
        AppLanguage.ZH_CN -> "$formattedTotal（${count}笔逾期）"
        AppLanguage.FR -> "$formattedTotal ($count en retard)"
        AppLanguage.DE -> "$formattedTotal ($count überfällig)"
        AppLanguage.PT_BR -> "$formattedTotal ($count ${if (count == 1) "atrasado" else "atrasados"})"
        else -> "$formattedTotal ($count terlambat)"
    }

    fun ledgerEmptyForStatus(status: DebtStatusFilter): String = when (status) {
        DebtStatusFilter.SETTLED -> when (language) {
            AppLanguage.EN -> "No settled records"
            AppLanguage.MS -> "Belum ada rekod selesai"
            AppLanguage.ZH_CN -> "暂无已结清记录"
            AppLanguage.FR -> "Aucune entrée soldée"
            AppLanguage.DE -> "Keine beglichenen Einträge"
            AppLanguage.PT_BR -> "Nenhum registro quitado"
            else -> "Belum ada catatan lunas"
        }
        DebtStatusFilter.OVERDUE -> when (language) {
            AppLanguage.EN -> "No overdue records"
            AppLanguage.MS -> "Tiada rekod tertunggak"
            AppLanguage.ZH_CN -> "暂无逾期记录"
            AppLanguage.FR -> "Aucune entrée en retard"
            AppLanguage.DE -> "Keine überfälligen Einträge"
            AppLanguage.PT_BR -> "Nenhum registro atrasado"
            else -> "Tidak ada catatan terlambat"
        }
        else -> ledgerEmptyNoActive
    }

    fun personFilteredSettledSubtitle(count: Int, phone: String): String {
        val base = when (language) {
            AppLanguage.EN -> "$count settled ${if (count == 1) "record" else "records"}"
            AppLanguage.MS -> "$count rekod selesai"
            AppLanguage.ZH_CN -> "${count}笔已结清记录"
            AppLanguage.FR -> "$count ${if (count == 1) "entrée soldée" else "entrées soldées"}"
            AppLanguage.DE -> "$count ${if (count == 1) "beglichener Eintrag" else "beglichene Einträge"}"
            AppLanguage.PT_BR -> "$count ${if (count == 1) "registro quitado" else "registros quitados"}"
            else -> "$count catatan lunas"
        }
        return if (phone.isNotBlank()) "$base · $phone" else base
    }

    fun totalSettledBucket(count: Int): String = when (language) {
        AppLanguage.EN -> "Total settled ($count)"
        AppLanguage.MS -> "Jumlah selesai ($count)"
        AppLanguage.ZH_CN -> "已结清总额 ($count)"
        AppLanguage.FR -> "Total soldé ($count)"
        AppLanguage.DE -> "Beglichen gesamt ($count)"
        AppLanguage.PT_BR -> "Total quitado ($count)"
        else -> "Total lunas ($count)"
    }

    fun openRecordDetailAction(): String = when (language) {
        AppLanguage.EN -> "Open record detail"
        AppLanguage.MS -> "Buka butiran rekod"
        AppLanguage.ZH_CN -> "查看记录详情"
        AppLanguage.FR -> "Ouvrir le détail"
        AppLanguage.DE -> "Eintrag öffnen"
        AppLanguage.PT_BR -> "Abrir detalhes"
        else -> "Buka detail catatan"
    }

    fun openContactSummaryAction(): String = when (language) {
        AppLanguage.EN -> "View contact summary"
        AppLanguage.MS -> "Lihat ringkasan kenalan"
        AppLanguage.ZH_CN -> "查看联系人汇总"
        AppLanguage.FR -> "Voir le résumé du contact"
        AppLanguage.DE -> "Kontaktübersicht öffnen"
        AppLanguage.PT_BR -> "Ver resumo do contato"
        else -> "Lihat rekap kontak"
    }

    fun netSummary(formattedNet: String, activeCount: Int): String = when (language) {
        AppLanguage.EN -> "Net $formattedNet ($activeCount active)"
        AppLanguage.MS -> "Bersih $formattedNet ($activeCount aktif)"
        AppLanguage.ZH_CN -> "净额 $formattedNet (${activeCount}笔进行中)"
        AppLanguage.FR -> "Solde $formattedNet ($activeCount ${if (activeCount == 1) "actif" else "actifs"})"
        AppLanguage.DE -> "Saldo $formattedNet ($activeCount aktiv)"
        AppLanguage.PT_BR -> "Saldo $formattedNet ($activeCount ${if (activeCount == 1) "ativo" else "ativos"})"
        else -> "Selisih $formattedNet ($activeCount aktif)"
    }

    fun totalSummary(formattedTotal: String, activeCount: Int): String = when (language) {
        AppLanguage.EN -> "$formattedTotal ($activeCount active)"
        AppLanguage.MS -> "$formattedTotal ($activeCount aktif)"
        AppLanguage.ZH_CN -> "$formattedTotal (${activeCount}笔进行中)"
        AppLanguage.FR -> "$formattedTotal ($activeCount ${if (activeCount == 1) "actif" else "actifs"})"
        AppLanguage.DE -> "$formattedTotal ($activeCount aktiv)"
        AppLanguage.PT_BR -> "$formattedTotal ($activeCount ${if (activeCount == 1) "ativo" else "ativos"})"
        else -> "$formattedTotal ($activeCount aktif)"
    }

    fun personRecordsSubtitle(total: Int, active: Int, phone: String): String {
        val base = when (language) {
            AppLanguage.EN -> {
                val recWord = if (total == 1) "record" else "records"
                val statePart = if (active > 0) "($active active)" else "(all settled)"
                "$total $recWord $statePart"
            }
            AppLanguage.MS -> {
                val statePart = if (active > 0) "($active aktif)" else "(semua selesai)"
                "$total rekod $statePart"
            }
            AppLanguage.ZH_CN -> {
                val statePart = if (active > 0) "(${active}笔进行中)" else "(已全部结清)"
                "${total}笔记录 $statePart"
            }
            AppLanguage.FR -> {
                val recWord = if (total == 1) "entrée" else "entrées"
                val statePart = if (active > 0) "($active ${if (active == 1) "active" else "actives"})" else "(tout soldé)"
                "$total $recWord $statePart"
            }
            AppLanguage.DE -> {
                val recWord = if (total == 1) "Eintrag" else "Einträge"
                val statePart = if (active > 0) "($active aktiv)" else "(alle beglichen)"
                "$total $recWord $statePart"
            }
            AppLanguage.PT_BR -> {
                val recWord = if (total == 1) "registro" else "registros"
                val statePart = if (active > 0) "($active ${if (active == 1) "ativo" else "ativos"})" else "(tudo quitado)"
                "$total $recWord $statePart"
            }
            else -> {
                val statePart = if (active > 0) "($active aktif)" else "(semua lunas)"
                "$total catatan $statePart"
            }
        }
        return if (phone.isNotBlank()) "$base · $phone" else base
    }

    fun personDetailTxSubtitle(total: Int, active: Int): String = when (language) {
        AppLanguage.EN -> "$total ${if (total == 1) "record" else "records"} ($active active)"
        AppLanguage.MS -> "$total rekod ($active aktif)"
        AppLanguage.ZH_CN -> "${total}笔记录 (${active}笔进行中)"
        AppLanguage.FR -> "$total ${if (total == 1) "entrée" else "entrées"} ($active ${if (active == 1) "active" else "actives"})"
        AppLanguage.DE -> "$total ${if (total == 1) "Eintrag" else "Einträge"} ($active aktiv)"
        AppLanguage.PT_BR -> "$total ${if (total == 1) "registro" else "registros"} ($active ${if (active == 1) "ativo" else "ativos"})"
        else -> "$total catatan ($active aktif)"
    }

    fun personNetLabel(name: String): String = when (language) {
        AppLanguage.EN -> "Active net balance with $name"
        AppLanguage.MS -> "Baki bersih aktif dengan $name"
        AppLanguage.ZH_CN -> "与${name}的当前净额"
        AppLanguage.FR -> "Solde net actif avec $name"
        AppLanguage.DE -> "Aktiver Netto-Saldo mit $name"
        AppLanguage.PT_BR -> "Saldo líquido ativo com $name"
        else -> "Selisih aktif dengan $name"
    }

    fun moreRecordsHint(hiddenCount: Int): String = when (language) {
        AppLanguage.EN -> "+$hiddenCount more ${if (hiddenCount == 1) "record" else "records"}, tap to view all"
        AppLanguage.MS -> "+$hiddenCount lagi rekod, ketik untuk lihat semua"
        AppLanguage.ZH_CN -> "还有${hiddenCount}笔记录，点击查看全部"
        AppLanguage.FR -> "+$hiddenCount ${if (hiddenCount == 1) "autre entrée" else "autres entrées"}, toucher pour tout voir"
        AppLanguage.DE -> "+$hiddenCount weitere ${if (hiddenCount == 1) "Eintrag" else "Einträge"}, tippen für alle"
        AppLanguage.PT_BR -> "+$hiddenCount ${if (hiddenCount == 1) "registro" else "registros"}, toque para ver tudo"
        else -> "+$hiddenCount catatan lainnya, ketuk untuk lihat semua"
    }

    fun dueOverdueLine(shortDate: String): String = when (language) {
        AppLanguage.EN -> "Overdue $shortDate"
        AppLanguage.MS -> "Tertunggak $shortDate"
        AppLanguage.ZH_CN -> "已逾期 $shortDate"
        AppLanguage.FR -> "En retard $shortDate"
        AppLanguage.DE -> "Überfällig $shortDate"
        AppLanguage.PT_BR -> "Atrasado $shortDate"
        else -> "Terlambat $shortDate"
    }

    fun dueSoonLine(shortDate: String): String = when (language) {
        AppLanguage.EN -> "Due $shortDate"
        AppLanguage.MS -> "Tempoh $shortDate"
        AppLanguage.ZH_CN -> "到期 $shortDate"
        AppLanguage.FR -> "Échéance $shortDate"
        AppLanguage.DE -> "Fällig $shortDate"
        AppLanguage.PT_BR -> "Vence $shortDate"
        else -> "Jatuh tempo $shortDate"
    }

    fun recordedDateLine(shortDate: String): String = when (language) {
        AppLanguage.EN -> "Recorded $shortDate"
        AppLanguage.MS -> "Direkod $shortDate"
        AppLanguage.ZH_CN -> "记录于 $shortDate"
        AppLanguage.FR -> "Noté le $shortDate"
        AppLanguage.DE -> "Erfasst am $shortDate"
        AppLanguage.PT_BR -> "Registrado em $shortDate"
        else -> "Dicatat $shortDate"
    }

    fun duePrefix(dateText: String): String = when (language) {
        AppLanguage.EN -> "Due: $dateText"
        AppLanguage.MS -> "Tempoh: $dateText"
        AppLanguage.ZH_CN -> "到期：$dateText"
        AppLanguage.FR -> "Échéance : $dateText"
        AppLanguage.DE -> "Fällig: $dateText"
        AppLanguage.PT_BR -> "Venc.: $dateText"
        else -> "Tempo: $dateText"
    }

    fun paidInline(formattedPaid: String): String = when (language) {
        AppLanguage.EN -> "Paid $formattedPaid"
        AppLanguage.MS -> "Dibayar $formattedPaid"
        AppLanguage.ZH_CN -> "已还 $formattedPaid"
        AppLanguage.FR -> "Payé $formattedPaid"
        AppLanguage.DE -> "Bezahlt $formattedPaid"
        AppLanguage.PT_BR -> "Pago $formattedPaid"
        else -> "Dibayar $formattedPaid"
    }

    fun ofTotalInline(formattedTotal: String): String = when (language) {
        AppLanguage.EN -> "of $formattedTotal"
        AppLanguage.MS -> "daripada $formattedTotal"
        AppLanguage.ZH_CN -> "共 $formattedTotal"
        AppLanguage.FR -> "sur $formattedTotal"
        AppLanguage.DE -> "von $formattedTotal"
        AppLanguage.PT_BR -> "de $formattedTotal"
        else -> "dari $formattedTotal"
    }

    fun contactLine(phone: String): String = when (language) {
        AppLanguage.EN -> "Contact: $phone"
        AppLanguage.MS -> "Kenalan: $phone"
        AppLanguage.ZH_CN -> "联系方式：$phone"
        AppLanguage.FR -> "Contact : $phone"
        AppLanguage.DE -> "Kontakt: $phone"
        AppLanguage.PT_BR -> "Contato: $phone"
        else -> "Kontak: $phone"
    }

    fun paymentTimes(count: Int): String = when (language) {
        AppLanguage.EN -> "$count ${if (count == 1) "entry" else "entries"}"
        AppLanguage.MS -> "$count kali"
        AppLanguage.ZH_CN -> "${count}次"
        AppLanguage.FR -> "$count ${if (count == 1) "paiement" else "paiements"}"
        AppLanguage.DE -> "$count ${if (count == 1) "Zahlung" else "Zahlungen"}"
        AppLanguage.PT_BR -> "$count ${if (count == 1) "pagamento" else "pagamentos"}"
        else -> "$count kali"
    }

    fun fillRemainingLabel(formattedAmount: String): String = when (language) {
        AppLanguage.EN -> "Fill remaining ($formattedAmount)"
        AppLanguage.MS -> "Isi baki penuh ($formattedAmount)"
        AppLanguage.ZH_CN -> "填入剩余金额 ($formattedAmount)"
        AppLanguage.FR -> "Remplir le solde ($formattedAmount)"
        AppLanguage.DE -> "Restbetrag übernehmen ($formattedAmount)"
        AppLanguage.PT_BR -> "Preencher restante ($formattedAmount)"
        else -> "Isi sisa lunas ($formattedAmount)"
    }

    fun paymentAmountLabel(symbol: String): String = when (language) {
        AppLanguage.EN -> "Payment amount ($symbol)"
        AppLanguage.MS -> "Jumlah bayaran ($symbol)"
        AppLanguage.ZH_CN -> "还款金额 ($symbol)"
        AppLanguage.FR -> "Montant du paiement ($symbol)"
        AppLanguage.DE -> "Zahlungsbetrag ($symbol)"
        AppLanguage.PT_BR -> "Valor do pagamento ($symbol)"
        else -> "Nominal pembayaran ($symbol)"
    }

    fun deleteRecordBody(name: String): String = when (language) {
        AppLanguage.EN -> "This will permanently delete $name's record and all of its payment history."
        AppLanguage.MS -> "Rekod milik $name bersama semua sejarah bayarannya akan dipadam secara kekal."
        AppLanguage.ZH_CN -> "这将永久删除${name}的记录及其全部还款记录。"
        AppLanguage.FR -> "L'entrée de $name et tout son historique de paiements seront supprimés définitivement."
        AppLanguage.DE -> "Der Eintrag von $name und der gesamte Zahlungsverlauf werden dauerhaft gelöscht."
        AppLanguage.PT_BR -> "O registro de $name e todo o histórico de pagamentos serão excluídos permanentemente."
        else -> "Catatan milik $name beserta seluruh riwayat cicilannya akan dihapus permanen."
    }

    fun deletePersonRecordBody(code: String, name: String): String = when (language) {
        AppLanguage.EN -> "Record $code for $name and all of its payments will be permanently deleted."
        AppLanguage.MS -> "Rekod $code milik $name bersama semua bayarannya akan dipadam secara kekal."
        AppLanguage.ZH_CN -> "${name}的记录 $code 及其全部还款将被永久删除。"
        AppLanguage.FR -> "L'entrée $code de $name et tous ses paiements seront supprimés définitivement."
        AppLanguage.DE -> "Der Eintrag $code für $name und alle zugehörigen Zahlungen werden dauerhaft gelöscht."
        AppLanguage.PT_BR -> "O registro $code de $name e todos os pagamentos serão excluídos permanentemente."
        else -> "Catatan $code milik $name beserta seluruh cicilannya akan dihapus permanen."
    }

    fun deletePaymentBody(formattedAmount: String): String = when (language) {
        AppLanguage.EN -> "The payment of $formattedAmount will be removed from history."
        AppLanguage.MS -> "Bayaran sebanyak $formattedAmount akan dipadam daripada sejarah."
        AppLanguage.ZH_CN -> "金额为 $formattedAmount 的还款记录将被删除。"
        AppLanguage.FR -> "Le paiement de $formattedAmount sera supprimé de l'historique."
        AppLanguage.DE -> "Die Zahlung über $formattedAmount wird aus dem Verlauf entfernt."
        AppLanguage.PT_BR -> "O pagamento de $formattedAmount será removido do histórico."
        else -> "Pembayaran sebesar $formattedAmount akan dihapus dari riwayat."
    }

    fun formTitleEdit(type: DebtType): String = when (language) {
        AppLanguage.EN -> "Edit ${typeWord(type)}"
        AppLanguage.MS -> "Ubah ${typeWord(type)}"
        AppLanguage.ZH_CN -> "编辑${typeWord(type)}"
        AppLanguage.FR -> "Modifier ${typeWord(type).lowercase(dateLocale)}"
        AppLanguage.DE -> "${typeWord(type)} bearbeiten"
        AppLanguage.PT_BR -> "Editar ${typeWord(type)}"
        else -> "Ubah ${typeWord(type)}"
    }

    fun reminderTimeHint(formattedTime: String): String = when (language) {
        AppLanguage.EN -> "Notification at $formattedTime on the due date"
        AppLanguage.MS -> "Pemberitahuan jam $formattedTime pada tarikh tamat tempoh"
        AppLanguage.ZH_CN -> "将在到期日 $formattedTime 发送提醒"
        AppLanguage.FR -> "Notification à $formattedTime à la date d'échéance"
        AppLanguage.DE -> "Benachrichtigung um $formattedTime am Fälligkeitsdatum"
        AppLanguage.PT_BR -> "Notificação às $formattedTime na data de vencimento"
        else -> "Notifikasi pukul $formattedTime pada tanggal jatuh tempo"
    }

    fun reminderSettingsSubtitle(formattedTime: String): String = when (language) {
        AppLanguage.EN -> "Notify at $formattedTime"
        AppLanguage.MS -> "Ingatkan pada $formattedTime"
        AppLanguage.ZH_CN -> "每天 $formattedTime 提醒"
        AppLanguage.FR -> "Notifier à $formattedTime"
        AppLanguage.DE -> "Erinnerung um $formattedTime"
        AppLanguage.PT_BR -> "Notificar às $formattedTime"
        else -> "Notifikasi pukul $formattedTime"
    }

    fun reminderNotificationTitle(typeLabel: String, name: String): String = when (language) {
        AppLanguage.EN -> "$typeLabel Reminder: $name"
        AppLanguage.MS -> "Peringatan $typeLabel: $name"
        AppLanguage.ZH_CN -> "${typeLabel}提醒：$name"
        AppLanguage.FR -> "Rappel ($typeLabel) : $name"
        AppLanguage.DE -> "$typeLabel-Erinnerung: $name"
        AppLanguage.PT_BR -> "Lembrete ($typeLabel): $name"
        else -> "Pengingat $typeLabel: $name"
    }

    fun reminderNotificationBody(
        isHutang: Boolean,
        typeLabel: String,
        name: String,
        formattedAmount: String
    ): String = when (language) {
        AppLanguage.EN -> {
            val action = if (isHutang) "due to pay" else "due to collect"
            "$typeLabel with $name ($formattedAmount) is $action today."
        }
        AppLanguage.MS -> {
            val action = if (isHutang) "perlu dibayar" else "perlu dikutip"
            "$typeLabel bersama $name ($formattedAmount) $action hari ini."
        }
        AppLanguage.ZH_CN -> {
            val action = if (isHutang) "需支付" else "需收回"
            "与${name}的${typeLabel}（$formattedAmount）今日到期${action}。"
        }
        AppLanguage.FR -> {
            val action = if (isHutang) "à payer" else "à encaisser"
            "$typeLabel avec $name ($formattedAmount) est $action aujourd'hui."
        }
        AppLanguage.DE -> {
            val action = if (isHutang) "zur Zahlung" else "zum Einzug"
            "$typeLabel mit $name ($formattedAmount) ist heute $action fällig."
        }
        AppLanguage.PT_BR -> {
            val action = if (isHutang) "vence para pagamento" else "vence para recebimento"
            "$typeLabel com $name ($formattedAmount) $action hoje."
        }
        else -> {
            val action = if (isHutang) "jatuh tempo bayar" else "jatuh tempo tagih"
            "$typeLabel ke/dari $name ($formattedAmount) sudah $action hari ini."
        }
    }

    fun themeLabel(mode: ThemeMode): String = when (language) {
        AppLanguage.EN -> when (mode) {
            ThemeMode.SYSTEM -> "Follow system"
            ThemeMode.LIGHT -> "Light"
            ThemeMode.DARK -> "Dark"
        }
        AppLanguage.MS -> when (mode) {
            ThemeMode.SYSTEM -> "Ikut sistem"
            ThemeMode.LIGHT -> "Cerah"
            ThemeMode.DARK -> "Gelap"
        }
        AppLanguage.ZH_CN -> when (mode) {
            ThemeMode.SYSTEM -> "跟随系统"
            ThemeMode.LIGHT -> "浅色"
            ThemeMode.DARK -> "深色"
        }
        AppLanguage.FR -> when (mode) {
            ThemeMode.SYSTEM -> "Suivre le système"
            ThemeMode.LIGHT -> "Clair"
            ThemeMode.DARK -> "Sombre"
        }
        AppLanguage.DE -> when (mode) {
            ThemeMode.SYSTEM -> "System folgen"
            ThemeMode.LIGHT -> "Hell"
            ThemeMode.DARK -> "Dunkel"
        }
        AppLanguage.PT_BR -> when (mode) {
            ThemeMode.SYSTEM -> "Seguir o sistema"
            ThemeMode.LIGHT -> "Claro"
            ThemeMode.DARK -> "Escuro"
        }
        else -> when (mode) {
            ThemeMode.SYSTEM -> "Ikuti sistem"
            ThemeMode.LIGHT -> "Terang"
            ThemeMode.DARK -> "Gelap"
        }
    }

    fun themeDialogLabel(mode: ThemeMode): String = when (language) {
        AppLanguage.EN -> when (mode) {
            ThemeMode.SYSTEM -> "Follow system theme"
            ThemeMode.LIGHT -> "Light mode"
            ThemeMode.DARK -> "Dark mode"
        }
        AppLanguage.MS -> when (mode) {
            ThemeMode.SYSTEM -> "Ikut tetapan sistem"
            ThemeMode.LIGHT -> "Mod cerah"
            ThemeMode.DARK -> "Mod gelap"
        }
        AppLanguage.ZH_CN -> when (mode) {
            ThemeMode.SYSTEM -> "跟随系统主题"
            ThemeMode.LIGHT -> "浅色模式"
            ThemeMode.DARK -> "深色模式"
        }
        AppLanguage.FR -> when (mode) {
            ThemeMode.SYSTEM -> "Suivre le thème du système"
            ThemeMode.LIGHT -> "Mode clair"
            ThemeMode.DARK -> "Mode sombre"
        }
        AppLanguage.DE -> when (mode) {
            ThemeMode.SYSTEM -> "Systemdesign verwenden"
            ThemeMode.LIGHT -> "Heller Modus"
            ThemeMode.DARK -> "Dunkler Modus"
        }
        AppLanguage.PT_BR -> when (mode) {
            ThemeMode.SYSTEM -> "Seguir tema do sistema"
            ThemeMode.LIGHT -> "Modo claro"
            ThemeMode.DARK -> "Modo escuro"
        }
        else -> when (mode) {
            ThemeMode.SYSTEM -> "Ikuti pengaturan sistem"
            ThemeMode.LIGHT -> "Mode terang"
            ThemeMode.DARK -> "Mode gelap"
        }
    }

    fun languageLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.SYSTEM -> when (language) {
            AppLanguage.EN -> "Follow system"
            AppLanguage.MS -> "Ikut sistem"
            AppLanguage.ZH_CN -> "跟随系统"
            AppLanguage.FR -> "Suivre le système"
            AppLanguage.DE -> "System folgen"
            AppLanguage.PT_BR -> "Seguir o sistema"
            else -> "Ikuti sistem"
        }
        AppLanguage.ID -> "Bahasa Indonesia"
        AppLanguage.EN -> "English"
        AppLanguage.MS -> "Bahasa Melayu"
        AppLanguage.ZH_CN -> "简体中文"
        AppLanguage.FR -> "Français"
        AppLanguage.DE -> "Deutsch"
        AppLanguage.PT_BR -> "Português (Brasil)"
    }

    fun currencyLabel(option: CurrencyOption): String = when (language) {
        AppLanguage.EN -> when (option) {
            CurrencyOption.IDR -> "Indonesian Rupiah (Rp)"
            CurrencyOption.MYR -> "Malaysian Ringgit (RM)"
            CurrencyOption.SGD -> "Singapore Dollar (S$)"
            CurrencyOption.USD -> "US Dollar ($)"
            CurrencyOption.EUR -> "Euro (€)"
        }
        AppLanguage.MS -> when (option) {
            CurrencyOption.IDR -> "Rupiah Indonesia (Rp)"
            CurrencyOption.MYR -> "Ringgit Malaysia (RM)"
            CurrencyOption.SGD -> "Dolar Singapura (S$)"
            CurrencyOption.USD -> "Dolar AS ($)"
            CurrencyOption.EUR -> "Euro (€)"
        }
        AppLanguage.ZH_CN -> when (option) {
            CurrencyOption.IDR -> "印尼盾 (Rp)"
            CurrencyOption.MYR -> "马来西亚林吉特 (RM)"
            CurrencyOption.SGD -> "新加坡元 (S$)"
            CurrencyOption.USD -> "美元 ($)"
            CurrencyOption.EUR -> "欧元 (€)"
        }
        AppLanguage.FR -> when (option) {
            CurrencyOption.IDR -> "Roupie indonésienne (Rp)"
            CurrencyOption.MYR -> "Ringgit malaisien (RM)"
            CurrencyOption.SGD -> "Dollar de Singapour (S$)"
            CurrencyOption.USD -> "Dollar américain ($)"
            CurrencyOption.EUR -> "Euro (€)"
        }
        AppLanguage.DE -> when (option) {
            CurrencyOption.IDR -> "Indonesische Rupiah (Rp)"
            CurrencyOption.MYR -> "Malaysischer Ringgit (RM)"
            CurrencyOption.SGD -> "Singapur-Dollar (S$)"
            CurrencyOption.USD -> "US-Dollar ($)"
            CurrencyOption.EUR -> "Euro (€)"
        }
        AppLanguage.PT_BR -> when (option) {
            CurrencyOption.IDR -> "Rupia indonésia (Rp)"
            CurrencyOption.MYR -> "Ringgit malaio (RM)"
            CurrencyOption.SGD -> "Dólar de Singapura (S$)"
            CurrencyOption.USD -> "Dólar americano ($)"
            CurrencyOption.EUR -> "Euro (€)"
        }
        else -> option.label
    }

    fun statusFilterLabel(filter: DebtStatusFilter): String = when (filter) {
        DebtStatusFilter.ALL -> all
        DebtStatusFilter.ACTIVE -> active
        DebtStatusFilter.SETTLED -> settled
        DebtStatusFilter.OVERDUE -> overdue
    }

    fun typeFilterLabel(filter: LedgerTypeFilter): String = when (filter) {
        LedgerTypeFilter.ALL -> all
        LedgerTypeFilter.HUTANG -> debtWord
        LedgerTypeFilter.PIUTANG -> receivableWord
    }

    fun viewModeLabel(mode: LedgerViewMode): String = when (language) {
        AppLanguage.EN -> when (mode) {
            LedgerViewMode.TRANSACTIONS -> "By Transaction"
            LedgerViewMode.PEOPLE -> "By Person"
        }
        AppLanguage.MS -> when (mode) {
            LedgerViewMode.TRANSACTIONS -> "Ikut Rekod"
            LedgerViewMode.PEOPLE -> "Ikut Orang"
        }
        AppLanguage.ZH_CN -> when (mode) {
            LedgerViewMode.TRANSACTIONS -> "按记录"
            LedgerViewMode.PEOPLE -> "按联系人"
        }
        AppLanguage.FR -> when (mode) {
            LedgerViewMode.TRANSACTIONS -> "Par entrée"
            LedgerViewMode.PEOPLE -> "Par personne"
        }
        AppLanguage.DE -> when (mode) {
            LedgerViewMode.TRANSACTIONS -> "Nach Eintrag"
            LedgerViewMode.PEOPLE -> "Nach Person"
        }
        AppLanguage.PT_BR -> when (mode) {
            LedgerViewMode.TRANSACTIONS -> "Por registro"
            LedgerViewMode.PEOPLE -> "Por pessoa"
        }
        else -> when (mode) {
            LedgerViewMode.TRANSACTIONS -> "Per Transaksi"
            LedgerViewMode.PEOPLE -> "Per Orang"
        }
    }

    fun sortOptionLabel(option: DebtSortOption): String = when (language) {
        AppLanguage.EN -> when (option) {
            DebtSortOption.NEWEST -> "Newest"
            DebtSortOption.HIGHEST_REMAINING -> "Highest Remaining"
            DebtSortOption.HIGHEST_AMOUNT -> "Highest Amount"
            DebtSortOption.DUE_SOON -> "Earliest Due Date"
            DebtSortOption.NAME_ASC -> "Name A-Z"
        }
        AppLanguage.MS -> when (option) {
            DebtSortOption.NEWEST -> "Terbaharu"
            DebtSortOption.HIGHEST_REMAINING -> "Baki Tertinggi"
            DebtSortOption.HIGHEST_AMOUNT -> "Jumlah Tertinggi"
            DebtSortOption.DUE_SOON -> "Tempoh Terdekat"
            DebtSortOption.NAME_ASC -> "Nama A-Z"
        }
        AppLanguage.ZH_CN -> when (option) {
            DebtSortOption.NEWEST -> "最新优先"
            DebtSortOption.HIGHEST_REMAINING -> "剩余金额最高"
            DebtSortOption.HIGHEST_AMOUNT -> "总金额最高"
            DebtSortOption.DUE_SOON -> "最近到期"
            DebtSortOption.NAME_ASC -> "姓名 A-Z"
        }
        AppLanguage.FR -> when (option) {
            DebtSortOption.NEWEST -> "Plus récents"
            DebtSortOption.HIGHEST_REMAINING -> "Reste le plus élevé"
            DebtSortOption.HIGHEST_AMOUNT -> "Montant le plus élevé"
            DebtSortOption.DUE_SOON -> "Échéance la plus proche"
            DebtSortOption.NAME_ASC -> "Nom A-Z"
        }
        AppLanguage.DE -> when (option) {
            DebtSortOption.NEWEST -> "Neueste"
            DebtSortOption.HIGHEST_REMAINING -> "Höchster Restbetrag"
            DebtSortOption.HIGHEST_AMOUNT -> "Höchster Betrag"
            DebtSortOption.DUE_SOON -> "Nächste Fälligkeit"
            DebtSortOption.NAME_ASC -> "Name A-Z"
        }
        AppLanguage.PT_BR -> when (option) {
            DebtSortOption.NEWEST -> "Mais recentes"
            DebtSortOption.HIGHEST_REMAINING -> "Maior saldo restante"
            DebtSortOption.HIGHEST_AMOUNT -> "Maior valor"
            DebtSortOption.DUE_SOON -> "Vencimento mais próximo"
            DebtSortOption.NAME_ASC -> "Nome A-Z"
        }
        else -> option.label
    }

    fun tourStepCounter(current: Int, total: Int): String = when (language) {
        AppLanguage.EN -> "Step $current of $total"
        AppLanguage.MS -> "Langkah $current daripada $total"
        AppLanguage.ZH_CN -> "第 $current / $total 步"
        AppLanguage.FR -> "Étape $current sur $total"
        AppLanguage.DE -> "Schritt $current von $total"
        AppLanguage.PT_BR -> "Passo $current de $total"
        else -> "Langkah $current dari $total"
    }

    fun snackCurrencyChanged(code: String): String = when (language) {
        AppLanguage.EN -> "Currency changed to $code"
        AppLanguage.MS -> "Mata wang ditukar kepada $code"
        AppLanguage.ZH_CN -> "货币已切换为 $code"
        AppLanguage.FR -> "Devise changée en $code"
        AppLanguage.DE -> "Währung auf $code geändert"
        AppLanguage.PT_BR -> "Moeda alterada para $code"
        else -> "Mata uang diubah ke $code"
    }

    fun snackReminderTimeSet(formattedTime: String): String = when (language) {
        AppLanguage.EN -> "Reminder time set to $formattedTime"
        AppLanguage.MS -> "Masa peringatan ditetapkan ke $formattedTime"
        AppLanguage.ZH_CN -> "提醒时间已设为 $formattedTime"
        AppLanguage.FR -> "Heure de rappel définie sur $formattedTime"
        AppLanguage.DE -> "Erinnerungszeit auf $formattedTime gesetzt"
        AppLanguage.PT_BR -> "Horário do lembrete definido para $formattedTime"
        else -> "Jam pengingat diatur ke $formattedTime"
    }

    fun snackBackupExported(count: Int): String = when (language) {
        AppLanguage.EN -> "JSON backup saved ($count records)"
        AppLanguage.MS -> "Sandaran JSON disimpan ($count rekod)"
        AppLanguage.ZH_CN -> "JSON 备份已保存（${count}笔记录）"
        AppLanguage.FR -> "Sauvegarde JSON enregistrée ($count entrées)"
        AppLanguage.DE -> "JSON-Backup gespeichert ($count Einträge)"
        AppLanguage.PT_BR -> "Backup JSON salvo ($count registros)"
        else -> "Backup JSON berhasil ($count catatan)"
    }

    fun snackBackupExportFailed(reason: String?): String = when (language) {
        AppLanguage.EN -> "Backup export failed: ${reason ?: "I/O error"}"
        AppLanguage.MS -> "Eksport sandaran gagal: ${reason ?: "ralat I/O"}"
        AppLanguage.ZH_CN -> "备份导出失败：${reason ?: "读写错误"}"
        AppLanguage.FR -> "Échec de l'exportation : ${reason ?: "erreur d'E/S"}"
        AppLanguage.DE -> "Backup-Export fehlgeschlagen: ${reason ?: "E/A-Fehler"}"
        AppLanguage.PT_BR -> "Falha ao exportar backup: ${reason ?: "erro de E/S"}"
        else -> "Gagal ekspor backup: ${reason ?: "kesalahan I/O"}"
    }

    fun snackBackupRestored(count: Int): String = when (language) {
        AppLanguage.EN -> "Restored $count records"
        AppLanguage.MS -> "Berjaya memulihkan $count rekod"
        AppLanguage.ZH_CN -> "已恢复 ${count} 笔记录"
        AppLanguage.FR -> "$count entrées restaurées"
        AppLanguage.DE -> "$count Einträge wiederhergestellt"
        AppLanguage.PT_BR -> "$count registros restaurados"
        else -> "Berhasil memulihkan $count catatan"
    }

    fun snackBackupInvalid(reason: String?): String = when (language) {
        AppLanguage.EN -> "Invalid backup file: ${reason ?: "wrong format"}"
        AppLanguage.MS -> "Fail sandaran tidak sah: ${reason ?: "format salah"}"
        AppLanguage.ZH_CN -> "备份文件无效：${reason ?: "格式错误"}"
        AppLanguage.FR -> "Fichier de sauvegarde invalide : ${reason ?: "format incorrect"}"
        AppLanguage.DE -> "Ungültige Backup-Datei: ${reason ?: "falsches Format"}"
        AppLanguage.PT_BR -> "Arquivo de backup inválido: ${reason ?: "formato incorreto"}"
        else -> "File backup tidak valid: ${reason ?: "format salah"}"
    }

    fun snackCsvExported(count: Int): String = when (language) {
        AppLanguage.EN -> "CSV report exported ($count records)"
        AppLanguage.MS -> "Laporan CSV dieksport ($count rekod)"
        AppLanguage.ZH_CN -> "CSV 报表已导出（${count}笔记录）"
        AppLanguage.FR -> "Rapport CSV exporté ($count entrées)"
        AppLanguage.DE -> "CSV-Bericht exportiert ($count Einträge)"
        AppLanguage.PT_BR -> "Relatório CSV exportado ($count registros)"
        else -> "Laporan CSV diekspor ($count catatan)"
    }

    fun snackCsvExportFailed(reason: String?): String = when (language) {
        AppLanguage.EN -> "CSV export failed: ${reason ?: "I/O error"}"
        AppLanguage.MS -> "Eksport CSV gagal: ${reason ?: "ralat I/O"}"
        AppLanguage.ZH_CN -> "CSV 导出失败：${reason ?: "读写错误"}"
        AppLanguage.FR -> "Échec de l'export CSV : ${reason ?: "erreur d'E/S"}"
        AppLanguage.DE -> "CSV-Export fehlgeschlagen: ${reason ?: "E/A-Fehler"}"
        AppLanguage.PT_BR -> "Falha ao exportar CSV: ${reason ?: "erro de E/S"}"
        else -> "Gagal ekspor CSV: ${reason ?: "kesalahan I/O"}"
    }

    fun shareSummaryText(
        type: DebtType,
        code: String,
        personName: String,
        amountFormatted: String,
        paidFormatted: String,
        remainingFormatted: String,
        isSettled: Boolean,
        dueDateFormatted: String?,
        description: String
    ): String = when (language) {
        AppLanguage.EN -> buildString {
            append("${typeWord(type)} Summary ($code)\n")
            append("Name: $personName\n")
            append("Amount: $amountFormatted\n")
            append("Paid: $paidFormatted\n")
            append("Remaining: $remainingFormatted\n")
            append("Status: ${if (isSettled) "Settled" else "Unpaid"}")
            if (dueDateFormatted != null) append("\nDue date: $dueDateFormatted")
            if (description.isNotBlank()) append("\nNote: $description")
        }
        AppLanguage.MS -> buildString {
            append("Ringkasan ${typeWord(type)} ($code)\n")
            append("Nama: $personName\n")
            append("Jumlah: $amountFormatted\n")
            append("Dibayar: $paidFormatted\n")
            append("Baki: $remainingFormatted\n")
            append("Status: ${if (isSettled) "Selesai" else "Belum Selesai"}")
            if (dueDateFormatted != null) append("\nTarikh tamat tempoh: $dueDateFormatted")
            if (description.isNotBlank()) append("\nCatatan: $description")
        }
        AppLanguage.ZH_CN -> buildString {
            append("${typeWord(type)}摘要 ($code)\n")
            append("姓名：$personName\n")
            append("金额：$amountFormatted\n")
            append("已还：$paidFormatted\n")
            append("剩余：$remainingFormatted\n")
            append("状态：${if (isSettled) "已结清" else "未结清"}")
            if (dueDateFormatted != null) append("\n到期日：$dueDateFormatted")
            if (description.isNotBlank()) append("\n备注：$description")
        }
        AppLanguage.FR -> buildString {
            append("Résumé ${typeWord(type)} ($code)\n")
            append("Nom : $personName\n")
            append("Montant : $amountFormatted\n")
            append("Payé : $paidFormatted\n")
            append("Reste : $remainingFormatted\n")
            append("Statut : ${if (isSettled) "Soldé" else "Non soldé"}")
            if (dueDateFormatted != null) append("\nÉchéance : $dueDateFormatted")
            if (description.isNotBlank()) append("\nNote : $description")
        }
        AppLanguage.DE -> buildString {
            append("${typeWord(type)} Übersicht ($code)\n")
            append("Name: $personName\n")
            append("Betrag: $amountFormatted\n")
            append("Bezahlt: $paidFormatted\n")
            append("Offen: $remainingFormatted\n")
            append("Status: ${if (isSettled) "Beglichen" else "Offen"}")
            if (dueDateFormatted != null) append("\nFällig am: $dueDateFormatted")
            if (description.isNotBlank()) append("\nNotiz: $description")
        }
        AppLanguage.PT_BR -> buildString {
            append("Resumo de ${typeWord(type)} ($code)\n")
            append("Nome: $personName\n")
            append("Valor: $amountFormatted\n")
            append("Pago: $paidFormatted\n")
            append("Restante: $remainingFormatted\n")
            append("Status: ${if (isSettled) "Quitado" else "Em aberto"}")
            if (dueDateFormatted != null) append("\nVencimento: $dueDateFormatted")
            if (description.isNotBlank()) append("\nNota: $description")
        }
        else -> buildString {
            append("Ringkasan ${typeWord(type)} ($code)\n")
            append("Nama: $personName\n")
            append("Jumlah: $amountFormatted\n")
            append("Dibayar: $paidFormatted\n")
            append("Sisa: $remainingFormatted\n")
            append("Status: ${if (isSettled) "Lunas" else "Belum Lunas"}")
            if (dueDateFormatted != null) append("\nJatuh tempo: $dueDateFormatted")
            if (description.isNotBlank()) append("\nCatatan: $description")
        }
    }
}

val IndonesianStrings = AppStrings(
    language = AppLanguage.ID,
    dateLocale = Locale("in", "ID"),
    appTitle = "Catat Hutang Piutang",
    debtWord = "Hutang",
    receivableWord = "Piutang",
    back = "Kembali",
    cancel = "Batal",
    close = "Tutup",
    save = "Simpan",
    choose = "Pilih",
    delete = "Hapus",
    edit = "Ubah",
    undo = "Urungkan",
    loadingLabel = "Memuat data...",
    settled = "Lunas",
    active = "Aktif",
    overdue = "Terlambat",
    dueSoon = "Segera",
    all = "Semua",
    navHome = "Beranda",
    navLedger = "Catatan",
    navSettings = "Pengaturan",
    homeTitle = "Beranda",
    homeNoActiveSummary = "Tidak ada tanggungan aktif",
    homeRecordCta = "Catat",
    homeNetPositionLabel = "Selisih bersih",
    homeNetEmptyStatus = "Semua catatan bersih, belum ada tanggungan aktif",
    homeNetPositiveStatus = "Piutang lebih besar dari hutang aktif",
    homeNetNegativeStatus = "Hutang lebih besar dari piutang aktif",
    homeNetBalancedStatus = "Hutang dan piutang aktif seimbang",
    homeUpcomingTitle = "Jatuh tempo terdekat",
    homeSeeAll = "Urutkan tempo",
    homeRecentTitle = "Catatan terbaru",
    homeOpenLedger = "Buka catatan",
    homeEmptyTitle = "Belum ada catatan",
    homeEmptySubtitle = "Catat hutang atau piutang pertama untuk mulai memantau saldo dan jatuh tempo.",
    homeAddDebt = "Catat Hutang",
    homeAddReceivable = "Catat Piutang",
    ledgerTitle = "Catatan",
    ledgerAddNew = "Baru",
    ledgerSearchOpen = "Cari catatan",
    ledgerSearchClose = "Tutup pencarian",
    ledgerSortAction = "Urutkan catatan",
    ledgerSearchPlaceholder = "Cari nama orang, deskripsi, atau kode...",
    ledgerClearSearch = "Hapus pencarian",
    ledgerEmptyNoContacts = "Belum ada kontak tercatat",
    ledgerEmptyNoDebt = "Belum ada hutang aktif",
    ledgerEmptyNoReceivable = "Belum ada piutang aktif",
    ledgerEmptyNoActive = "Belum ada catatan aktif",
    ledgerEmptyFilteredTitle = "Tidak ada catatan yang cocok",
    ledgerEmptyFilteredSubtitle = "Coba ubah kata kunci pencarian atau pilih filter Semua.",
    ledgerEmptyDefaultTitle = "Belum ada catatan tersimpan",
    ledgerEmptyDefaultSubtitle = "Ketuk tombol + di kanan bawah untuk mencatat hutang atau piutang.",
    ledgerResetFilter = "Reset filter",
    ledgerNewRecordCta = "Catat baru",
    ledgerSortSheetTitle = "Urutkan catatan",
    ledgerDeleteTitle = "Hapus catatan?",
    ledgerViewToggleDesc = "Ubah mode tampilan",
    ledgerAllSettledStatus = "Lunas",
    ledgerStatusAllRecords = "Status semua catatan",
    metricAmount = "Jumlah",
    metricPaid = "Dibayar",
    metricRemaining = "Sisa",
    cardTotalSettled = "Total lunas",
    cardRemainingDebt = "Sisa hutang",
    cardRemainingReceivable = "Sisa piutang",
    cardAddInstallment = "Tambah cicilan",
    cardMarkUnsettled = "Tandai belum lunas",
    cardMarkSettled = "Tandai lunas",
    cardEditRecord = "Ubah catatan",
    cardHasProofDesc = "Ada foto bukti",
    cardCloseImageDesc = "Tutup gambar",
    personDetailTitle = "Rekap Kontak",
    personNotFoundTitle = "Data kontak tidak ditemukan",
    personNotFoundSubtitle = "Semua catatan untuk orang ini mungkin sudah dihapus.",
    personRecordsListPrefix = "Daftar catatan",
    detailTitleFallback = "Detail Catatan",
    detailNotFoundTitle = "Catatan tidak ditemukan",
    detailNotFoundSubtitle = "Catatan ini mungkin sudah dihapus.",
    detailShareSummary = "Bagikan ringkasan",
    detailShareChooser = "Bagikan ringkasan",
    detailContactDialDesc = "Hubungi nomor kontak",
    detailRecordOptions = "Opsi catatan",
    detailDeleteRecord = "Hapus catatan",
    detailAddPaymentFab = "Catat Bayar",
    detailProgressLabel = "Progres pelunasan",
    detailProofTitle = "Foto bukti catatan",
    detailProofSubtitle = "Ketuk untuk melihat ukuran penuh",
    detailPaymentHistoryTitle = "Riwayat pembayaran",
    detailNoPaymentsTitle = "Belum ada pembayaran tercatat",
    detailNoPaymentsSubtitle = "Tekan tombol Catat Bayar di bawah untuk menambah cicilan atau pelunasan.",
    detailDeletePaymentTitle = "Hapus pembayaran?",
    detailPaymentOptions = "Opsi pembayaran",
    detailEditPayment = "Ubah pembayaran",
    detailViewProof = "Lihat bukti",
    detailPaymentSheetNew = "Catat pembayaran",
    detailPaymentSheetEdit = "Ubah pembayaran",
    detailPaymentDateLabel = "Tanggal pembayaran",
    detailPaymentDatePickDesc = "Pilih tanggal bayar",
    detailPaymentMethodLabel = "Metode / akun",
    detailPaymentMethodPlaceholder = "Contoh: Seabank, BCA, GoPay",
    detailPaymentNoteLabel = "Catatan (opsional)",
    detailAttachProof = "Lampirkan bukti",
    detailChangeProof = "Ganti foto bukti",
    detailRemoveProof = "Hapus foto bukti",
    detailPaymentAmountError = "Masukkan nominal pembayaran lebih dari 0",
    detailSavePayment = "Simpan Pembayaran",
    defaultPaymentMethod = "Tunai",
    quickPaymentMethods = listOf("Tunai", "Transfer", "E-Wallet", "QRIS"),
    formTitleCreate = "Catatan Baru",
    formLenderLabel = "Nama Pemberi Pinjaman",
    formBorrowerLabel = "Nama Peminjam",
    formSaveChanges = "Simpan Perubahan",
    formSaveDebt = "Simpan Hutang",
    formSaveReceivable = "Simpan Piutang",
    formAmountDebtLabel = "Nominal hutang",
    formAmountReceivableLabel = "Nominal piutang",
    formPartySectionTitle = "Pihak & keterangan",
    formNamePlaceholder = "Masukkan nama lengkap atau panggilan",
    formNameRequiredError = "Nama wajib diisi",
    formAmountPositiveError = "Nominal harus lebih dari 0",
    formSuggestionsLabel = "Orang yang pernah dicatat",
    formPhoneLabel = "Nomor Telepon / WhatsApp (Opsional)",
    formPhonePlaceholder = "Contoh: 081234567890",
    formDescLabel = "Deskripsi (Opsional)",
    formDescPlaceholder = "Keperluan atau keterangan tambahan",
    formScheduleSectionTitle = "Jadwal & bukti",
    formLoanDateLabel = "Tanggal Pinjam",
    formDueDateLabel = "Jatuh Tempo",
    formDueDatePlaceholder = "Opsional",
    formClearDateDesc = "Hapus tanggal",
    formReminderTitle = "Pengingat jatuh tempo",
    formReminderNeedDueDate = "Pilih tanggal jatuh tempo dulu untuk mengaktifkan",
    formProofOptionalTitle = "Foto Bukti (Opsional)",
    formProofAttachedTitle = "Foto bukti terlampir",
    formProofPickHint = "Ketuk untuk pilih gambar dari galeri",
    formProofReplaceHint = "Ketuk untuk mengganti foto",
    formOptionalDetailsLabel = "Detail opsional (kontak, deskripsi, foto)",
    formDiscardTitle = "Batalkan perubahan?",
    formDiscardBody = "Data yang sudah diisi belum disimpan.",
    formDiscardConfirm = "Keluar",
    formKeepEditing = "Lanjut isi",
    settingsTitle = "Pengaturan",
    settingsSectionAppearance = "Tampilan & preferensi",
    settingsThemeTitle = "Tema tampilan",
    settingsLanguageTitle = "Bahasa",
    settingsCurrencyTitle = "Mata uang",
    settingsAutoCompleteTitle = "Selesai otomatis",
    settingsAutoCompleteSubtitle = "Tandai lunas saat total cicilan mencapai nominal penuh",
    settingsReminderTimeTitle = "Jam pengingat jatuh tempo",
    settingsSectionSecurity = "Keamanan",
    settingsPinTitle = "PIN aplikasi",
    settingsPinActive = "Aktif (4 digit)",
    settingsPinInactive = "Tidak aktif",
    settingsBiometricTitle = "Kunci sidik jari",
    settingsBiometricNeedPin = "Aktifkan PIN aplikasi terlebih dahulu",
    settingsBiometricUnavailable = "Perangkat tidak mendukung sensor biometrik",
    settingsBiometricNotEnrolled = "Belum ada sidik jari terdaftar di pengaturan perangkat",
    settingsBiometricActiveSubtitle = "Aktif sebagai pendamping PIN saat membuka aplikasi",
    settingsBiometricInactiveSubtitle = "Gunakan sidik jari untuk membuka aplikasi tanpa mengetik PIN",
    settingsSectionBackup = "Backup & ekspor data",
    settingsExportJsonTitle = "Ekspor backup (JSON)",
    settingsExportJsonSubtitle = "Simpan seluruh catatan dan cicilan untuk cadangan",
    settingsImportJsonTitle = "Pulihkan backup (JSON)",
    settingsImportJsonSubtitle = "Impor ulang data dari file backup JSON",
    settingsExportCsvTitle = "Ekspor laporan (CSV)",
    settingsExportCsvSubtitle = "Format tabel untuk Excel atau Google Sheets",
    settingsSectionHelpAbout = "Bantuan & tentang aplikasi",
    settingsTourTitle = "Tur cara pakai",
    settingsTourSubtitle = "Lihat panduan singkat cara mencatat, ganti tampilan per orang, serta atur pengingat dan backup",
    settingsAboutSubtitle = "Data tersimpan lokal di perangkat, bisa dipakai offline.",
    settingsThemeDialogTitle = "Pilih tema",
    settingsLanguageDialogTitle = "Pilih bahasa",
    settingsCurrencyDialogTitle = "Pilih mata uang",
    settingsReminderDialogTitle = "Jam pengingat jatuh tempo",
    settingsPinDialogTitle = "PIN aplikasi aktif",
    settingsPinDialogBody = "Pilih apakah ingin mengubah PIN 4 digit atau menonaktifkannya.",
    settingsPinChange = "Ubah PIN",
    settingsPinDisable = "Nonaktifkan",
    settingsImportDialogTitle = "Pulihkan data backup?",
    settingsImportDialogBody = "Data hutang dan piutang yang ada di aplikasi saat ini akan diganti dengan isi file backup JSON.",
    settingsImportConfirm = "Pulihkan",
    pinUnlockTitle = "Masukkan PIN",
    pinUnlockWithBioSubtitle = "Masukkan PIN atau gunakan sidik jari",
    pinUnlockPinOnlySubtitle = "Buka kunci aplikasi Catat Hutang",
    pinWrongError = "PIN salah, coba lagi",
    pinCreateTitle = "Buat PIN Baru",
    pinCreateSubtitle = "Masukkan 4 digit angka PIN",
    pinConfirmTitle = "Konfirmasi PIN",
    pinConfirmSubtitle = "Masukkan ulang 4 digit PIN yang sama",
    pinMismatchError = "PIN tidak cocok, ulangi dari awal",
    pinUsePinButton = "Gunakan PIN",
    pinBioPromptTitle = "Buka Catat Hutang",
    pinBioPromptSubtitle = "Tempelkan sidik jari untuk membuka aplikasi",
    pinBioEnableTitle = "Aktifkan kunci sidik jari",
    pinBioEnableSubtitle = "Verifikasi sidik jari untuk mengaktifkan fitur ini",
    pinBioButtonDesc = "Buka dengan sidik jari",
    pinDeleteDigitDesc = "Hapus digit",
    tourSkip = "Lewati",
    tourPrevious = "Kembali",
    tourNext = "Lanjut",
    tourFinish = "Selesai",
    tourStep1Title = "Catat cepat dari sini",
    tourStep1Body = "Gunakan tombol Catat Hutang atau Catat Piutang di sini kapan saja untuk menambah catatan baru beserta jatuh tempo.",
    tourStep2Title = "Saring cepat dari ringkasan",
    tourStep2Body = "Ketuk kotak Piutang atau Hutang di sini untuk langsung melihat daftar sesuai jenisnya.",
    tourStep3Title = "Buka tab Catatan",
    tourStep3Body = "Semua hutang dan piutang tersimpan di tab ini. Ketuk tab Catatan atau Lanjut untuk membukanya.",
    tourStep4Title = "Tampilan Per Orang atau Transaksi",
    tourStep4Body = "Ganti tampilan ke Per Orang agar transaksi orang yang sama bergabung dalam satu kartu, atau ke daftar transaksi satuan.",
    tourStep5Title = "Pengingat, PIN & backup",
    tourStep5Body = "Di tab Pengaturan, atur bahasa, tema, jam pengingat, kunci PIN atau sidik jari, backup JSON/CSV, dan ulangi tur ini.",
    snackAdded = "Catatan berhasil ditambahkan",
    snackUpdated = "Perubahan catatan disimpan",
    snackDeleted = "Catatan dihapus",
    snackMarkedSettled = "Ditandai lunas",
    snackMarkedUnsettled = "Status dibuka kembali",
    snackPaymentSettled = "Pembayaran dicatat, catatan kini lunas",
    snackPaymentAdded = "Pembayaran dicatat",
    snackPaymentUpdated = "Pembayaran diperbarui",
    snackPaymentDeleted = "Pembayaran dihapus",
    snackPinEnabled = "PIN aplikasi aktif",
    snackPinDisabled = "PIN aplikasi dinonaktifkan",
    snackBioEnabled = "Kunci sidik jari diaktifkan",
    snackBioDisabled = "Kunci sidik jari dinonaktifkan",
    snackLanguageChanged = "Bahasa diubah ke Bahasa Indonesia"
)

val EnglishStrings = AppStrings(
    language = AppLanguage.EN,
    dateLocale = Locale.US,
    appTitle = "Debt & Receivable Ledger",
    debtWord = "Debt",
    receivableWord = "Receivable",
    back = "Back",
    cancel = "Cancel",
    close = "Close",
    save = "Save",
    choose = "Select",
    delete = "Delete",
    edit = "Edit",
    undo = "Undo",
    loadingLabel = "Loading...",
    settled = "Settled",
    active = "Active",
    overdue = "Overdue",
    dueSoon = "Due soon",
    all = "All",
    navHome = "Home",
    navLedger = "Ledger",
    navSettings = "Settings",
    homeTitle = "Home",
    homeNoActiveSummary = "No active balances",
    homeRecordCta = "Add",
    homeNetPositionLabel = "Net balance",
    homeNetEmptyStatus = "All clear, no active debts or receivables",
    homeNetPositiveStatus = "Receivables exceed active debts",
    homeNetNegativeStatus = "Debts exceed active receivables",
    homeNetBalancedStatus = "Active debts and receivables are balanced",
    homeUpcomingTitle = "Upcoming due dates",
    homeSeeAll = "By due date",
    homeRecentTitle = "Recent records",
    homeOpenLedger = "Open ledger",
    homeEmptyTitle = "No records yet",
    homeEmptySubtitle = "Add your first debt or receivable to start tracking balances and due dates.",
    homeAddDebt = "Add Debt",
    homeAddReceivable = "Add Receivable",
    ledgerTitle = "Ledger",
    ledgerAddNew = "New",
    ledgerSearchOpen = "Search records",
    ledgerSearchClose = "Close search",
    ledgerSortAction = "Sort records",
    ledgerSearchPlaceholder = "Search person, description, or code...",
    ledgerClearSearch = "Clear search",
    ledgerEmptyNoContacts = "No contacts recorded yet",
    ledgerEmptyNoDebt = "No active debts",
    ledgerEmptyNoReceivable = "No active receivables",
    ledgerEmptyNoActive = "No active records",
    ledgerEmptyFilteredTitle = "No matching records",
    ledgerEmptyFilteredSubtitle = "Try changing your search keyword or switch the filter to All.",
    ledgerEmptyDefaultTitle = "No saved records yet",
    ledgerEmptyDefaultSubtitle = "Tap the + button at the bottom right to record a debt or receivable.",
    ledgerResetFilter = "Reset filters",
    ledgerNewRecordCta = "Add record",
    ledgerSortSheetTitle = "Sort records",
    ledgerDeleteTitle = "Delete record?",
    ledgerViewToggleDesc = "Switch view mode",
    ledgerAllSettledStatus = "Settled",
    ledgerStatusAllRecords = "Overall status",
    metricAmount = "Amount",
    metricPaid = "Paid",
    metricRemaining = "Remaining",
    cardTotalSettled = "Settled total",
    cardRemainingDebt = "Remaining debt",
    cardRemainingReceivable = "Remaining receivable",
    cardAddInstallment = "Add installment",
    cardMarkUnsettled = "Mark as unpaid",
    cardMarkSettled = "Mark as settled",
    cardEditRecord = "Edit record",
    cardHasProofDesc = "Has proof image",
    cardCloseImageDesc = "Close image",
    personDetailTitle = "Contact Summary",
    personNotFoundTitle = "Contact not found",
    personNotFoundSubtitle = "All records for this person may have been deleted.",
    personRecordsListPrefix = "Records",
    detailTitleFallback = "Record Detail",
    detailNotFoundTitle = "Record not found",
    detailNotFoundSubtitle = "This record may have been deleted.",
    detailShareSummary = "Share summary",
    detailShareChooser = "Share summary",
    detailContactDialDesc = "Call this number",
    detailRecordOptions = "Record options",
    detailDeleteRecord = "Delete record",
    detailAddPaymentFab = "Log Payment",
    detailProgressLabel = "Repayment progress",
    detailProofTitle = "Record proof image",
    detailProofSubtitle = "Tap to view full size",
    detailPaymentHistoryTitle = "Payment history",
    detailNoPaymentsTitle = "No payments logged yet",
    detailNoPaymentsSubtitle = "Tap Log Payment below to record an installment or full settlement.",
    detailDeletePaymentTitle = "Delete payment?",
    detailPaymentOptions = "Payment options",
    detailEditPayment = "Edit payment",
    detailViewProof = "View proof",
    detailPaymentSheetNew = "Log payment",
    detailPaymentSheetEdit = "Edit payment",
    detailPaymentDateLabel = "Payment date",
    detailPaymentDatePickDesc = "Pick payment date",
    detailPaymentMethodLabel = "Method / account",
    detailPaymentMethodPlaceholder = "e.g., Bank Transfer, Cash",
    detailPaymentNoteLabel = "Note (optional)",
    detailAttachProof = "Attach proof",
    detailChangeProof = "Replace proof image",
    detailRemoveProof = "Remove proof image",
    detailPaymentAmountError = "Enter a payment amount greater than 0",
    detailSavePayment = "Save Payment",
    defaultPaymentMethod = "Cash",
    quickPaymentMethods = listOf("Cash", "Transfer", "E-Wallet", "QRIS"),
    formTitleCreate = "New Entry",
    formLenderLabel = "Lender Name",
    formBorrowerLabel = "Borrower Name",
    formSaveChanges = "Save Changes",
    formSaveDebt = "Save Debt",
    formSaveReceivable = "Save Receivable",
    formAmountDebtLabel = "Debt amount",
    formAmountReceivableLabel = "Receivable amount",
    formPartySectionTitle = "Person & notes",
    formNamePlaceholder = "Enter full name or nickname",
    formNameRequiredError = "Name is required",
    formAmountPositiveError = "Amount must be greater than 0",
    formSuggestionsLabel = "Previously recorded contacts",
    formPhoneLabel = "Phone / WhatsApp Number (Optional)",
    formPhonePlaceholder = "Example: +6281234567890",
    formDescLabel = "Description (Optional)",
    formDescPlaceholder = "Purpose or extra notes",
    formScheduleSectionTitle = "Schedule & proof",
    formLoanDateLabel = "Transaction Date",
    formDueDateLabel = "Due Date",
    formDueDatePlaceholder = "Optional",
    formClearDateDesc = "Clear date",
    formReminderTitle = "Due date reminder",
    formReminderNeedDueDate = "Select a due date first to enable notifications",
    formProofOptionalTitle = "Proof Photo (Optional)",
    formProofAttachedTitle = "Proof photo attached",
    formProofPickHint = "Tap to pick an image from gallery",
    formProofReplaceHint = "Tap to replace photo",
    formOptionalDetailsLabel = "Optional details (contact, note, photo)",
    formDiscardTitle = "Discard changes?",
    formDiscardBody = "Your unsaved entries will be lost.",
    formDiscardConfirm = "Discard",
    formKeepEditing = "Keep editing",
    settingsTitle = "Settings",
    settingsSectionAppearance = "Appearance & preferences",
    settingsThemeTitle = "Theme",
    settingsLanguageTitle = "Language",
    settingsCurrencyTitle = "Currency",
    settingsAutoCompleteTitle = "Auto-complete on full payment",
    settingsAutoCompleteSubtitle = "Automatically mark settled when installments reach full amount",
    settingsReminderTimeTitle = "Due reminder time",
    settingsSectionSecurity = "Security",
    settingsPinTitle = "App PIN",
    settingsPinActive = "Enabled (4 digits)",
    settingsPinInactive = "Off",
    settingsBiometricTitle = "Fingerprint lock",
    settingsBiometricNeedPin = "Enable App PIN first",
    settingsBiometricUnavailable = "Device does not support biometric sensors",
    settingsBiometricNotEnrolled = "No fingerprint enrolled in device settings",
    settingsBiometricActiveSubtitle = "Active alongside PIN when opening the app",
    settingsBiometricInactiveSubtitle = "Use your fingerprint to unlock without typing PIN",
    settingsSectionBackup = "Backup & export",
    settingsExportJsonTitle = "Export backup (JSON)",
    settingsExportJsonSubtitle = "Save all records and payments as a backup file",
    settingsImportJsonTitle = "Restore backup (JSON)",
    settingsImportJsonSubtitle = "Import saved data from a JSON backup file",
    settingsExportCsvTitle = "Export report (CSV)",
    settingsExportCsvSubtitle = "Spreadsheet format for Excel or Google Sheets",
    settingsSectionHelpAbout = "Help & about",
    settingsTourTitle = "App walkthrough",
    settingsTourSubtitle = "Replay the quick guide on adding records, per-person view, reminders, and backups",
    settingsAboutSubtitle = "Stored locally on your device for offline use.",
    settingsThemeDialogTitle = "Choose theme",
    settingsLanguageDialogTitle = "Choose language",
    settingsCurrencyDialogTitle = "Choose currency",
    settingsReminderDialogTitle = "Due reminder time",
    settingsPinDialogTitle = "App PIN is enabled",
    settingsPinDialogBody = "Choose whether to change your 4-digit PIN or turn it off.",
    settingsPinChange = "Change PIN",
    settingsPinDisable = "Turn off",
    settingsImportDialogTitle = "Restore backup data?",
    settingsImportDialogBody = "Current debt and receivable records in this app will be replaced by the JSON backup file.",
    settingsImportConfirm = "Restore",
    pinUnlockTitle = "Enter PIN",
    pinUnlockWithBioSubtitle = "Enter PIN or use your fingerprint",
    pinUnlockPinOnlySubtitle = "Unlock Debt & Receivable Ledger",
    pinWrongError = "Incorrect PIN, try again",
    pinCreateTitle = "Create New PIN",
    pinCreateSubtitle = "Enter a 4-digit PIN",
    pinConfirmTitle = "Confirm PIN",
    pinConfirmSubtitle = "Re-enter the same 4-digit PIN",
    pinMismatchError = "PINs do not match, start over",
    pinUsePinButton = "Use PIN",
    pinBioPromptTitle = "Unlock Ledger",
    pinBioPromptSubtitle = "Touch the fingerprint sensor to unlock",
    pinBioEnableTitle = "Enable fingerprint lock",
    pinBioEnableSubtitle = "Verify your fingerprint to turn this on",
    pinBioButtonDesc = "Unlock with fingerprint",
    pinDeleteDigitDesc = "Delete digit",
    tourSkip = "Skip",
    tourPrevious = "Back",
    tourNext = "Next",
    tourFinish = "Done",
    tourStep1Title = "Add a new record here",
    tourStep1Body = "Use Add Debt or Add Receivable here anytime to record a new entry with a due date and reminder.",
    tourStep2Title = "Quick filter from summary",
    tourStep2Body = "Tap Receivable or Debt here to jump straight into the filtered list.",
    tourStep3Title = "Open the Ledger tab",
    tourStep3Body = "All debts and receivables live here. Tap the Ledger tab or Next to open it.",
    tourStep4Title = "Switch By Person or Transactions",
    tourStep4Body = "Toggle between By Person, which groups records for the same person into one card, and the individual transaction list.",
    tourStep5Title = "Reminders, PIN & backups",
    tourStep5Body = "In Settings, adjust language, theme, reminder time, PIN or fingerprint lock, JSON/CSV backups, or replay this tour.",
    snackAdded = "Record added",
    snackUpdated = "Changes saved",
    snackDeleted = "Record deleted",
    snackMarkedSettled = "Marked as settled",
    snackMarkedUnsettled = "Reopened record",
    snackPaymentSettled = "Payment logged, record is now settled",
    snackPaymentAdded = "Payment logged",
    snackPaymentUpdated = "Payment updated",
    snackPaymentDeleted = "Payment deleted",
    snackPinEnabled = "App PIN enabled",
    snackPinDisabled = "App PIN disabled",
    snackBioEnabled = "Fingerprint lock enabled",
    snackBioDisabled = "Fingerprint lock disabled",
    snackLanguageChanged = "Language changed to English"
)

fun resolveAppStrings(
    language: AppLanguage,
    systemLanguageCode: String = Locale.getDefault().language
): AppStrings = when (language) {
    AppLanguage.ID -> IndonesianStrings
    AppLanguage.EN -> EnglishStrings
    AppLanguage.MS -> MalayStrings
    AppLanguage.ZH_CN -> ChineseSimplifiedStrings
    AppLanguage.FR -> FrenchStrings
    AppLanguage.DE -> GermanStrings
    AppLanguage.PT_BR -> PortugueseBrazilStrings
    AppLanguage.SYSTEM -> {
        val code = systemLanguageCode.lowercase(Locale.ROOT)
        when {
            code.startsWith("en") -> EnglishStrings
            code.startsWith("ms") -> MalayStrings
            code.startsWith("zh") -> ChineseSimplifiedStrings
            code.startsWith("fr") -> FrenchStrings
            code.startsWith("de") -> GermanStrings
            code.startsWith("pt") -> PortugueseBrazilStrings
            else -> IndonesianStrings
        }
    }
}

val LocalAppStrings = staticCompositionLocalOf { IndonesianStrings }
