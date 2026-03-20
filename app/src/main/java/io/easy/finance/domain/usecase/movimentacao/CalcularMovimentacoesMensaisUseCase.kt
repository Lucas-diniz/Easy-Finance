package io.easy.finance.domain.usecase.movimentacao

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.entity.MovimentacaoMensal
import io.easy.finance.domain.usecase.movimentacao.recorente.ExpandirMovimentacoesRecorrentesUseCase
import java.time.YearMonth
import javax.inject.Inject

class CalcularMovimentacoesMensaisUseCase
    @Inject
    constructor(
        private val expandirRecorrentes: ExpandirMovimentacoesRecorrentesUseCase,
    ) {
        /**
         * Ao calcular as movimentações com pendente true é calculado a projeção mensal
         * */
        operator fun invoke(
            movimentacoes: List<Movimentacao>,
            pendentes: Boolean,
        ): List<MovimentacaoMensal> {
            val mesAtual = YearMonth.now()

            if (movimentacoes.isEmpty()) {
                return listOf(MovimentacaoMensal.calcularDe(emptyList(), mesAtual, incluirPendentes = pendentes))
            }

            val agrupadasPorMes: Map<YearMonth, List<Movimentacao>> = movimentacoes.groupBy { it.mesAno }
            val ordenadaCronologicamente = agrupadasPorMes.keys.sorted()

            val inicio = ordenadaCronologicamente.firstOrNull() ?: mesAtual
            val fim = ordenadaCronologicamente.lastOrNull() ?: mesAtual

            val agrupadasExpandidas = movimentacoes.groupBy { it.mesAno }

            return generateSequence(inicio) { it.plusMonths(1) }
                .takeWhile { it <= fim }
                .map { yearMonth ->
                    val movimentacoesDoMes = agrupadasExpandidas[yearMonth] ?: emptyList()
                    MovimentacaoMensal.calcularDe(movimentacoesDoMes, yearMonth, incluirPendentes = pendentes)
                }
                .toList()
        }
    }
