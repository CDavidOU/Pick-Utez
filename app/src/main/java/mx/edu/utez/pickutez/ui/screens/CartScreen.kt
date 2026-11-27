package mx.edu.utez.pickutez.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.edu.utez.pickutez.data.local.entity.CartItemEntity
import mx.edu.utez.pickutez.data.repository.PaymentMethod
import mx.edu.utez.pickutez.navigation.AppRoutes
import mx.edu.utez.pickutez.ui.components.MainScaffold
import mx.edu.utez.pickutez.ui.components.ProductImage
import mx.edu.utez.pickutez.ui.viewmodels.CartEvent
import mx.edu.utez.pickutez.ui.viewmodels.CartViewModel

@Composable
fun CartScreen(
    viewModel: CartViewModel,
    rol: String,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            if (event is CartEvent.OrderPlaced) snackbarHostState.showSnackbar(event.message)
        }
    }

    MainScaffold(
        title = "Pedido",
        rol = rol,
        currentRoute = AppRoutes.Cart.route,
        onNavigate = onNavigate,
        snackbarHostState = snackbarHostState
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (state.items.isEmpty()) {
                    item {
                        Text(
                            "Tu pedido está vacío. Agrega productos desde el menú.",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else {
                    items(state.items, key = { it.productId }) { item ->
                        CartItemRow(
                            item = item,
                            onIncrease = { viewModel.increase(item) },
                            onDecrease = { viewModel.decrease(item) },
                            onRemove = { viewModel.remove(item) }
                        )
                    }
                }
            }

            Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Pago:",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "\$%.2f".format(state.total),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    state.errorMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    if (state.isProcessing) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { viewModel.checkout(PaymentMethod.EFECTIVO) },
                                enabled = state.items.isNotEmpty(),
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) { Text("Efectivo") }
                            Button(
                                onClick = { viewModel.checkout(PaymentMethod.TARJETA) },
                                enabled = state.items.isNotEmpty(),
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) { Text("Tarjeta") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItemEntity,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProductImage(
                localImagePath = item.localImagePath,
                imageFilename = item.imageFilename,
                contentDescription = item.nombre,
                modifier = Modifier.size(90.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(item.nombre, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "\$%.2f c/u".format(item.precio),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrease, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Remove, contentDescription = "Quitar uno")
                    }
                    Text("${item.cantidad}", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onIncrease, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Add, contentDescription = "Agregar uno")
                    }
                }
            }
            IconButton(onClick = onRemove) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Quitar del pedido",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
