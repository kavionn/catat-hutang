package id.catat.hutang

import id.catat.hutang.data.local.DebtEntity
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.local.DebtWithPayments
import id.catat.hutang.data.local.PaymentEntity
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.data.preferences.UserPreferencesRepository
import id.catat.hutang.ui.DebtSortOption
import id.catat.hutang.ui.DebtStatusFilter
import id.catat.hutang.ui.DebtViewModel
import id.catat.hutang.ui.LedgerTypeFilter
import id.catat.hutang.ui.LedgerViewMode
import id.catat.hutang.ui.ListFilterState
import id.catat.hutang.ui.i18n.IndonesianStrings
import id.catat.hutang.ui.screens.buildLedgerSummaryText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DebtDomainLogicTest {

    private val dayMs = 86_400_000L
    private val todayStart = 1_766_793_600_000L

    private fun sampleItem(
        id: Long,
        name: String,
        amount: Long,
        paid: Long,
        type: DebtType = DebtType.PIUTANG,
        phone: String = "",
        dueDate: Long? = null,
        settled: Boolean = false,
        updatedAt: Long = todayStart - id * dayMs
    ): DebtWithPayments {
        val payments = if (paid > 0L) {
            listOf(PaymentEntity(id = id * 10, debtId = id, amount = paid, paidAtMillis = todayStart))
        } else {
            emptyList()
        }
        return DebtWithPayments(
            debt = DebtEntity(
                id = id,
                code = "${if (type == DebtType.HUTANG) "H" else "P"}-261227-00$id",
                type = type,
                personName = name,
                phoneNumber = phone,
                amount = amount,
                createdAtMillis = todayStart - id * dayMs,
                dueDateMillis = dueDate,
                isSettled = settled,
                updatedAtMillis = updatedAt
            ),
            payments = payments
        )
    }

    @Test
    fun debtWithPayments_computesRemainingProgressAndOverdue() {
        val active = sampleItem(1, "Andi", 200_000L, 125_000L, dueDate = todayStart - dayMs)
        assertEquals(125_000L, active.totalPaid)
        assertEquals(75_000L, active.remaining)
        assertEquals(0.625f, active.progress, 0.001f)
        assertFalse(active.effectiveSettled)
        assertTrue(active.isOverdue(todayStart))

        val paidFull = sampleItem(2, "Cici", 100_000L, 120_000L, dueDate = todayStart - dayMs)
        assertEquals(0L, paidFull.remaining)
        assertEquals(1f, paidFull.progress, 0.001f)
        assertTrue(paidFull.effectiveSettled)
        assertFalse(paidFull.isOverdue(todayStart))
    }

    @Test
    fun applyFilterAndSort_filtersByTypeQueryStatusAndSorts() {
        val items = listOf(
            sampleItem(1, "Zara", 100_000L, 0L, type = DebtType.HUTANG, dueDate = todayStart + 5 * dayMs),
            sampleItem(2, "Budi", 300_000L, 50_000L, type = DebtType.PIUTANG, dueDate = todayStart - 2 * dayMs),
            sampleItem(3, "Andi", 150_000L, 150_000L, type = DebtType.PIUTANG, settled = true)
        )

        val hutangOnly = DebtViewModel.applyFilterAndSort(
            items = items,
            filter = ListFilterState(typeFilter = LedgerTypeFilter.HUTANG),
            startOfTodayMillis = todayStart
        )
        assertEquals(listOf("Zara"), hutangOnly.map { it.debt.personName })

        val overdueOnly = DebtViewModel.applyFilterAndSort(
            items = items,
            filter = ListFilterState(status = DebtStatusFilter.OVERDUE),
            startOfTodayMillis = todayStart
        )
        assertEquals(listOf("Budi"), overdueOnly.map { it.debt.personName })

        val searchBudi = DebtViewModel.applyFilterAndSort(
            items = items,
            filter = ListFilterState(query = "budi"),
            startOfTodayMillis = todayStart
        )
        assertEquals(listOf("Budi"), searchBudi.map { it.debt.personName })

        val byName = DebtViewModel.applyFilterAndSort(
            items = items,
            filter = ListFilterState(sort = DebtSortOption.NAME_ASC),
            startOfTodayMillis = todayStart
        )
        assertEquals(listOf("Andi", "Budi", "Zara"), byName.map { it.debt.personName })
    }

    @Test
    fun groupByPerson_mergesNormalizedNamesAndComputesPerPersonTotals() {
        val items = listOf(
            sampleItem(
                id = 1,
                name = "Raka  Pratama",
                amount = 500_000L,
                paid = 100_000L,
                type = DebtType.PIUTANG,
                phone = "081234567890",
                dueDate = todayStart - dayMs,
                updatedAt = todayStart - 2 * dayMs
            ),
            sampleItem(
                id = 2,
                name = "raka pratama ",
                amount = 200_000L,
                paid = 0L,
                type = DebtType.HUTANG,
                phone = "",
                dueDate = todayStart + 3 * dayMs,
                updatedAt = todayStart
            ),
            sampleItem(
                id = 3,
                name = "Dina Safitri",
                amount = 300_000L,
                paid = 300_000L,
                type = DebtType.HUTANG,
                settled = true,
                updatedAt = todayStart + dayMs
            )
        )

        val grouped = DebtViewModel.groupByPerson(
            items = items,
            sort = DebtSortOption.NEWEST,
            startOfTodayMillis = todayStart
        )
        assertEquals(2, grouped.size)

        // Active person sorts ahead of fully settled person
        val raka = grouped[0]
        assertEquals("raka pratama", raka.personKey)
        assertEquals("raka pratama", raka.displayName)
        assertEquals("081234567890", raka.phoneNumber)
        assertEquals(400_000L, raka.activePiutangTotal)
        assertEquals(200_000L, raka.activeHutangTotal)
        assertEquals(200_000L, raka.netPosition)
        assertEquals(1, raka.activePiutangCount)
        assertEquals(1, raka.activeHutangCount)
        assertEquals(1, raka.overdueCount)
        assertEquals(2, raka.totalRecords)

        val dina = grouped[1]
        assertEquals("Dina Safitri", dina.displayName)
        assertEquals(0, dina.activeCount)
        assertEquals(0L, dina.netPosition)
    }

    @Test
    fun buildContactSuggestions_deduplicatesAndPreservesPhoneNumber() {
        val items = listOf(
            sampleItem(1, "Budi Santoso", 100_000L, 0L, phone = "0811111111", updatedAt = todayStart - 3 * dayMs),
            sampleItem(2, "budi  santoso", 50_000L, 0L, phone = "", updatedAt = todayStart),
            sampleItem(3, "Siti Rahma", 80_000L, 0L, phone = "0822222222", updatedAt = todayStart - dayMs)
        )

        val suggestions = DebtViewModel.buildContactSuggestions(items)
        assertEquals(2, suggestions.size)
        assertEquals("budi santoso", suggestions[0].personKey)
        assertEquals("0811111111", suggestions[0].phoneNumber)
        assertEquals(2, suggestions[0].recordCount)
        assertEquals("Siti Rahma", suggestions[1].displayName)
    }

    @Test
    fun listFilterState_defaultsToPerPersonGrouping() {
        assertEquals(LedgerViewMode.PEOPLE, ListFilterState().viewMode)
    }

    @Test
    fun pinHash_verifiesMatchingAndRejectsWrongPin() {
        val hash = UserPreferencesRepository.hashPin("4821")
        assertTrue(UserPreferencesRepository.verifyPin("4821", hash))
        assertFalse(UserPreferencesRepository.verifyPin("0000", hash))
    }

    @Test
    fun buildLedgerSummaryText_reflectsSettledAndOverdueFiltersAccurately() {
        val settledItem = sampleItem(1, "Agus", 50_000L, 50_000L, type = DebtType.PIUTANG, settled = true)
        val settledPeople = DebtViewModel.groupByPerson(listOf(settledItem), startOfTodayMillis = todayStart)

        val settledPeopleSummary = buildLedgerSummaryText(
            items = listOf(settledItem),
            people = settledPeople,
            filter = ListFilterState(status = DebtStatusFilter.SETTLED, viewMode = LedgerViewMode.PEOPLE),
            currency = CurrencyOption.IDR,
            strings = IndonesianStrings
        )
        assertEquals("1 orang · 1 lunas", settledPeopleSummary)

        val settledTxSummary = buildLedgerSummaryText(
            items = listOf(settledItem),
            people = settledPeople,
            filter = ListFilterState(status = DebtStatusFilter.SETTLED, viewMode = LedgerViewMode.TRANSACTIONS),
            currency = CurrencyOption.IDR,
            strings = IndonesianStrings
        )
        assertTrue(settledTxSummary.contains("50.000"))
        assertTrue(settledTxSummary.contains("1 lunas"))
        assertFalse(settledTxSummary.contains("Belum ada catatan aktif"))

        val overdueItem = sampleItem(2, "Budi", 120_000L, 20_000L, type = DebtType.HUTANG, dueDate = todayStart - dayMs)
        val overduePeople = DebtViewModel.groupByPerson(listOf(overdueItem), startOfTodayMillis = todayStart)
        val overduePeopleSummary = buildLedgerSummaryText(
            items = listOf(overdueItem),
            people = overduePeople,
            filter = ListFilterState(status = DebtStatusFilter.OVERDUE, viewMode = LedgerViewMode.PEOPLE),
            currency = CurrencyOption.IDR,
            strings = IndonesianStrings
        )
        assertEquals("1 orang · 1 terlambat", overduePeopleSummary)

        val overdueTxSummary = buildLedgerSummaryText(
            items = listOf(overdueItem),
            people = overduePeople,
            filter = ListFilterState(status = DebtStatusFilter.OVERDUE, viewMode = LedgerViewMode.TRANSACTIONS),
            currency = CurrencyOption.IDR,
            strings = IndonesianStrings
        )
        assertTrue(overdueTxSummary.contains("100.000"))
        assertTrue(overdueTxSummary.contains("1 terlambat"))
    }

    @Test
    fun buildHomeSummary_deduplicatesUpcomingFromRecentAndPreservesHasAnyRecords() {
        val empty = DebtViewModel.buildHomeSummary(emptyList(), startOfTodayMillis = todayStart)
        assertFalse(empty.hasAnyRecords)
        assertTrue(empty.upcomingItems.isEmpty())
        assertTrue(empty.recentItems.isEmpty())

        val upcomingOnly = sampleItem(
            id = 10,
            name = "Dimas",
            amount = 800_000L,
            paid = 0L,
            type = DebtType.HUTANG,
            dueDate = todayStart + 2 * dayMs,
            updatedAt = todayStart
        )
        val onlyUpcomingSummary = DebtViewModel.buildHomeSummary(
            items = listOf(upcomingOnly),
            startOfTodayMillis = todayStart
        )
        assertTrue(onlyUpcomingSummary.hasAnyRecords)
        assertEquals(listOf(10L), onlyUpcomingSummary.upcomingItems.map { it.debt.id })
        assertTrue(
            "Record already listed in upcomingItems must not duplicate in recentItems",
            onlyUpcomingSummary.recentItems.isEmpty()
        )

        val overdueItem = sampleItem(
            id = 11,
            name = "Rina",
            amount = 300_000L,
            paid = 50_000L,
            type = DebtType.HUTANG,
            dueDate = todayStart - dayMs,
            updatedAt = todayStart + 1_000L
        )
        val normalRecent = sampleItem(
            id = 12,
            name = "Agus",
            amount = 50_000L,
            paid = 0L,
            type = DebtType.PIUTANG,
            dueDate = null,
            updatedAt = todayStart - dayMs
        )
        val mixed = DebtViewModel.buildHomeSummary(
            items = listOf(upcomingOnly, overdueItem, normalRecent),
            startOfTodayMillis = todayStart
        )
        assertTrue(mixed.hasAnyRecords)
        assertEquals(1, mixed.overdueCount)
        assertEquals(listOf(11L, 10L), mixed.upcomingItems.map { it.debt.id })
        assertEquals(listOf(12L), mixed.recentItems.map { it.debt.id })
        assertEquals(50_000L, mixed.activePiutangTotal)
        assertEquals(1_050_000L, mixed.activeHutangTotal)
        assertEquals(-1_000_000L, mixed.netPosition)
    }
}
