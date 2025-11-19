package io.easy.finance.ui.screen.home

import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.Movimentacao

data class HomeUiState(
    val contas: List<Conta> = emptyList(),
    val movimentacoes: List<Movimentacao> = emptyList(),
    val saldosCalculados: Map<String, Long> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val previsoesMensais: List<MovimentacaoMensal> = emptyList(),
)

data class MovimentacaoMensal(
    val mes: Int,
    val ano: Int,
    val totalEntrada: Long,
    val totalSaida: Long,
    val diferenca: Long,
)
