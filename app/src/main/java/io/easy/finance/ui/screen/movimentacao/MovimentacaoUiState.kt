package io.easy.finance.ui.screen.movimentacao

import io.easy.finance.domain.entity.Conta

data class MovimentacaoUiState(
    val contas: List<Conta> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
)
