package id.catat.hutang.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class DebtTypeConverters {
    @TypeConverter
    fun fromDebtType(type: DebtType): String = type.name

    @TypeConverter
    fun toDebtType(value: String): DebtType =
        runCatching { DebtType.valueOf(value) }.getOrDefault(DebtType.HUTANG)
}

@Database(
    entities = [DebtEntity::class, PaymentEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(DebtTypeConverters::class)
abstract class DebtDatabase : RoomDatabase() {
    abstract fun debtDao(): DebtDao

    companion object {
        @Volatile
        private var instance: DebtDatabase? = null

        fun getInstance(context: Context): DebtDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DebtDatabase::class.java,
                    "catat_hutang.db"
                ).build().also { instance = it }
            }
        }
    }
}
