package io.easy.finance.domain.usecase.movimentacao

import io.easy.finance.domain.entity.Movimentacao
import javax.inject.Inject

class SepararMovimentacoesPorTipoUseCase
    @Inject
    constructor() {
        operator fun invoke(movimentacoes: List<Movimentacao>): Pair<List<Movimentacao>, List<Movimentacao>> =
            movimentacoes.partition { it.isEntrada() }
    }
