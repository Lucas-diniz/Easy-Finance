package io.easy.finance.domain.usecase.conta

import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.repository.ContaRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObterContas
    @Inject
    constructor(
        private val repository: ContaRepository,
    ) {
        operator fun invoke(): Flow<List<Conta>> {
            return repository.obterTodasContas()
        }
    }
