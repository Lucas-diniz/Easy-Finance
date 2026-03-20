package io.easy.finance.domain.usecase.movimentacao.recorente

import io.easy.finance.domain.entity.MovimentacaoRecorente
import io.easy.finance.domain.entity.Status
import io.easy.finance.domain.repository.MovimentacaoRecorenteRepository
import java.util.UUID
import javax.inject.Inject

class SalvarMovimentacaoRecorenteStatusUseCase
    @Inject
    constructor(
        private val repository: MovimentacaoRecorenteRepository,
    ) {
        suspend operator fun invoke(
            movimentacaoRecorrenteId: String,
            mes: Int,
            ano: Int,
            novoStatus: Status,
        ) {
            repository.salvarMovimentacao(
                MovimentacaoRecorente(
                    id = UUID.randomUUID().toString(),
                    movimentacaoRecorrenteId = movimentacaoRecorrenteId,
                    mes = mes,
                    ano = ano,
                    novoStatus = novoStatus,
                ),
            )
        }
    }
