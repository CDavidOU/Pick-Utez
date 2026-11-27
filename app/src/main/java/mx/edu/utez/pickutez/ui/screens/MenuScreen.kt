package mx.edu.utez.pickutez.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.edu.utez.pickutez.data.local.Roles
import mx.edu.utez.pickutez.data.local.entity.ProductEntity
import mx.edu.utez.pickutez.navigation.AppRoutes
import mx.edu.utez.pickutez.ui.components.MainScaffold
import mx.edu.utez.pickutez.ui.components.ProductCard
import mx.edu.utez.pickutez.ui.viewmodels.MenuEvent
import mx.edu.utez.pickutez.ui.viewmodels.MenuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    viewModel: MenuViewModel,
    rol: String,
    onNavigate: (String) -> Unit,
    onProductClick: (Int) -> Unit,
    onAddProduct: () -> Unit,
    onEditProduct: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var productToDelete by remember { mutableStateOf<ProductEntity?>(null) }
    val isStaff = rol == Roles.PERSONAL

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is MenuEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    MainScaffold(
        title = "Menú",
        rol = rol,
        currentRoute = AppRoutes.Menu.route,
        onNavigate = onNavigate,
        snackbarHostState = snackbarHostState,
        floatingActionButton = {
            if (isStaff) {
                FloatingActionButton(onClick = onAddProduct) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar producto")
                }
            }
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refreshProducts,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (state.products.isEmpty()) {
                    item {
                        Text(
                            text = if (isStaff)
                                "Aún no hay productos. Presiona + para agregar el primero."
                            else
                                "Aún no hay productos disponibles. Desliza para actualizar.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else {
                    items(state.products, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            onClick = {
                                if (isStaff) onEditProduct(product.id) else onProductClick(product.id)
                            }
                        ) {
                            if (isStaff) {
                                IconButton(onClick = { onEditProduct(product.id) }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                                }
                                IconButton(onClick = { productToDelete = product }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Eliminar",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    productToDelete?.let { product ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Quieres eliminar \"${product.nombre}\" del menú?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteProduct(product.id)
                    productToDelete = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) { Text("Cancelar") }
            }
        )
    }
}
