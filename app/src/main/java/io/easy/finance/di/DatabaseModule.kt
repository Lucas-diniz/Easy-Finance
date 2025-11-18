package io.easy.finance.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.easy.finance.data.local.AppDatabase
import io.easy.finance.data.local.dao.ContaDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "easy_finance_database",
        ).build()
    }

    @Provides
    @Singleton
    fun provideContaDao(database: AppDatabase): ContaDao {
        return database.contaDao()
    }
}
