package io.easy.finance.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import io.easy.finance.data.local.entity.StatusOverrideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StatusOverrideDao {
    @Query("SELECT * FROM status_overrides")
    fun getAll(): Flow<List<StatusOverrideEntity>>

    @Query(
        "SELECT * FROM status_overrides WHERE movimentacaoRecorrenteId = :movimentacaoId AND mes = :mes AND ano = :ano",
    )
    suspend fun getOverride(
        movimentacaoId: String,
        mes: Int,
        ano: Int,
    ): StatusOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(override: StatusOverrideEntity)

    @Query("DELETE FROM status_overrides WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM status_overrides WHERE movimentacaoRecorrenteId = :movimentacaoId")
    suspend fun deleteByMovimentacaoId(movimentacaoId: String)
}
