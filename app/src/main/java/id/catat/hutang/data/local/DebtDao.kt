package id.catat.hutang.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {

    @Transaction
    @Query("SELECT * FROM debts ORDER BY isSettled ASC, createdAtMillis DESC, id DESC")
    fun observeAllWithPayments(): Flow<List<DebtWithPayments>>

    @Transaction
    @Query("SELECT * FROM debts WHERE type = :type ORDER BY isSettled ASC, createdAtMillis DESC, id DESC")
    fun observeByTypeWithPayments(type: DebtType): Flow<List<DebtWithPayments>>

    @Transaction
    @Query("SELECT * FROM debts WHERE id = :id")
    fun observeDebtWithPayments(id: Long): Flow<DebtWithPayments?>

    @Transaction
    @Query("SELECT * FROM debts WHERE id = :id")
    suspend fun getDebtWithPayments(id: Long): DebtWithPayments?

    @Transaction
    @Query("SELECT * FROM debts ORDER BY id ASC")
    suspend fun getAllWithPaymentsOnce(): List<DebtWithPayments>

    @Query("SELECT * FROM debts WHERE reminderEnabled = 1 AND isSettled = 0 AND dueDateMillis IS NOT NULL")
    suspend fun getActiveReminders(): List<DebtEntity>

    @Query("SELECT COUNT(*) FROM debts WHERE type = :type")
    suspend fun countByType(type: DebtType): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtEntity): Long

    @Update
    suspend fun updateDebt(debt: DebtEntity)

    @Delete
    suspend fun deleteDebt(debt: DebtEntity)

    @Query("DELETE FROM debts WHERE id = :id")
    suspend fun deleteDebtById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Update
    suspend fun updatePayment(payment: PaymentEntity)

    @Delete
    suspend fun deletePayment(payment: PaymentEntity)

    @Query("SELECT COALESCE(SUM(amount), 0) FROM payments WHERE debtId = :debtId")
    suspend fun sumPaymentsForDebt(debtId: Long): Long

    @Query("DELETE FROM payments")
    suspend fun clearAllPayments()

    @Query("DELETE FROM debts")
    suspend fun clearAllDebts()

    @Transaction
    suspend fun replaceAllData(debts: List<DebtEntity>, payments: List<PaymentEntity>) {
        clearAllPayments()
        clearAllDebts()
        debts.forEach { insertDebt(it) }
        payments.forEach { insertPayment(it) }
    }
}
