package id.catat.hutang.data.backup

import id.catat.hutang.data.local.DebtEntity
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.local.DebtWithPayments
import id.catat.hutang.data.local.PaymentEntity
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.util.FormatUtils
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long,
    val debts: List<BackupDebtRecord>
)

@Serializable
data class BackupDebtRecord(
    val id: Long,
    val code: String,
    val type: String,
    val personName: String,
    val phoneNumber: String = "",
    val amount: Long,
    val description: String = "",
    val createdAtMillis: Long,
    val dueDateMillis: Long? = null,
    val reminderEnabled: Boolean = false,
    val proofImagePath: String? = null,
    val isSettled: Boolean = false,
    val settledAtMillis: Long? = null,
    val updatedAtMillis: Long,
    val payments: List<BackupPaymentRecord> = emptyList()
)

@Serializable
data class BackupPaymentRecord(
    val id: Long,
    val amount: Long,
    val paidAtMillis: Long,
    val paymentMethod: String = "Tunai",
    val note: String = "",
    val proofImagePath: String? = null
)

object BackupSerializer {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun toJson(items: List<DebtWithPayments>, exportedAtMillis: Long = System.currentTimeMillis()): String {
        val payload = BackupPayload(
            schemaVersion = 1,
            exportedAtMillis = exportedAtMillis,
            debts = items.map { item ->
                val d = item.debt
                BackupDebtRecord(
                    id = d.id,
                    code = d.code,
                    type = d.type.name,
                    personName = d.personName,
                    phoneNumber = d.phoneNumber,
                    amount = d.amount,
                    description = d.description,
                    createdAtMillis = d.createdAtMillis,
                    dueDateMillis = d.dueDateMillis,
                    reminderEnabled = d.reminderEnabled,
                    proofImagePath = d.proofImagePath,
                    isSettled = d.isSettled,
                    settledAtMillis = d.settledAtMillis,
                    updatedAtMillis = d.updatedAtMillis,
                    payments = item.payments.map { p ->
                        BackupPaymentRecord(
                            id = p.id,
                            amount = p.amount,
                            paidAtMillis = p.paidAtMillis,
                            paymentMethod = p.paymentMethod,
                            note = p.note,
                            proofImagePath = p.proofImagePath
                        )
                    }
                )
            }
        )
        return json.encodeToString(payload)
    }

    fun fromJson(rawJson: String): Pair<List<DebtEntity>, List<PaymentEntity>> {
        val payload = json.decodeFromString<BackupPayload>(rawJson)
        val debts = mutableListOf<DebtEntity>()
        val payments = mutableListOf<PaymentEntity>()
        payload.debts.forEachIndexed { idx, record ->
            val resolvedId = if (record.id > 0L) record.id else (idx + 1L)
            val parsedType = runCatching { DebtType.valueOf(record.type) }.getOrDefault(DebtType.HUTANG)
            debts += DebtEntity(
                id = resolvedId,
                code = record.code.ifBlank { FormatUtils.generateReadableCode(if (parsedType == DebtType.HUTANG) "H" else "P", idx + 1, record.createdAtMillis) },
                type = parsedType,
                personName = record.personName.trim(),
                phoneNumber = record.phoneNumber.trim(),
                amount = record.amount.coerceAtLeast(0L),
                description = record.description.trim(),
                createdAtMillis = record.createdAtMillis,
                dueDateMillis = record.dueDateMillis,
                reminderEnabled = record.reminderEnabled,
                proofImagePath = record.proofImagePath,
                isSettled = record.isSettled,
                settledAtMillis = record.settledAtMillis,
                updatedAtMillis = record.updatedAtMillis
            )
            record.payments.forEach { p ->
                payments += PaymentEntity(
                    id = 0L,
                    debtId = resolvedId,
                    amount = p.amount.coerceAtLeast(0L),
                    paidAtMillis = p.paidAtMillis,
                    paymentMethod = p.paymentMethod.ifBlank { "Tunai" },
                    note = p.note.trim(),
                    proofImagePath = p.proofImagePath
                )
            }
        }
        return debts to payments
    }

    fun toCsv(items: List<DebtWithPayments>, currency: CurrencyOption = CurrencyOption.IDR): String {
        val sb = StringBuilder()
        sb.appendLine("Kode,Tipe,Nama,Telepon,Jumlah,Dibayar,Sisa,Status,Tanggal Pinjam,Jatuh Tempo,Jumlah Cicilan,Catatan")
        items.forEach { item ->
            val d = item.debt
            val typeLabel = if (d.type == DebtType.HUTANG) "Hutang" else "Piutang"
            val statusLabel = if (item.effectiveSettled) "Lunas" else "Aktif"
            val dueText = d.dueDateMillis?.let { FormatUtils.formatDateId(it) } ?: ""
            val row = listOf(
                d.code,
                typeLabel,
                d.personName,
                d.phoneNumber,
                d.amount.toString(),
                item.totalPaid.toString(),
                item.remaining.toString(),
                statusLabel,
                FormatUtils.formatDateId(d.createdAtMillis),
                dueText,
                item.payments.size.toString(),
                d.description
            ).joinToString(",") { escapeCsv(it) }
            sb.appendLine(row)
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        if (!needsQuotes) return value
        return "\"${value.replace("\"", "\"\"")}\""
    }
}
