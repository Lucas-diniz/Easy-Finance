package io.easy.finance.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.easy.finance.data.local.entity.ContaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(conta: ContaEntity)

    @Query("SELECT * FROM contas ORDER BY nome ASC")
    fun getAllContas(): Flow<List<ContaEntity>>

    @Query("SELECT * FROM contas WHERE id = :contaId")
    suspend fun getContaById(contaId: String): ContaEntity?

    @Query("DELETE FROM contas WHERE id = :contaId")
    suspend fun deleteById(contaId: String)

    @Query("DELETE FROM contas")
    suspend fun deleteAll()
}
