package io.easy.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.easy.finance.domain.entity.Status

@Entity(tableName = "movimentacoes_recorentes")
data class MovimentacaoRecorente(
    @PrimaryKey
    val id: String,
    val movimentacaoRecorrenteId: String,
    val mes: Int,
    val ano: Int,
    val novoStatus: Status,
)

fun MovimentacaoRecorente.toDomain(): io.easy.finance.domain.entity.MovimentacaoRecorente {
    return io.easy.finance.domain.entity.MovimentacaoRecorente(
        id = id,
        movimentacaoRecorrenteId = movimentacaoRecorrenteId,
        mes = mes,
        ano = ano,
        novoStatus = novoStatus,
    )
}

fun io.easy.finance.domain.entity.MovimentacaoRecorente.toEntity(): MovimentacaoRecorente {
    return MovimentacaoRecorente(
        id = id,
        movimentacaoRecorrenteId = movimentacaoRecorrenteId,
        mes = mes,
        ano = ano,
        novoStatus = novoStatus,
    )
}
