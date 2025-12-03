package io.easy.finance.domain.usecase

import io.easy.finance.data.local.dao.StatusOverrideDao
import io.easy.finance.domain.entity.Movimentacao
import io.easy.finance.domain.usecase.movimentacao.recorente.ExpandirMovimentacoesRecorrentesUseCase
import java.time.YearMonth
import javax.inject.Inject

class AplicarStatusOverridesUseCase
@Inject
constructor(
    private val statusOverrideDao: StatusOverrideDao,
    private val expandirRecorrentes: ExpandirMovimentacoesRecorrentesUseCase,
) {
    suspend operator fun invoke(
        movimentacoes: List<Movimentacao>,
        mesInicio: YearMonth,
        mesFim: YearMonth,
    ): List<Movimentacao> {
        val expandidas = expandirRecorrentes(movimentacoes, mesInicio, mesFim)

        return expandidas.map { mov ->
            if (mov.isVirtualId()) {
                val idOriginal = mov.extractOriginalId()
                val override = statusOverrideDao.getOverride(idOriginal, mov.data.monthValue, mov.data.year)
                override?.let { mov.copy(status = it.novoStatus) } ?: mov
            } else {
                mov
            }
        }
    }
}
