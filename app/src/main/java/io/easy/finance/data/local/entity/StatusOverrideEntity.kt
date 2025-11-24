package io.easy.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.easy.finance.domain.entity.Status

@Entity(tableName = "status_overrides")
data class StatusOverrideEntity(
    @PrimaryKey
    val id: String,
    val movimentacaoRecorrenteId: String,
    val mes: Int,
    val ano: Int,
    val novoStatus: Status,
)
