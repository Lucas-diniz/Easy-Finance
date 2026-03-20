package io.easy.finance.domain.usecase.movimentacao.crud

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.repository.MovimentacaoRepository
import io.easy.finance.domain.usecase.movimentacao.recorente.ExpandirMovimentacoesRecorrentesUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import javax.inject.Inject

class ObterMovimentacoes
    @Inject
    constructor(
        private val repository: MovimentacaoRepository,
        private val expandirRecorrentes: ExpandirMovimentacoesRecorrentesUseCase,
    ) {
        suspend operator fun invoke(): Flow<List<Movimentacao>> {
            return repository.getAllMovimentacoes().map { listaOriginal ->
                expandirRecorrentes(
                    listaOriginal,
                    YearMonth.of(YearMonth.now().year, 1),
                    YearMonth.of(YearMonth.now().year, 12),
                )
            }
        }
    }
