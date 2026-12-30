package id.catat.hutang

import id.catat.hutang.data.backup.BackupSerializer
import id.catat.hutang.data.local.DebtEntity
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.local.DebtWithPayments
import id.catat.hutang.data.local.PaymentEntity
import id.catat.hutang.data.preferences.CurrencyOption
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSerializerTest {

    @Test
    fun jsonRoundTrip_preservesDebtsAndInstallments() {
        val sample = listOf(
            DebtWithPayments(
                debt = DebtEntity(
                    id = 10L,
                    code = "P-261227-001",
                    type = DebtType.PIUTANG,
                    personName = "Budi",
                    phoneNumber = "081200001111",
                    amount = 200_000L,
                    description = "Talangan ongkos",
                    createdAtMillis = 1_766_800_000_000L,
                    dueDateMillis = 1_767_400_000_000L,
                    reminderEnabled = true,
                    isSettled = false
                ),
                payments = listOf(
                    PaymentEntity(
                        id = 1L,
                        debtId = 10L,
                        amount = 75_000L,
                        paidAtMillis = 1_766_900_000_000L,
                        paymentMethod = "Transfer Bank",
                        note = "Cicilan pertama"
                    )
                )
            )
        )

        val json = BackupSerializer.toJson(sample, exportedAtMillis = 1_766_950_000_000L)
        val (restoredDebts, restoredPayments) = BackupSerializer.fromJson(json)

        assertEquals(1, restoredDebts.size)
        assertEquals(1, restoredPayments.size)
        assertEquals("Budi", restoredDebts.first().personName)
        assertEquals(DebtType.PIUTANG, restoredDebts.first().type)
        assertEquals(200_000L, restoredDebts.first().amount)
        assertEquals(10L, restoredPayments.first().debtId)
        assertEquals(75_000L, restoredPayments.first().amount)
        assertEquals("Transfer Bank", restoredPayments.first().paymentMethod)
    }

    @Test
    fun csvExport_escapesCommasAndQuotesProperly() {
        val sample = listOf(
            DebtWithPayments(
                debt = DebtEntity(
                    id = 1L,
                    code = "H-261227-001",
                    type = DebtType.HUTANG,
                    personName = "Toko \"Maju\", Jaya",
                    amount = 150_000L,
                    description = "Cat tembok, kuas",
                    createdAtMillis = 1_766_800_000_000L
                ),
                payments = listOf(
                    PaymentEntity(id = 1L, debtId = 1L, amount = 50_000L, paidAtMillis = 1_766_850_000_000L)
                )
            )
        )

        val csv = BackupSerializer.toCsv(sample, CurrencyOption.IDR)
        assertTrue(csv.contains("\"Toko \"\"Maju\"\", Jaya\""))
        assertTrue(csv.contains("\"Cat tembok, kuas\""))
        assertTrue(csv.contains(",150000,50000,100000,Aktif,"))
    }

    @Test(expected = SerializationException::class)
    fun fromJson_rejectsMalformedPayload() {
        BackupSerializer.fromJson("{invalid-json")
    }
}
