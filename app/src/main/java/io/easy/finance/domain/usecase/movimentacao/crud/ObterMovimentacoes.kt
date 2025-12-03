package io.easy.finance.domain.usecase.movimentacao.crud

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.repository.MovimentacaoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObterMovimentacoes
    @Inject
    constructor(
        private val repository: MovimentacaoRepository,
    ) {
        operator fun invoke(): Flow<List<Movimentacao>> {
            return repository.getAllMovimentacoes()
        }
    }