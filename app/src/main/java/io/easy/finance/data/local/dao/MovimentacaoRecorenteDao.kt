package io.easy.finance.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.easy.finance.data.local.entity.MovimentacaoRecorente
import kotlinx.coroutines.flow.Flow

@Dao
interface MovimentacaoRecorenteDao {
    @Query(
        "SELECT * FROM movimentacoes_recorentes WHERE movimentacaoRecorrenteId = :movimentacaoId AND mes = :mes AND ano = :ano",
    )
    suspend fun getMovimentacaoRecorente(
        movimentacaoId: String,
        mes: Int,
        ano: Int,
    ): MovimentacaoRecorente?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movimentacaoRecorente: MovimentacaoRecorente)

    @Query("DELETE FROM movimentacoes_recorentes WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM movimentacoes_recorentes WHERE movimentacaoRecorrenteId = :movimentacaoId")
    suspend fun deleteByMovimentacaoId(movimentacaoId: String)
}
