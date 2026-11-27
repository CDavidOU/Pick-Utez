package mx.edu.utez.pickutez.data.remote

import mx.edu.utez.pickutez.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/users/{matricula}")
    suspend fun updateUser(
        @Path("matricula") matricula: String,
        @Body request: UpdateUserRequest
    ): Response<AuthResponse>

    @GET("api/products")
    suspend fun getProducts(): Response<OrdsListResponse<ProductDto>>

    @POST("api/products")
    suspend fun createProduct(@Body request: CreateProductRequest): Response<ProductDto>

    @POST("api/products/update")
    suspend fun updateProduct(@Body request: UpdateProductWithIdRequest): Response<ProductDto>

    @POST("api/products/delete")
    suspend fun deleteProduct(@Body request: IdRequest): Response<Unit>

    @POST("api/orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<OrderDto>

    @GET("api/orders")
    suspend fun getOrders(): Response<OrdsListResponse<OrderDto>>

    @POST("api/orders/status")
    suspend fun updateOrderStatus(@Body request: UpdateOrderStatusWithIdRequest): Response<OrderDto>

    @POST("api/orders/delete")
    suspend fun deleteOrder(@Body request: IdRequest): Response<Unit>
}