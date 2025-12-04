package io.easy.finance.domain.usecase.movimentacao.crud

import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.repository.MovimentacaoRepository
import io.easy.finance.domain.usecase.movimentacao.recorente.ExpandirMovimentacoesRecorrentesUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import javax.inject.Inject
import kotlin.collections.groupBy

class ObterMovimentacoes
@Inject
constructor(
    private val repository: MovimentacaoRepository,
    private val expandirRecorrentes: ExpandirMovimentacoesRecorrentesUseCase,
) {
    suspend operator fun invoke(): Flow<List<Movimentacao>> {
        return repository.getAllMovimentacoes().map { listaOriginal ->

            val agrupadasPorMes: Map<YearMonth, List<Movimentacao>> = listaOriginal.groupBy { it.mesAno }
            val ordenadaCronologicamente = agrupadasPorMes.keys.sorted()

            val inicio = ordenadaCronologicamente.firstOrNull() ?: YearMonth.now()
            val fim = ordenadaCronologicamente.lastOrNull() ?: YearMonth.now()

            expandirRecorrentes(
                listaOriginal,
                inicio,
                fim
            )
        }
    }
}