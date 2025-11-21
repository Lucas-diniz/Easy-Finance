package io.easy.finance.domain.usecase

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.entity.Tipo
import java.time.YearMonth
import javax.inject.Inject

class CalcularPrevisaoMensalUseCase
    @Inject
    constructor() {
        operator fun invoke(movimentacoes: List<Movimentacao>): List<MovimentacaoMensal> {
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
                    mesAtual.plusMonths(3)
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
    }
