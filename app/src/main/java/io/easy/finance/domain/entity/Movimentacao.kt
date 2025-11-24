package io.easy.finance.domain.entity

import java.time.LocalDate

data class Movimentacao(
    val id: String,
    val tag: String,
    val conta: Conta,
    val tipo: Tipo,
    val status: Status,
    val descricao: String,
    val valor: Long,
    val data: LocalDate,
    val recorrente: Boolean = false,
    val dataFim: LocalDate? = null,
)
