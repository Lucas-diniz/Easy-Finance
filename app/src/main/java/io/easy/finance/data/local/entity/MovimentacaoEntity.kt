package io.easy.finance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.entity.Status
import io.easy.finance.domain.entity.Tipo
import java.time.LocalDate

@Entity(tableName = "movimentacoes")
data class MovimentacaoEntity(
    @PrimaryKey
    val id: String,
    val tag: String,
    val contaId: String,
    val tipo: Tipo,
    val status: Status,
    val descricao: String,
    val valor: Long,
    val data: LocalDate,
)

fun MovimentacaoEntity.toDomain(conta: Conta): Movimentacao {
    return Movimentacao(
        id = id,
        tag = tag,
        conta = conta,
        tipo = tipo,
        status = status,
        descricao = descricao,
        valor = valor,
        data = data,
    )
}

fun Movimentacao.toEntity(): MovimentacaoEntity {
    return MovimentacaoEntity(
        id = id,
        tag = tag,
        contaId = conta.id,
        tipo = tipo,
        status = status,
        descricao = descricao,
        valor = valor,
        data = data,
    )
}
