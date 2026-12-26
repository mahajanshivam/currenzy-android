package com.currenzy.database.di

import android.content.Context
import androidx.room.Room
import com.currenzy.database.CurrenzyDatabase
import com.currenzy.database.dao.CurrencyDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): CurrenzyDatabase = Room.databaseBuilder(
        context,
        CurrenzyDatabase::class.java,
        "currenzy.db",
    ).build()

    @Provides
    fun provideCurrencyDao(database: CurrenzyDatabase): CurrencyDao =
        database.currencyDao()
}
