package io.easy.finance.domain.usecase.movimentacao

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.usecase.movimentacao.recorente.ExpandirMovimentacoesRecorrentesUseCase
import java.time.YearMonth
import javax.inject.Inject

class FiltrarMovimentacoesPorMesUseCase
    @Inject
    constructor(
        private val expandirRecorrentes: ExpandirMovimentacoesRecorrentesUseCase,
    ) {
        operator fun invoke(
            movimentacoes: List<Movimentacao>,
            mes: Int,
            ano: Int,
        ): List<Movimentacao> {
            val mesAlvo = YearMonth.of(ano, mes)
            val movimentacoesExpandidas = expandirRecorrentes(movimentacoes, mesAlvo, mesAlvo)
            return movimentacoesExpandidas.filter { it.mesAno == mesAlvo }
        }
    }