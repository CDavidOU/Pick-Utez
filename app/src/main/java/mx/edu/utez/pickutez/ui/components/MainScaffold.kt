package mx.edu.utez.pickutez.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import mx.edu.utez.pickutez.data.local.Roles
import mx.edu.utez.pickutez.navigation.AppRoutes

private data class MainTab(val route: String, val label: String, val icon: ImageVector)

private val clientTabs = listOf(
    MainTab(AppRoutes.Menu.route, "Menú", Icons.Default.Restaurant),
    MainTab(AppRoutes.Cart.route, "Pedido", Icons.Default.ShoppingCart),
    MainTab(AppRoutes.Profile.route, "Perfil", Icons.Default.Person)
)

private val staffTabs = listOf(
    MainTab(AppRoutes.Orders.route, "Órdenes", Icons.Default.Receipt),
    MainTab(AppRoutes.Menu.route, "Menú", Icons.Default.Restaurant),
    MainTab(AppRoutes.Profile.route, "Perfil", Icons.Default.Person)
)

/** Scaffold común de las pantallas principales: barra superior + barra inferior según el rol. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    title: String,
    rol: String,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    snackbarHostState: SnackbarHostState,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val tabs = if (rol == Roles.PERSONAL) staffTabs else clientTabs

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text(title) }) },
        bottomBar = {
            NavigationBar {
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = tab.route == currentRoute,
                        onClick = { onNavigate(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        },
        floatingActionButton = floatingActionButton,
        content = content
    )
}
