package io.easy.finance.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    private val MIGRATION_2_3 =
        object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE movimentacoes ADD COLUMN recorrente INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE movimentacoes ADD COLUMN dataFim INTEGER")
            }
        }

    private val MIGRATION_3_4 =
        object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS status_overrides (
                        id TEXT PRIMARY KEY NOT NULL,
                        movimentacaoRecorrenteId TEXT NOT NULL,
                        mes INTEGER NOT NULL,
                        ano INTEGER NOT NULL,
                        novoStatus TEXT NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "easy_finance_database",
        )
            .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
            .build()
    }

    @Provides
    @Singleton
    fun provideContaDao(database: AppDatabase): ContaDao {
        return database.contaDao()
    }
}
