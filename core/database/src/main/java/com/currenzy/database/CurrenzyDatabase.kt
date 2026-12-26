package com.currenzy.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.currenzy.database.dao.CurrencyDao
import com.currenzy.database.model.CurrencyEntity
import com.currenzy.database.model.ExchangeRateEntity

@Database(
    entities = [CurrencyEntity::class, ExchangeRateEntity::class],
    version = 1,
    exportSchema = false,
)
internal abstract class CurrenzyDatabase : RoomDatabase() {
    abstract fun currencyDao(): CurrencyDao
}
