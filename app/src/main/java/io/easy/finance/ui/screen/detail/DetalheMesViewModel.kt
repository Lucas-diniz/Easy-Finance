package io.easy.finance.ui.screen.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.entity.Status
import io.easy.finance.domain.entity.Tipo
import io.easy.finance.domain.usecase.movimentacao.crud.AtualizarMovimentacao
import io.easy.finance.domain.usecase.movimentacao.crud.CadastrarMovimentacao
import io.easy.finance.domain.usecase.movimentacao.crud.DeletarMovimentacao
import io.easy.finance.domain.usecase.movimentacao.FiltrarMovimentacoesPorMesUseCase
import io.easy.finance.domain.usecase.conta.ObterContas
import io.easy.finance.domain.usecase.movimentacao.crud.ObterMovimentacoes
import io.easy.finance.domain.usecase.movimentacao.SepararMovimentacoesPorTipoUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class DetalheMesViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        private val obterMovimentacoes: ObterMovimentacoes,
        private val obterContas: ObterContas,
        private val cadastrarMovimentacao: CadastrarMovimentacao,
        private val atualizarMovimentacao: AtualizarMovimentacao,
        private val deletarMovimentacao: DeletarMovimentacao,
        private val filtrarMovimentacoesPorMesUseCase: FiltrarMovimentacoesPorMesUseCase,
        private val separarMovimentacoesPorTipoUseCase: SepararMovimentacoesPorTipoUseCase,
    ) : ViewModel() {
        private val mes: Int = checkNotNull(savedStateHandle["mes"])
        private val ano: Int = checkNotNull(savedStateHandle["ano"])

        private val _uiState =
            MutableStateFlow(
                DetalheMesUiState(
                    mes = mes,
                    ano = ano,
                ),
            )
        val uiState: StateFlow<DetalheMesUiState> = _uiState.asStateFlow()

        init {
            carregarDados()
        }

        private fun carregarDados() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                combine(
                    obterMovimentacoes(),
                    obterContas(),
                ) { movimentacoes, contas ->
                    Pair(movimentacoes, contas)
                }
                    .catch { error ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = error.message ?: "Erro ao carregar dados",
                            )
                        }
                    }
                    .collect { (movimentacoes, contas) ->
                        val movimentacoesDoMes = filtrarMovimentacoesPorMesUseCase(movimentacoes, mes, ano)
                        val movimentacoesSeparadas = separarMovimentacoesPorTipoUseCase(movimentacoesDoMes)

                        _uiState.update {
                            it.copy(
                                movimentacoesEntrada = movimentacoesSeparadas.first,
                                movimentacaosSaida = movimentacoesSeparadas.second,
                                contas = contas,
                                isLoading = false,
                                errorMessage = null,
                            )
                        }
                    }
            }
        }

        fun mostrarDialogNovaMovimentacao() {
            _uiState.update { it.copy(mostrarDialogNovaMovimentacao = true) }
        }

        fun esconderDialogNovaMovimentacao() {
            _uiState.update { it.copy(mostrarDialogNovaMovimentacao = false) }
        }

        fun salvarMovimentacao(
            tag: String,
            conta: Conta,
            tipo: Tipo,
            status: Status,
            descricao: String,
            valor: Long,
            data: LocalDate,
        ) {
            viewModelScope.launch {
                try {
                    _uiState.update { it.copy(isLoading = true) }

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
                        )

                    cadastrarMovimentacao(novaMovimentacao)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            mostrarDialogNovaMovimentacao = false,
                        )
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

        fun mostrarDialogEditarMovimentacao(movimentacao: Movimentacao) {
            _uiState.update {
                it.copy(
                    mostrarDialogEditarMovimentacao = true,
                    movimentacaoSelecionada = movimentacao,
                )
            }
        }

        fun esconderDialogEditarMovimentacao() {
            _uiState.update {
                it.copy(
                    mostrarDialogEditarMovimentacao = false,
                    movimentacaoSelecionada = null,
                )
            }
        }

        fun atualizarMovimentacao(
            movimentacao: Movimentacao,
            tag: String,
            conta: Conta,
            tipo: Tipo,
            status: Status,
            descricao: String,
            valor: Long,
            data: LocalDate,
        ) {
            viewModelScope.launch {
                try {
                    _uiState.update { it.copy(isLoading = true) }

                    val movimentacaoAtualizada =
                        movimentacao.copy(
                            tag = tag,
                            conta = conta,
                            tipo = tipo,
                            status = status,
                            descricao = descricao,
                            valor = valor,
                            data = data,
                        )

                    atualizarMovimentacao(movimentacaoAtualizada)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            mostrarDialogEditarMovimentacao = false,
                            movimentacaoSelecionada = null,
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

        fun mostrarDialogConfirmarDeletar(movimentacao: Movimentacao) {
            _uiState.update {
                it.copy(
                    mostrarDialogConfirmarDeletar = true,
                    movimentacaoParaDeletar = movimentacao,
                )
            }
        }

        fun esconderDialogConfirmarDeletar() {
            _uiState.update {
                it.copy(
                    mostrarDialogConfirmarDeletar = false,
                    movimentacaoParaDeletar = null,
                )
            }
        }

        fun deletarMovimentacao() {
            viewModelScope.launch {
                try {
                    val movimentacao = _uiState.value.movimentacaoParaDeletar ?: return@launch

                    _uiState.update { it.copy(isLoading = true) }

                    deletarMovimentacao(movimentacao.id)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            mostrarDialogConfirmarDeletar = false,
                            movimentacaoParaDeletar = null,
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Erro ao deletar movimentação",
                        )
                    }
                }
            }
        }
    }
