package mx.edu.utez.pickutez.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.edu.utez.pickutez.data.remote.dto.OrderDto
import mx.edu.utez.pickutez.data.repository.OrderStatus
import mx.edu.utez.pickutez.navigation.AppRoutes
import mx.edu.utez.pickutez.ui.components.MainScaffold
import mx.edu.utez.pickutez.ui.viewmodels.OrdersEvent
import mx.edu.utez.pickutez.ui.viewmodels.OrdersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    viewModel: OrdersViewModel,
    rol: String,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var orderToDelete by remember { mutableStateOf<OrderDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is OrdersEvent.ShowMessage) snackbarHostState.showSnackbar(event.message)
        }
    }

    MainScaffold(
        title = "Órdenes",
        rol = rol,
        currentRoute = AppRoutes.Orders.route,
        onNavigate = onNavigate,
        snackbarHostState = snackbarHostState
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refreshOrders,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (state.orders.isEmpty()) {
                    item {
                        Text(
                            "No hay pedidos por ahora. Desliza para actualizar.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else {
                    items(state.orders, key = { it.id }) { order ->
                        OrderCard(
                            order = order,
                            onToggleReady = { viewModel.toggleReady(order) },
                            onDelete = { orderToDelete = order }
                        )
                    }
                }
            }
        }
    }

    orderToDelete?.let { order ->
        AlertDialog(
            onDismissRequest = { orderToDelete = null },
            title = { Text("Eliminar pedido") },
            text = { Text("¿Quieres eliminar el pedido #${order.id}?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteOrder(order.id)
                    orderToDelete = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { orderToDelete = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun OrderCard(
    order: OrderDto,
    onToggleReady: () -> Unit,
    onDelete: () -> Unit
) {
    val total = "%.2f".format(order.total)

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Pedido #${order.id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Checkbox(
                    checked = order.estado == OrderStatus.LISTO,
                    onCheckedChange = { onToggleReady() }
                )
                Text("Listo", style = MaterialTheme.typography.labelMedium)
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar pedido",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            Text(
                "Cliente: ${order.userMatricula}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            order.items.forEach { item ->
                Text("${item.cantidad} x ${item.nombre}", style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                "Pago: ${order.metodoPago}  •  Total: \$$total",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
