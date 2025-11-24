package io.easy.finance.domain.usecase

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.entity.Tipo
import javax.inject.Inject

class SepararMovimentacoesPorTipoUseCase
    @Inject
    constructor() {
        operator fun invoke(movimentacoes: List<Movimentacao>): Pair<List<Movimentacao>, List<Movimentacao>> {
            val entradas = movimentacoes.filter { it.tipo == Tipo.ENTRADA }
            val saidas = movimentacoes.filter { it.tipo == Tipo.SAIDA }

            return Pair(entradas, saidas)
        }
    }
