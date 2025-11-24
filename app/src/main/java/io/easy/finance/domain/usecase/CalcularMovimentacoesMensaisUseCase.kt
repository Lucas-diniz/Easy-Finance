package io.easy.finance.domain.usecase

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.entity.Status
import io.easy.finance.domain.entity.Tipo
import java.time.YearMonth
import javax.inject.Inject

data class MovimentacaoMensal(
    val mes: Int,
    val ano: Int,
    val totalEntrada: Long,
    val totalSaida: Long,
    val diferenca: Long,
)

class CalcularMovimentacoesMensaisUseCase
    @Inject
    constructor(
        private val expandirRecorrentes: ExpandirMovimentacoesRecorrentesUseCase,
    ) {
        operator fun invoke(movimentacoes: List<Movimentacao>): List<MovimentacaoMensal> {
            val mesAtual = YearMonth.now()

            if (movimentacoes.isEmpty()) {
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

            // Calcular range de meses antes de expandir
            val agrupadas =
                movimentacoes.groupBy {
                    YearMonth.of(it.data.year, it.data.month)
                }

            val mesesComDados = agrupadas.keys.toList().sorted()

            val primeiraMes = mesesComDados.firstOrNull() ?: mesAtual
            val ultimaMes = mesesComDados.lastOrNull() ?: mesAtual

            val inicio = if (primeiraMes < mesAtual.minusMonths(3)) mesAtual.minusMonths(3) else primeiraMes
            val fim =
                if (ultimaMes > mesAtual.plusMonths(3)) {
                    mesAtual.plusMonths(3)
                } else {
                    ultimaMes.coerceAtLeast(mesAtual)
                }

            // EXPANDIR MOVIMENTAÇÕES RECORRENTES
            val movimentacoesExpandidas = expandirRecorrentes(movimentacoes, inicio, fim)

            // Reagrupar com as movimentações expandidas
            val agrupadasExpandidas =
                movimentacoesExpandidas.groupBy {
                    YearMonth.of(it.data.year, it.data.month)
                }

            val todosMeses = mutableListOf<YearMonth>()
            var mesCorrente = inicio
            while (mesCorrente <= fim) {
                todosMeses.add(mesCorrente)
                mesCorrente = mesCorrente.plusMonths(1)
            }

            return todosMeses.map { yearMonth ->
                val movimentacoesDoMes = agrupadasExpandidas[yearMonth] ?: emptyList()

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
    }
