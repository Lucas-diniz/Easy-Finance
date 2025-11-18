package io.easy.finance.domain.usecase

import io.easy.finance.domain.repository.MovimentacaoRepository
import javax.inject.Inject

/**
 * Use case responsável por deletar uma movimentação.
 *
 * Segue o princípio Single Responsibility do SOLID, encapsulando
 * a lógica de negócio de deleção de movimentações.
 */
class DeletarMovimentacao
    @Inject
    constructor(
        private val repository: MovimentacaoRepository,
    ) {
        /**
         * Deleta uma movimentação do repositório pelo seu ID.
         *
         * @param movimentacaoId O ID da movimentação a ser deletada
         * @throws Exception se ocorrer algum erro durante a deleção
         */
        suspend operator fun invoke(movimentacaoId: String) {
            repository.deleteById(movimentacaoId)
        }
    }
