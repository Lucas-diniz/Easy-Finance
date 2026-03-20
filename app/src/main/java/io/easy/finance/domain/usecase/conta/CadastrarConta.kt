package io.easy.finance.domain.usecase.conta

import io.easy.finance.domain.entity.Conta
import io.easy.finance.domain.repository.ContaRepository
import javax.inject.Inject

class CadastrarConta
    @Inject
    constructor(
        private val repository: ContaRepository,
    ) {
        suspend operator fun invoke(conta: Conta) {
            repository.cadastrarConta(conta)
        }
    }
