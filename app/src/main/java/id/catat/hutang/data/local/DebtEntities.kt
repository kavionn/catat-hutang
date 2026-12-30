package id.catat.hutang.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

enum class DebtType {
    HUTANG,
    PIUTANG
}

@Entity(
    tableName = "debts",
    indices = [
        Index(value = ["type"]),
        Index(value = ["dueDateMillis"]),
        Index(value = ["isSettled"])
    ]
)
data class DebtEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val code: String,
    val type: DebtType,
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
    val updatedAtMillis: Long = createdAtMillis
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = DebtEntity::class,
            parentColumns = ["id"],
            childColumns = ["debtId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["debtId"])]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val debtId: Long,
    val amount: Long,
    val paidAtMillis: Long,
    val paymentMethod: String = "Tunai",
    val note: String = "",
    val proofImagePath: String? = null
)

data class DebtWithPayments(
    @androidx.room.Embedded
    val debt: DebtEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "debtId"
    )
    val payments: List<PaymentEntity>
) {
    val totalPaid: Long
        get() = payments.sumOf { it.amount }

    val remaining: Long
        get() = (debt.amount - totalPaid).coerceAtLeast(0L)

    val progress: Float
        get() = if (debt.amount <= 0L) {
            if (debt.isSettled) 1f else 0f
        } else {
            (totalPaid.toFloat() / debt.amount.toFloat()).coerceIn(0f, 1f)
        }

    val effectiveSettled: Boolean
        get() = debt.isSettled || (debt.amount > 0L && totalPaid >= debt.amount)

    fun isOverdue(startOfTodayMillis: Long): Boolean {
        val due = debt.dueDateMillis ?: return false
        return !effectiveSettled && due < startOfTodayMillis
    }

    fun isDueSoon(startOfTodayMillis: Long, withinDays: Int = 3): Boolean {
        val due = debt.dueDateMillis ?: return false
        val endWindow = startOfTodayMillis + withinDays * 86_400_000L
        return !effectiveSettled && due in startOfTodayMillis..endWindow
    }
}
