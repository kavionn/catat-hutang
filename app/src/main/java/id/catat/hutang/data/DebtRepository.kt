package id.catat.hutang.data

import id.catat.hutang.data.local.DebtDao
import id.catat.hutang.data.local.DebtEntity
import id.catat.hutang.data.local.DebtType
import id.catat.hutang.data.local.DebtWithPayments
import id.catat.hutang.data.local.PaymentEntity
import id.catat.hutang.util.FormatUtils
import kotlinx.coroutines.flow.Flow

class DebtRepository(
    private val dao: DebtDao
) {
    fun observeAll(): Flow<List<DebtWithPayments>> = dao.observeAllWithPayments()

    fun observeByType(type: DebtType): Flow<List<DebtWithPayments>> =
        dao.observeByTypeWithPayments(type)

    fun observeDetail(debtId: Long): Flow<DebtWithPayments?> =
        dao.observeDebtWithPayments(debtId)

    suspend fun getDetail(debtId: Long): DebtWithPayments? =
        dao.getDebtWithPayments(debtId)

    suspend fun getAllOnce(): List<DebtWithPayments> = dao.getAllWithPaymentsOnce()

    suspend fun getActiveReminders(): List<DebtEntity> = dao.getActiveReminders()

    suspend fun createDebt(
        type: DebtType,
        personName: String,
        phoneNumber: String,
        amount: Long,
        description: String,
        createdAtMillis: Long,
        dueDateMillis: Long?,
        reminderEnabled: Boolean,
        proofImagePath: String?
    ): DebtEntity {
        val nextSeq = dao.countByType(type) + 1
        val prefix = if (type == DebtType.HUTANG) "H" else "P"
        val code = FormatUtils.generateReadableCode(prefix, nextSeq, createdAtMillis)
        val now = System.currentTimeMillis()
        val entity = DebtEntity(
            code = code,
            type = type,
            personName = personName.trim(),
            phoneNumber = phoneNumber.trim(),
            amount = amount.coerceAtLeast(0L),
            description = description.trim(),
            createdAtMillis = createdAtMillis,
            dueDateMillis = dueDateMillis,
            reminderEnabled = reminderEnabled && dueDateMillis != null,
            proofImagePath = proofImagePath,
            isSettled = false,
            settledAtMillis = null,
            updatedAtMillis = now
        )
        val newId = dao.insertDebt(entity)
        return entity.copy(id = newId)
    }

    suspend fun updateDebt(
        existing: DebtEntity,
        type: DebtType,
        personName: String,
        phoneNumber: String,
        amount: Long,
        description: String,
        createdAtMillis: Long,
        dueDateMillis: Long?,
        reminderEnabled: Boolean,
        proofImagePath: String?,
        autoCompleteOnFullPayment: Boolean
    ): DebtEntity {
        val totalPaid = dao.sumPaymentsForDebt(existing.id)
        val sanitizedAmount = amount.coerceAtLeast(0L)
        val shouldBeSettled = when {
            existing.isSettled && sanitizedAmount <= totalPaid -> true
            autoCompleteOnFullPayment && sanitizedAmount > 0L && totalPaid >= sanitizedAmount -> true
            else -> existing.isSettled
        }
        val now = System.currentTimeMillis()
        val updated = existing.copy(
            type = type,
            personName = personName.trim(),
            phoneNumber = phoneNumber.trim(),
            amount = sanitizedAmount,
            description = description.trim(),
            createdAtMillis = createdAtMillis,
            dueDateMillis = dueDateMillis,
            reminderEnabled = reminderEnabled && dueDateMillis != null && !shouldBeSettled,
            proofImagePath = proofImagePath,
            isSettled = shouldBeSettled,
            settledAtMillis = if (shouldBeSettled) (existing.settledAtMillis ?: now) else null,
            updatedAtMillis = now
        )
        dao.updateDebt(updated)
        return updated
    }

    suspend fun deleteDebt(debtId: Long) {
        dao.deleteDebtById(debtId)
    }

    suspend fun setSettled(debtId: Long, settled: Boolean): DebtEntity? {
        val detail = dao.getDebtWithPayments(debtId) ?: return null
        val now = System.currentTimeMillis()
        val updated = detail.debt.copy(
            isSettled = settled,
            settledAtMillis = if (settled) now else null,
            reminderEnabled = if (settled) false else detail.debt.reminderEnabled,
            updatedAtMillis = now
        )
        dao.updateDebt(updated)
        return updated
    }

    suspend fun addPayment(
        debtId: Long,
        amount: Long,
        paidAtMillis: Long,
        paymentMethod: String,
        note: String,
        proofImagePath: String?,
        autoCompleteOnFullPayment: Boolean
    ): DebtEntity? {
        val detail = dao.getDebtWithPayments(debtId) ?: return null
        val payment = PaymentEntity(
            debtId = debtId,
            amount = amount.coerceAtLeast(0L),
            paidAtMillis = paidAtMillis,
            paymentMethod = paymentMethod.trim().ifBlank { "Tunai" },
            note = note.trim(),
            proofImagePath = proofImagePath
        )
        dao.insertPayment(payment)
        return syncSettlementStatus(detail.debt, autoCompleteOnFullPayment)
    }

    suspend fun updatePayment(
        payment: PaymentEntity,
        amount: Long,
        paidAtMillis: Long,
        paymentMethod: String,
        note: String,
        proofImagePath: String?,
        autoCompleteOnFullPayment: Boolean
    ): DebtEntity? {
        val detail = dao.getDebtWithPayments(payment.debtId) ?: return null
        dao.updatePayment(
            payment.copy(
                amount = amount.coerceAtLeast(0L),
                paidAtMillis = paidAtMillis,
                paymentMethod = paymentMethod.trim().ifBlank { "Tunai" },
                note = note.trim(),
                proofImagePath = proofImagePath
            )
        )
        return syncSettlementStatus(detail.debt, autoCompleteOnFullPayment)
    }

    suspend fun deletePayment(payment: PaymentEntity, autoCompleteOnFullPayment: Boolean): DebtEntity? {
        val detail = dao.getDebtWithPayments(payment.debtId) ?: return null
        dao.deletePayment(payment)
        return syncSettlementStatus(detail.debt, autoCompleteOnFullPayment)
    }

    suspend fun replaceAllData(debts: List<DebtEntity>, payments: List<PaymentEntity>) {
        dao.replaceAllData(debts, payments)
    }

    private suspend fun syncSettlementStatus(
        debt: DebtEntity,
        autoCompleteOnFullPayment: Boolean
    ): DebtEntity {
        val totalPaid = dao.sumPaymentsForDebt(debt.id)
        val now = System.currentTimeMillis()
        val updated = when {
            autoCompleteOnFullPayment && debt.amount > 0L && totalPaid >= debt.amount -> {
                debt.copy(
                    isSettled = true,
                    settledAtMillis = debt.settledAtMillis ?: now,
                    reminderEnabled = false,
                    updatedAtMillis = now
                )
            }
            debt.isSettled && totalPaid < debt.amount -> {
                debt.copy(
                    isSettled = false,
                    settledAtMillis = null,
                    updatedAtMillis = now
                )
            }
            else -> debt.copy(updatedAtMillis = now)
        }
        dao.updateDebt(updated)
        return updated
    }
}
