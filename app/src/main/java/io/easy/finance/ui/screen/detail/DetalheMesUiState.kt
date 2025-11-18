package io.easy.finance.ui.screen.detail

import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.Movimentacao

data class DetalheMesUiState(
    val mes: Int = 0,
    val ano: Int = 0,
    val movimentacoesEntrada: List<Movimentacao> = emptyList(),
    val movimentacaosSaida: List<Movimentacao> = emptyList(),
    val contas: List<Conta> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val mostrarDialogNovaMovimentacao: Boolean = false,
    val mostrarDialogEditarMovimentacao: Boolean = false,
    val movimentacaoSelecionada: Movimentacao? = null,
    val mostrarDialogConfirmarDeletar: Boolean = false,
    val movimentacaoParaDeletar: Movimentacao? = null,
)
