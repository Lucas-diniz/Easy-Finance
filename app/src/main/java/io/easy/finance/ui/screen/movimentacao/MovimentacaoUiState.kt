package io.easy.finance.ui.screen.movimentacao

import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.Movimentacao

data class MovimentacaoUiState(
    val movimentacoes: List<Movimentacao> = emptyList(),
    val contas: List<Conta> = emptyList(),
    val movimentacaoEmEdicao: Movimentacao? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)
