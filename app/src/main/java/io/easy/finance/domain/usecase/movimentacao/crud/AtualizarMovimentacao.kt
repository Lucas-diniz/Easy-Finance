package io.easy.finance.domain.usecase.movimentacao.crud

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.repository.MovimentacaoRepository
import javax.inject.Inject

class AtualizarMovimentacao
    @Inject
    constructor(
        private val repository: MovimentacaoRepository,
    ) {
        suspend operator fun invoke(movimentacao: Movimentacao) {
            repository.update(movimentacao)
        }
    }
