package io.easy.finance.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.easy.finance.domain.usecase.CalcularMovimentacoesMensaisUseCase
import io.easy.finance.domain.usecase.CalcularPrevisaoMensalUseCase
import io.easy.finance.domain.usecase.CalcularSaldoConta
import io.easy.finance.domain.usecase.MovimentacaoMensal
import io.easy.finance.domain.usecase.ObterContas
import io.easy.finance.domain.usecase.ObterMovimentacoes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val obterContas: ObterContas,
        private val obterMovimentacoes: ObterMovimentacoes,
        private val calcularSaldoConta: CalcularSaldoConta,
        private val calcularMovimentacoesMensaisUseCase: CalcularMovimentacoesMensaisUseCase,
        private val calcularPrevisaoMensalUseCase: CalcularPrevisaoMensalUseCase,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(HomeUiState())
        val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

        init {
            carregarDados()
        }

        private fun carregarDados() {
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true) }

                combine(
                    obterContas(),
                    obterMovimentacoes(),
                ) { contas, movimentacoes ->
                    Pair(contas, movimentacoes)
                }.catch { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erro ao carregar dados",
                        )
                    }
                }.collect { (contas, movimentacoes) ->
                    _uiState.update {
                        it.copy(
                            contas = contas,
                            movimentacoes = movimentacoes,
                            isLoading = false,
                            errorMessage = null,
                        )
                    }

                    calcularSaldosDeTodasContas(contas.map { it.id })
                }
            }
        }

        private fun calcularSaldosDeTodasContas(contaIds: List<String>) {
            viewModelScope.launch {
                val flows =
                    contaIds.map { contaId ->
                        calcularSaldoConta(contaId)
                    }

                combine(flows) { saldos ->
                    contaIds.zip(saldos).toMap()
                }.catch { error ->
                    _uiState.update {
                        it.copy(
                            errorMessage = error.message ?: "Erro ao calcular saldos",
                        )
                    }
                }.collect { saldosMap ->
                    _uiState.update {
                        it.copy(saldosCalculados = saldosMap)
                    }
                }
            }
        }

        fun calcularMovimentacoesMensais(): List<MovimentacaoMensal> {
            val movimentacoes = _uiState.value.movimentacoes
            return calcularMovimentacoesMensaisUseCase(movimentacoes)
        }

        fun calcularPrevisaoMensal(): List<MovimentacaoMensal> {
            val movimentacoes = _uiState.value.movimentacoes
            return calcularPrevisaoMensalUseCase(movimentacoes)
        }

        fun limparErro() {
            _uiState.update { it.copy(errorMessage = null) }
        }
    }
