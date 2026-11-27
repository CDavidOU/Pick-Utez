package mx.edu.utez.pickutez.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import mx.edu.utez.pickutez.AppContainer
import mx.edu.utez.pickutez.data.local.Roles
import mx.edu.utez.pickutez.ui.screens.AddEditProductScreen
import mx.edu.utez.pickutez.ui.screens.CartScreen
import mx.edu.utez.pickutez.ui.screens.LoginScreen
import mx.edu.utez.pickutez.ui.screens.MenuScreen
import mx.edu.utez.pickutez.ui.screens.OrdersScreen
import mx.edu.utez.pickutez.ui.screens.ProductDetailScreen
import mx.edu.utez.pickutez.ui.screens.ProfileScreen
import mx.edu.utez.pickutez.ui.screens.RegisterScreen
import mx.edu.utez.pickutez.ui.viewmodels.AddEditProductViewModel
import mx.edu.utez.pickutez.ui.viewmodels.AuthViewModel
import mx.edu.utez.pickutez.ui.viewmodels.CartViewModel
import mx.edu.utez.pickutez.ui.viewmodels.MenuViewModel
import mx.edu.utez.pickutez.ui.viewmodels.OrdersViewModel
import mx.edu.utez.pickutez.ui.viewmodels.ProductDetailViewModel
import mx.edu.utez.pickutez.ui.viewmodels.ProfileViewModel

/** Pantalla inicial según el rol: el personal ve los pedidos, el cliente el menú. */
private fun homeRouteFor(rol: String): String =
    if (rol == Roles.PERSONAL) AppRoutes.Orders.route else AppRoutes.Menu.route

@Composable
fun AppNavGraph(appContainer: AppContainer) {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel(factory = simpleFactory {
        AuthViewModel(appContainer.authRepository)
    })
    val session by authViewModel.sessionState.collectAsStateWithLifecycle()

    // Esperar a que DataStore emita el estado inicial de la sesión
    val currentSession = session ?: return
    val rol = currentSession.rol
    val homeRoute = homeRouteFor(rol)
    val startDestination = remember {
        if (currentSession.isLoggedIn) homeRoute else AppRoutes.Login.route
    }

    // Navegación entre pestañas de la barra inferior
    val navigateTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(homeRoute) { inclusive = false }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(AppRoutes.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = { navController.navigate(AppRoutes.Register.route) },
                onLoginSuccess = { loggedRol ->
                    navController.navigate(homeRouteFor(loggedRol)) {
                        popUpTo(AppRoutes.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onRegisterSuccess = { registeredRol ->
                    navController.navigate(homeRouteFor(registeredRol)) {
                        popUpTo(AppRoutes.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.Menu.route) {
            val menuViewModel: MenuViewModel = viewModel(factory = simpleFactory {
                MenuViewModel(appContainer.productRepository)
            })
            MenuScreen(
                viewModel = menuViewModel,
                rol = rol,
                onNavigate = navigateTab,
                onProductClick = { productId ->
                    navController.navigate(AppRoutes.ProductDetail.createRoute(productId))
                },
                onAddProduct = { navController.navigate(AppRoutes.AddEditProduct.createRoute()) },
                onEditProduct = { productId ->
                    navController.navigate(AppRoutes.AddEditProduct.createRoute(productId))
                }
            )
        }

        composable(
            route = AppRoutes.ProductDetail.route,
            arguments = listOf(navArgument("productId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: -1
            val detailViewModel: ProductDetailViewModel = viewModel(factory = simpleFactory {
                ProductDetailViewModel(
                    productId,
                    appContainer.productRepository,
                    appContainer.cartRepository
                )
            })
            ProductDetailScreen(
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.Cart.route) {
            val cartViewModel: CartViewModel = viewModel(factory = simpleFactory {
                CartViewModel(
                    appContainer.cartRepository,
                    appContainer.orderRepository,
                    appContainer.userPreferencesRepository
                )
            })
            CartScreen(
                viewModel = cartViewModel,
                rol = rol,
                onNavigate = navigateTab
            )
        }

        composable(AppRoutes.Orders.route) {
            val ordersViewModel: OrdersViewModel = viewModel(factory = simpleFactory {
                OrdersViewModel(appContainer.orderRepository)
            })
            OrdersScreen(
                viewModel = ordersViewModel,
                rol = rol,
                onNavigate = navigateTab
            )
        }

        composable(AppRoutes.Profile.route) {
            val profileViewModel: ProfileViewModel = viewModel(factory = simpleFactory {
                ProfileViewModel(
                    appContainer.authRepository,
                    appContainer.cartRepository,
                    appContainer.userPreferencesRepository
                )
            })
            ProfileScreen(
                viewModel = profileViewModel,
                rol = rol,
                onNavigate = navigateTab,
                onLoggedOut = {
                    navController.navigate(AppRoutes.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = AppRoutes.AddEditProduct.route,
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("productId") ?: -1
            val addEditViewModel: AddEditProductViewModel = viewModel(factory = simpleFactory {
                AddEditProductViewModel(appContainer.productRepository)
            })
            AddEditProductScreen(
                productId = rawId.takeIf { it > 0 },
                viewModel = addEditViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

private inline fun <reified T : ViewModel> simpleFactory(
    crossinline creator: () -> T
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = creator() as VM
}
