package io.easy.finance.ui.navigation

import kotlinx.serialization.Serializable

/**
 * Sealed interface que representa todas as rotas do aplicativo.
 * Utiliza Kotlin Serialization para type-safe navigation.
 */
sealed interface AppRoute {
    @Serializable
    data object Home : AppRoute

    @Serializable
    data object Conta : AppRoute

    @Serializable
    data class Movimentacao(
        val movimentacaoId: String? = null,
    ) : AppRoute

    @Serializable
    data class DetalheMes(
        val mes: Int,
        val ano: Int,
    ) : AppRoute
}
