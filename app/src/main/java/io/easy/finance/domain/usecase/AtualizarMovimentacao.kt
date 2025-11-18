package io.easy.finance.domain.usecase

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.repository.MovimentacaoRepository
import javax.inject.Inject

/**
 * Use case responsável por atualizar uma movimentação existente.
 *
 * Segue o princípio Single Responsibility do SOLID, encapsulando
 * a lógica de negócio de atualização de movimentações.
 */
class AtualizarMovimentacao
    @Inject
    constructor(
        private val repository: MovimentacaoRepository,
    ) {
        /**
         * Atualiza uma movimentação existente no repositório.
         *
         * @param movimentacao A movimentação com os dados atualizados
         * @throws Exception se ocorrer algum erro durante a atualização
         */
        suspend operator fun invoke(movimentacao: Movimentacao) {
            repository.update(movimentacao)
        }
    }
