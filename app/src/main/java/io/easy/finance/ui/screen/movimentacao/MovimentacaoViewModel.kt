package io.easy.finance.ui.screen.movimentacao

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.entity.Status
import io.easy.finance.domain.entity.Tipo
import io.easy.finance.domain.usecase.movimentacao.crud.AtualizarMovimentacao
import io.easy.finance.domain.usecase.movimentacao.crud.CadastrarMovimentacao
import io.easy.finance.domain.usecase.conta.ObterContas
import io.easy.finance.domain.usecase.movimentacao.crud.ObterMovimentacoes
import io.easy.finance.ui.navigation.AppRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MovimentacaoViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val cadastrarMovimentacao: CadastrarMovimentacao,
        private val atualizarMovimentacao: AtualizarMovimentacao,
        private val obterMovimentacoes: ObterMovimentacoes,
        private val obterContas: ObterContas,
    ) : ViewModel() {
        private val movimentacaoRoute = savedStateHandle.toRoute<AppRoute.Movimentacao>()
        private val movimentacaoId: String? = movimentacaoRoute.movimentacaoId
        private val _uiState = MutableStateFlow(MovimentacaoUiState())
        val uiState: StateFlow<MovimentacaoUiState> = _uiState.asStateFlow()

        init {
            carregarContas()
            carregarMovimentacoes()
            movimentacaoId?.let { carregarMovimentacaoParaEdicao(it) }
        }

        private fun carregarContas() {
            viewModelScope.launch {
                obterContas()
                    .catch { error ->
                        _uiState.update {
                            it.copy(
                                errorMessage = error.message ?: "Erro ao carregar contas",
                            )
                        }
                    }
                    .collect { contas ->
                        _uiState.update {
                            it.copy(contas = contas)
                        }
                    }
            }
        }

        private fun carregarMovimentacoes() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                obterMovimentacoes()
                    .catch { error ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = error.message ?: "Erro ao carregar movimentações",
                            )
                        }
                    }
                    .collect { movimentacoes ->
                        _uiState.update {
                            it.copy(
                                movimentacoes = movimentacoes,
                                isLoading = false,
                                errorMessage = null,
                            )
                        }
                    }
            }
        }

        private fun carregarMovimentacaoParaEdicao(id: String) {
            viewModelScope.launch {
                obterMovimentacoes()
                    .catch { error ->
                        _uiState.update {
                            it.copy(
                                errorMessage = error.message ?: "Erro ao carregar movimentação",
                            )
                        }
                    }
                    .collect { movimentacoes ->
                        val movimentacao = movimentacoes.find { it.id == id }
                        _uiState.update {
                            it.copy(
                                movimentacaoEmEdicao = movimentacao,
                            )
                        }
                    }
            }
        }

        fun salvarMovimentacao(
            tag: String,
            conta: Conta,
            tipo: Tipo,
            status: Status,
            descricao: String,
            valor: Long,
            data: LocalDate,
            recorrente: Boolean,
            dataFim: LocalDate?,
        ) {
            viewModelScope.launch {
                try {
                    _uiState.update { it.copy(isLoading = true) }

                    val movimentacaoEmEdicao = _uiState.value.movimentacaoEmEdicao

                    if (movimentacaoEmEdicao != null) {
                        // Modo de edição - atualizar movimentação existente
                        val movimentacaoAtualizada =
                            movimentacaoEmEdicao.copy(
                                tag = tag,
                                conta = conta,
                                tipo = tipo,
                                status = status,
                                descricao = descricao,
                                valor = valor,
                                data = data,
                                recorrente = recorrente,
                                dataFim = dataFim,
                            )

                        atualizarMovimentacao(movimentacaoAtualizada)

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = null,
                                successMessage = "Movimentação atualizada com sucesso",
                            )
                        }
                    } else {
                        // Modo de criação - cadastrar nova movimentação
                        val novaMovimentacao =
                            Movimentacao(
                                id = UUID.randomUUID().toString(),
                                tag = tag,
                                conta = conta,
                                tipo = tipo,
                                status = status,
                                descricao = descricao,
                                valor = valor,
                                data = data,
                                recorrente = recorrente,
                                dataFim = dataFim,
                            )

                        cadastrarMovimentacao(novaMovimentacao)

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = null,
                                successMessage = "Movimentação cadastrada com sucesso",
                            )
                        }
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Erro ao salvar movimentação",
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
