package io.easy.finance.data.repository

import io.easy.finance.data.local.LocalDataSource
import io.easy.finance.data.local.entity.toDomain
import io.easy.finance.data.local.entity.toEntity
import io.easy.finance.domain.entity.MovimentacaoRecorente
import io.easy.finance.domain.repository.MovimentacaoRecorenteRepository
import javax.inject.Inject

class MovimentacaoRecorenteRepositoryImpl
    @Inject
    constructor(
        private val localDataSource: LocalDataSource,
    ) : MovimentacaoRecorenteRepository {
        override suspend fun salvarOverride(override: MovimentacaoRecorente) {
            localDataSource.insertMovimentacaoRecorenteOverride(override.toEntity())
        }

        override suspend fun obterOverride(
            movimentacaoId: String,
            mes: Int,
            ano: Int,
        ): MovimentacaoRecorente? {
            return localDataSource.getMovimentacaoRecorenteOverride(movimentacaoId, mes, ano)?.toDomain()
        }

        override suspend fun deletarOverride(id: String) {
            localDataSource.deleteMovimentacaoRecorenteOverride(id)
        }

        override suspend fun deletarOverridesPorMovimentacao(movimentacaoId: String) {
            localDataSource.deleteMovimentacaoRecorenteOverridesByMovimentacaoId(movimentacaoId)
        }
    }
