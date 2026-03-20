package io.easy.finance.ui.screen.editarmovimentacao

import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.Movimentacao

data class EditarMovimentacaoUiState(
    val movimentacao: Movimentacao? = null,
    val contas: List<Conta> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)
