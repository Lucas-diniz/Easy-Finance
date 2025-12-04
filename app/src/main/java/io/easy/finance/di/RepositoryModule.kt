package io.easy.finance.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.easy.finance.data.repository.ContaRepositoryImpl
import io.easy.finance.data.repository.MovimentacaoRecorenteRepositoryImpl
import io.easy.finance.data.repository.MovimentacaoRepositoryImpl
import io.easy.finance.domain.repository.ContaRepository
import io.easy.finance.domain.repository.MovimentacaoRecorenteRepository
import io.easy.finance.domain.repository.MovimentacaoRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindContaRepository(contaRepositoryImpl: ContaRepositoryImpl): ContaRepository

    @Binds
    @Singleton
    abstract fun bindMovimentacaoRepository(
        movimentacaoRepositoryImpl: MovimentacaoRepositoryImpl,
    ): MovimentacaoRepository

    @Binds
    @Singleton
    abstract fun bindMovimentacaoRecorenteRepository(
        movimentacaoRecorenteRepositoryImpl: MovimentacaoRecorenteRepositoryImpl,
    ): MovimentacaoRecorenteRepository
}
