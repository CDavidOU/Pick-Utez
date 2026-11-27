package mx.edu.utez.pickutez.data.remote.dto

import com.google.gson.annotations.SerializedName

data class OrdsListResponse<T>(
    val items: List<T> = emptyList()
)

data class CreateProductRequest(
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val precio: Double,
    @SerializedName("imagen_base64") val imagenBase64: String?
)


// ---------- Auth / Usuario ----------
data class LoginRequest(
    val matricula: String,
    val password: String
)

data class RegisterRequest(
    val matricula: String,
    val nombres: String,
    val apellidos: String,
    val password: String,
    val rol: String
)

data class UserDto(
    val matricula: String,
    val nombres: String,
    val apellidos: String,
    val rol: String?,
    val correo: String?,
    val telefono: String?,
    @SerializedName("created_at") val createdAt: String?
)

data class AuthResponse(
    val success: Boolean,
    val message: String?,
    val user: UserDto?
)

data class UpdateUserRequest(
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val telefono: String
)

// ---------- Productos ----------
data class ProductDto(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val precio: Double,
    @SerializedName("image_filename") val imageFilename: String?
)

data class UpdateProductRequest(
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val precio: Double,
    @SerializedName("imagen_base64") val imagenBase64: String? = null
)

// ---------- Pedidos ----------
data class OrderItemRequest(
    @SerializedName("product_id") val productId: Int,
    val nombre: String,
    val precio: Double,
    val cantidad: Int
)

data class CreateOrderRequest(
    @SerializedName("user_matricula") val userMatricula: String,
    @SerializedName("metodo_pago") val metodoPago: String,
    val total: Double,
    val items: List<OrderItemRequest>
)

data class OrderItemDto(
    @SerializedName("product_id") val productId: Int,
    val nombre: String,
    val precio: Double,
    val cantidad: Int
)

data class OrderDto(
    val id: Int,
    @SerializedName("user_matricula") val userMatricula: String,
    @SerializedName("metodo_pago") val metodoPago: String,
    val total: Double,
    val estado: String,
    @SerializedName("created_at") val createdAt: String?,
    val items: List<OrderItemDto> = emptyList()
)

data class UpdateOrderStatusRequest(
    val estado: String
)
data class IdRequest(val id: Int)
data class UpdateOrderStatusWithIdRequest(val id: Int, val estado: String)
data class UpdateProductWithIdRequest(
    val id: Int,
    val nombre: String,
    val tipo: String,
    val descripcion: String?,
    val precio: Double,
    @SerializedName("imagen_base64") val imagenBase64: String? = null
)

