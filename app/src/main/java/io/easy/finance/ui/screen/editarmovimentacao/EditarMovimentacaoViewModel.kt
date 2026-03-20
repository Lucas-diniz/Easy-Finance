package io.easy.finance.ui.screen.editarmovimentacao

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.Status
import io.easy.finance.domain.entity.Tipo
import io.easy.finance.domain.usecase.conta.ObterContas
import io.easy.finance.domain.usecase.movimentacao.crud.AtualizarMovimentacao
import io.easy.finance.domain.usecase.movimentacao.crud.ObterMovimentacoes
import io.easy.finance.ui.navigation.AppRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditarMovimentacaoViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val atualizarMovimentacao: AtualizarMovimentacao,
        private val obterMovimentacoes: ObterMovimentacoes,
        private val obterContas: ObterContas,
    ) : ViewModel() {
        private val editarMovimentacaoRoute = savedStateHandle.toRoute<AppRoute.EditarMovimentacao>()
        private val movimentacaoId: String = editarMovimentacaoRoute.movimentacaoId

        private val _uiState = MutableStateFlow(EditarMovimentacaoUiState())
        val uiState: StateFlow<EditarMovimentacaoUiState> = _uiState.asStateFlow()

        init {
            carregarContas()
            carregarMovimentacao()
        }

        private fun carregarContas() {
            viewModelScope.launch {
                obterContas()
                    .catch { error ->
                        _uiState.update {
                            it.copy(errorMessage = error.message ?: "Erro ao carregar contas")
                        }
                    }
                    .collect { contas ->
                        _uiState.update { it.copy(contas = contas) }
                    }
            }
        }

        private fun carregarMovimentacao() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                obterMovimentacoes()
                    .catch { error ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = error.message ?: "Erro ao carregar movimentação",
                            )
                        }
                    }
                    .collect { movimentacoes ->
                        val movimentacao = movimentacoes.find { it.id == movimentacaoId }
                        _uiState.update {
                            it.copy(
                                movimentacao = movimentacao,
                                isLoading = false,
                            )
                        }
                    }
            }
        }

        fun atualizarMovimentacao(
            conta: Conta,
            tipo: Tipo,
            status: Status,
        ) {
            viewModelScope.launch {
                try {
                    val movimentacaoAtual = _uiState.value.movimentacao
                    if (movimentacaoAtual == null) {
                        _uiState.update {
                            it.copy(errorMessage = "Movimentação não encontrada")
                        }
                        return@launch
                    }

                    _uiState.update { it.copy(isLoading = true) }

                    val movimentacaoAtualizada =
                        movimentacaoAtual.copy(
                            conta = conta,
                            tipo = tipo,
                            status = status,
                        )

                    atualizarMovimentacao(movimentacaoAtualizada)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            successMessage = "Movimentação atualizada com sucesso",
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Erro ao atualizar movimentação",
                        )
                    }
                }
            }
        }

        fun limparErro() {
            _uiState.update { it.copy(errorMessage = null) }
        }

        fun limparSucesso() {
            _uiState.update { it.copy(successMessage = null) }
        }
    }
