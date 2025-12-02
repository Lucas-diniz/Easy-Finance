package io.easy.finance.domain.usecase

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.entity.MovimentacaoMensal
import java.time.YearMonth
import javax.inject.Inject

class CalcularMovimentacoesMensaisUseCase
    @Inject
    constructor(
        private val expandirRecorrentes: ExpandirMovimentacoesRecorrentesUseCase,
    ) {
        operator fun invoke(movimentacoes: List<Movimentacao>): List<MovimentacaoMensal> {
            val mesAtual = YearMonth.now()

            if (movimentacoes.isEmpty()) {
                return listOf(MovimentacaoMensal.calcularDe(emptyList(), mesAtual, incluirPendentes = false))
            }

            val agrupadas = movimentacoes.groupBy { it.mesAno }
            val mesesComDados = agrupadas.keys.sorted()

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

            val movimentacoesExpandidas = expandirRecorrentes(movimentacoes, inicio, fim)
            val agrupadasExpandidas = movimentacoesExpandidas.groupBy { it.mesAno }

            return generateSequence(inicio) { it.plusMonths(1) }
                .takeWhile { it <= fim }
                .map { yearMonth ->
                    val movimentacoesDoMes = agrupadasExpandidas[yearMonth] ?: emptyList()
                    MovimentacaoMensal.calcularDe(movimentacoesDoMes, yearMonth, incluirPendentes = false)
                }
                .toList()
        }
    }
