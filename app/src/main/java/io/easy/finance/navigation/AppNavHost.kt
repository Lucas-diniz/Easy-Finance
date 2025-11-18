package io.easy.finance.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import io.easy.finance.ui.conta.ContaScreen
import io.easy.finance.ui.detalhemes.DetalheMesScreen
import io.easy.finance.ui.home.HomeScreen
import io.easy.finance.ui.movimentacao.MovimentacaoScreen

/**
 * NavHost principal do aplicativo.
 * Configura todas as rotas e telas do app usando type-safe navigation.
 *
 * @param navController Controlador de navegação
 * @param modifier Modificador Compose
 * @param startDestination Rota inicial (padrão: Home)
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: AppRoute = AppRoute.Home,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        // Home Screen
        composable<AppRoute.Home> {
            HomeScreen(
                onNavigateToDetalheMes = { mes, ano ->
                    navController.navigate(AppRoute.DetalheMes(mes = mes, ano = ano))
                },
            )
        }

        // Conta Screen
        composable<AppRoute.Conta> {
            ContaScreen()
        }

        // Movimentacao Screen
        composable<AppRoute.Movimentacao> {
            MovimentacaoScreen()
        }

        // Detalhe Mes Screen
        composable<AppRoute.DetalheMes> { backStackEntry ->
            val detalheMesRoute = backStackEntry.toRoute<AppRoute.DetalheMes>()
            DetalheMesScreen(
                mes = detalheMesRoute.mes,
                ano = detalheMesRoute.ano,
            )
        }
    }
}
