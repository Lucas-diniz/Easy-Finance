package io.easy.finance.ui.screen.conta

import io.easy.finance.domain.entity.Conta

data class ContaUiState(
    val contas: List<Conta> = emptyList(),
    val saldosCalculados: Map<String, Long> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)
