package io.easy.finance.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.easy.finance.domain.entity.Status
import io.easy.finance.domain.entity.Tipo
import io.easy.finance.domain.usecase.CalcularSaldoConta
import io.easy.finance.domain.usecase.ObterContas
import io.easy.finance.domain.usecase.ObterMovimentacoes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class HomeViewModel
    @Inject
    constructor(
        private val obterContas: ObterContas,
        private val obterMovimentacoes: ObterMovimentacoes,
        private val calcularSaldoConta: CalcularSaldoConta,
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
                val flows = contaIds.map { contaId ->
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

            if (movimentacoes.isEmpty()) {
                val mesAtual = YearMonth.now()
                return listOf(
                    MovimentacaoMensal(
                        mes = mesAtual.monthValue,
                        ano = mesAtual.year,
                        totalEntrada = 0L,
                        totalSaida = 0L,
                        diferenca = 0L,
                    ),
                )
            }

            val agrupadas =
                movimentacoes.groupBy {
                    YearMonth.of(it.data.year, it.data.month)
                }

            val mesAtual = YearMonth.now()
            val mesesComDados = agrupadas.keys.toList().sorted()

            val primeiraMes = mesesComDados.firstOrNull() ?: mesAtual
            val ultimaMes = mesesComDados.lastOrNull() ?: mesAtual

            val inicio = if (primeiraMes < mesAtual.minusMonths(3)) mesAtual.minusMonths(3) else primeiraMes
            val fim =
                if (ultimaMes > mesAtual.plusMonths(3)) {
                    mesAtual.plusMonths(
                        3,
                    )
                } else {
                    ultimaMes.coerceAtLeast(mesAtual)
                }

            val todosMeses = mutableListOf<YearMonth>()
            var mesCorrente = inicio
            while (mesCorrente <= fim) {
                todosMeses.add(mesCorrente)
                mesCorrente = mesCorrente.plusMonths(1)
            }

            return todosMeses.map { yearMonth ->
                val movimentacoesDoMes = agrupadas[yearMonth] ?: emptyList()

                val totalEntrada =
                    movimentacoesDoMes
                        .filter { it.tipo == Tipo.ENTRADA }
                        .filter { it.status == Status.PAGO }
                        .sumOf { it.valor }

                val totalSaida =
                    movimentacoesDoMes
                        .filter { it.tipo == Tipo.SAIDA }
                        .filter { it.status == Status.PAGO }
                        .sumOf { it.valor }

                MovimentacaoMensal(
                    mes = yearMonth.monthValue,
                    ano = yearMonth.year,
                    totalEntrada = totalEntrada,
                    totalSaida = totalSaida,
                    diferenca = totalEntrada - totalSaida,
                )
            }
        }

        fun calcularPrevisaoMensal(): List<MovimentacaoMensal> {
            val movimentacoes = _uiState.value.movimentacoes

            if (movimentacoes.isEmpty()) {
                val mesAtual = YearMonth.now()
                return listOf(
                    MovimentacaoMensal(
                        mes = mesAtual.monthValue,
                        ano = mesAtual.year,
                        totalEntrada = 0L,
                        totalSaida = 0L,
                        diferenca = 0L,
                    ),
                )
            }

            val agrupadas =
                movimentacoes.groupBy {
                    YearMonth.of(it.data.year, it.data.month)
                }

            val mesAtual = YearMonth.now()
            val mesesComDados = agrupadas.keys.toList().sorted()

            val primeiraMes = mesesComDados.firstOrNull() ?: mesAtual
            val ultimaMes = mesesComDados.lastOrNull() ?: mesAtual

            val inicio = if (primeiraMes < mesAtual.minusMonths(3)) mesAtual.minusMonths(3) else primeiraMes
            val fim =
                if (ultimaMes > mesAtual.plusMonths(3)) {
                    mesAtual.plusMonths(
                        3,
                    )
                } else {
                    ultimaMes.coerceAtLeast(mesAtual)
                }

            val todosMeses = mutableListOf<YearMonth>()
            var mesCorrente = inicio
            while (mesCorrente <= fim) {
                todosMeses.add(mesCorrente)
                mesCorrente = mesCorrente.plusMonths(1)
            }

            return todosMeses.map { yearMonth ->
                val movimentacoesDoMes = agrupadas[yearMonth] ?: emptyList()

                // DIFERENÇA: Não filtra por status - inclui TODAS as movimentações (PAGO + PENDENTE)
                val totalEntrada =
                    movimentacoesDoMes
                        .filter { it.tipo == Tipo.ENTRADA }
                        .sumOf { it.valor }

                val totalSaida =
                    movimentacoesDoMes
                        .filter { it.tipo == Tipo.SAIDA }
                        .sumOf { it.valor }

                MovimentacaoMensal(
                    mes = yearMonth.monthValue,
                    ano = yearMonth.year,
                    totalEntrada = totalEntrada,
                    totalSaida = totalSaida,
                    diferenca = totalEntrada - totalSaida,
                )
            }
        }

        fun limparErro() {
            _uiState.update { it.copy(errorMessage = null) }
        }
    }
