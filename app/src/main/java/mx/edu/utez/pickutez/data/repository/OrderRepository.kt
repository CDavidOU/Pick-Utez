package mx.edu.utez.pickutez.data.repository

import mx.edu.utez.pickutez.data.local.dao.ProductDao
import mx.edu.utez.pickutez.data.local.entity.CartItemEntity
import mx.edu.utez.pickutez.data.remote.ApiService
import mx.edu.utez.pickutez.data.remote.dto.CreateOrderRequest
import mx.edu.utez.pickutez.data.remote.dto.IdRequest
import mx.edu.utez.pickutez.data.remote.dto.OrderDto
import mx.edu.utez.pickutez.data.remote.dto.OrderItemRequest
import mx.edu.utez.pickutez.data.remote.dto.UpdateOrderStatusWithIdRequest

object PaymentMethod {
    const val EFECTIVO = "EFECTIVO"
    const val TARJETA = "TARJETA"
}

object OrderStatus {
    const val PENDIENTE = "PENDIENTE"
    const val LISTO = "LISTO"
}

class OrderRepository(
    private val apiService: ApiService,
    private val productDao: ProductDao
) {
    suspend fun createOrder(
        userMatricula: String,
        metodoPago: String,
        items: List<CartItemEntity>
    ): Result<OrderDto> {
        return try {
            val request = CreateOrderRequest(
                userMatricula = userMatricula,
                metodoPago = metodoPago,
                total = items.sumOf { it.precio * it.cantidad },
                items = items.map { item ->
                    val remoteId = productDao.getProductById(item.productId)?.remoteId ?: item.productId
                    OrderItemRequest(remoteId, item.nombre, item.precio, item.cantidad)
                }
            )
            val response = apiService.createOrder(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("No se pudo registrar el pedido (HTTP ${response.code()})"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sin conexión: no se pudo enviar el pedido"))
        }
    }

    suspend fun getOrders(): Result<List<OrderDto>> {
        return try {
            val response = apiService.getOrders()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()?.items.orEmpty())
            } else {
                Result.failure(Exception("Error HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Sin conexión: no se pudieron cargar los pedidos"))
        }
    }

    suspend fun updateStatus(orderId: Int, estado: String): Result<Unit> {
        return try {
            val response = apiService.updateOrderStatus(UpdateOrderStatusWithIdRequest(orderId, estado))
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Error HTTP ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Sin conexión: no se pudo actualizar el pedido"))
        }
    }

    suspend fun deleteOrder(orderId: Int): Result<Unit> {
        return try {
            val response = apiService.deleteOrder(IdRequest(orderId))
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Error HTTP ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Sin conexión: no se pudo eliminar el pedido"))
        }
    }
}