package com.faster.finace.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.faster.finace.ui.CryptoDetailScreen
import com.faster.finace.ui.CryptoScreen
import kotlinx.serialization.Serializable

@Serializable
object CryptoListRoute

@Serializable
data class CryptoDetailRoute(
    val symbol: String,
    val name: String
)

@Composable
fun CryptoAppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = CryptoListRoute,
        modifier = modifier
    ) {
        composable<CryptoListRoute> {
            CryptoScreen(
                onCryptoClick = { ticker ->
                    navController.navigate(
                        CryptoDetailRoute(
                            symbol = ticker.symbol,
                            name = ticker.name
                        )
                    )
                }
            )
        }

        composable<CryptoDetailRoute> { backStackEntry ->
            val route: CryptoDetailRoute = backStackEntry.toRoute()
            CryptoDetailScreen(
                symbol = route.symbol,
                name = route.name,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
