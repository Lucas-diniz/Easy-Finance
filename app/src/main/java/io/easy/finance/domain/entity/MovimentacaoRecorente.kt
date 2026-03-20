package io.easy.finance.domain.entity

data class MovimentacaoRecorente(
    val id: String,
    val movimentacaoRecorrenteId: String,
    val mes: Int,
    val ano: Int,
    val novoStatus: Status,
)
