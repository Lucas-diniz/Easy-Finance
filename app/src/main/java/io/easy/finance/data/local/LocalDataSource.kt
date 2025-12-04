package io.easy.finance.data.local

import io.easy.finance.data.local.dao.ContaDao
import io.easy.finance.data.local.dao.MovimentacaoDao
import io.easy.finance.data.local.dao.MovimentacaoRecorenteDao
import io.easy.finance.data.local.entity.ContaEntity
import io.easy.finance.data.local.entity.MovimentacaoEntity
import io.easy.finance.data.local.entity.MovimentacaoRecorente
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LocalDataSource
    @Inject
    constructor(
        database: AppDatabase,
    ) {
        private val contaDao: ContaDao = database.contaDao()
        private val movimentacaoDao: MovimentacaoDao = database.movimentacaoDao()
        private val movimentacaoRecorenteDao: MovimentacaoRecorenteDao = database.statusOverrideDao()

        suspend fun insertConta(conta: ContaEntity) {
            contaDao.insert(conta)
        }

        fun getAllContas(): Flow<List<ContaEntity>> {
            return contaDao.getAllContas()
        }

        suspend fun getContaById(contaId: String): ContaEntity? {
            return contaDao.getContaById(contaId)
        }

        suspend fun deleteContaById(contaId: String) {
            contaDao.deleteById(contaId)
        }

        suspend fun insertMovimentacao(movimentacao: MovimentacaoEntity) {
            movimentacaoDao.insert(movimentacao)
        }

        suspend fun updateMovimentacao(movimentacao: MovimentacaoEntity) {
            movimentacaoDao.update(movimentacao)
        }

        fun getAllMovimentacoes(): Flow<List<MovimentacaoEntity>> {
            return movimentacaoDao.getAllMovimentacoes()
        }

        suspend fun getMovimentacaoById(movimentacaoId: String): MovimentacaoEntity? {
            return movimentacaoDao.getMovimentacaoById(movimentacaoId)
        }

        fun getMovimentacoesByConta(contaId: String): Flow<List<MovimentacaoEntity>> {
            return movimentacaoDao.getMovimentacoesByConta(contaId)
        }

        fun getMovimentacoesPagasByConta(contaId: String): Flow<List<MovimentacaoEntity>> {
            return movimentacaoDao.getMovimentacoesPagasByConta(contaId)
        }

        suspend fun deleteMovimentacaoById(movimentacaoId: String) {
            movimentacaoDao.deleteById(movimentacaoId)
        }

        suspend fun insertMovimentacaoRecorenteOverride(override: MovimentacaoRecorente) {
            movimentacaoRecorenteDao.insert(override)
        }

        suspend fun getMovimentacaoRecorenteOverride(
            movimentacaoId: String,
            mes: Int,
            ano: Int,
        ): MovimentacaoRecorente? {
            return movimentacaoRecorenteDao.getOverride(movimentacaoId, mes, ano)
        }

        suspend fun deleteMovimentacaoRecorenteOverride(id: String) {
            movimentacaoRecorenteDao.delete(id)
        }

        suspend fun deleteMovimentacaoRecorenteOverridesByMovimentacaoId(movimentacaoId: String) {
            movimentacaoRecorenteDao.deleteByMovimentacaoId(movimentacaoId)
        }
    }
