package io.easy.finance.domain.usecase.movimentacao.crud

import io.easy.finance.domain.repository.MovimentacaoRepository
import javax.inject.Inject

class DeletarMovimentacao
    @Inject
    constructor(
        private val repository: MovimentacaoRepository,
    ) {
        suspend operator fun invoke(movimentacaoId: String) {
            repository.deleteById(movimentacaoId)
        }
    }
