package io.easy.finance.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import io.easy.finance.data.local.entity.MovimentacaoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimentacaoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movimentacao: MovimentacaoEntity)

    @Update
    suspend fun update(movimentacao: MovimentacaoEntity)

    @Query("SELECT * FROM movimentacoes ORDER BY data DESC")
    fun getAllMovimentacoes(): Flow<List<MovimentacaoEntity>>

    @Query("SELECT * FROM movimentacoes WHERE id = :movimentacaoId")
    suspend fun getMovimentacaoById(movimentacaoId: String): MovimentacaoEntity?

    @Query("SELECT * FROM movimentacoes WHERE contaId = :contaId ORDER BY data DESC")
    fun getMovimentacoesByConta(contaId: String): Flow<List<MovimentacaoEntity>>

    @Query("SELECT * FROM movimentacoes WHERE contaId = :contaId AND status = 'PAGO' ORDER BY data DESC")
    fun getMovimentacoesPagasByConta(contaId: String): Flow<List<MovimentacaoEntity>>

    @Query("DELETE FROM movimentacoes WHERE id = :movimentacaoId")
    suspend fun deleteById(movimentacaoId: String)

    @Query("DELETE FROM movimentacoes")
    suspend fun deleteAll()
}
