package io.easy.finance.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import io.easy.finance.data.local.converters.DateConverter
import io.easy.finance.data.local.dao.ContaDao
import io.easy.finance.data.local.dao.MovimentacaoDao
import io.easy.finance.data.local.entity.ContaEntity
import io.easy.finance.data.local.entity.MovimentacaoEntity

@Database(
    entities = [ContaEntity::class, MovimentacaoEntity::class],
    version = 2,
    exportSchema = false,
)
@TypeConverters(DateConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun contaDao(): ContaDao

    abstract fun movimentacaoDao(): MovimentacaoDao
}
