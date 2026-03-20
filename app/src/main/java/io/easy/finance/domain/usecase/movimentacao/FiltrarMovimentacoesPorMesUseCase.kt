package io.easy.finance.domain.usecase.movimentacao

import io.easy.finance.domain.entity.Movimentacao
import java.time.YearMonth
import javax.inject.Inject

class FiltrarMovimentacoesPorMesUseCase
    @Inject
    constructor() {
        operator fun invoke(
            movimentacoes: List<Movimentacao>,
            mes: Int,
            ano: Int,
        ): List<Movimentacao> {
            return movimentacoes.filter { it.mesAno == YearMonth.of(ano, mes) }
        }
    }
