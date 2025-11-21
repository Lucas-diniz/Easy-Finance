package io.easy.finance.domain.usecase

import io.easy.finance.domain.entity.Movimentacao
import javax.inject.Inject

class FiltrarMovimentacoesPorMesUseCase
    @Inject
    constructor() {
        operator fun invoke(
            movimentacoes: List<Movimentacao>,
            mes: Int,
            ano: Int,
        ): List<Movimentacao> {
            return movimentacoes.filter {
                it.data.monthValue == mes && it.data.year == ano
            }
        }
    }
