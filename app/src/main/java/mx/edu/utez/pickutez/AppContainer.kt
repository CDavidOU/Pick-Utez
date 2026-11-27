package mx.edu.utez.pickutez

import android.content.Context
import mx.edu.utez.pickutez.data.local.AppDatabase
import mx.edu.utez.pickutez.data.local.UserPreferencesRepository
import mx.edu.utez.pickutez.data.remote.ApiService
import mx.edu.utez.pickutez.data.remote.RetrofitClient
import mx.edu.utez.pickutez.data.repository.AuthRepository
import mx.edu.utez.pickutez.data.repository.CartRepository
import mx.edu.utez.pickutez.data.repository.OrderRepository
import mx.edu.utez.pickutez.data.repository.ProductRepository

class AppContainer(context: Context) {
    private val database = AppDatabase.getInstance(context)
    val userPreferencesRepository = UserPreferencesRepository(context)
    val apiService: ApiService = RetrofitClient.apiService

    val authRepository = AuthRepository(
        apiService = apiService,
        userDao = database.userDao(),
        preferencesRepository = userPreferencesRepository
    )

    val productRepository = ProductRepository(
        apiService = apiService,
        productDao = database.productDao()
    )

    val cartRepository = CartRepository(
        cartDao = database.cartDao()
    )

    val orderRepository = OrderRepository(
        apiService = apiService,
        productDao = database.productDao()
    )
}
