package mx.edu.utez.pickutez.navigation

sealed class AppRoutes(val route: String) {
    data object Login : AppRoutes("login")
    data object Register : AppRoutes("register")
    data object Menu : AppRoutes("menu")
    data object Cart : AppRoutes("cart")
    data object Orders : AppRoutes("orders")
    data object Profile : AppRoutes("profile")

    data object ProductDetail : AppRoutes("product_detail/{productId}") {
        fun createRoute(productId: Int): String = "product_detail/$productId"
    }

    data object AddEditProduct : AppRoutes("add_edit_product?productId={productId}") {
        fun createRoute(productId: Int? = null): String =
            if (productId != null) "add_edit_product?productId=$productId" else "add_edit_product"
    }
}
