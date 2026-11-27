package mx.edu.utez.pickutez.data.repository

import kotlinx.coroutines.flow.Flow
import mx.edu.utez.pickutez.data.local.dao.CartDao
import mx.edu.utez.pickutez.data.local.entity.CartItemEntity
import mx.edu.utez.pickutez.data.local.entity.ProductEntity

class CartRepository(
    private val cartDao: CartDao
) {
    fun observeCart(): Flow<List<CartItemEntity>> = cartDao.observeCart()

    suspend fun addProduct(product: ProductEntity, cantidad: Int = 1) {
        val existing = cartDao.getItem(product.id)
        if (existing != null) {
            cartDao.updateQuantity(product.id, existing.cantidad + cantidad)
        } else {
            cartDao.upsertItem(
                CartItemEntity(
                    productId = product.id,
                    nombre = product.nombre,
                    precio = product.precio,
                    cantidad = cantidad,
                    imageFilename = product.imageFilename,
                    localImagePath = product.localImagePath
                )
            )
        }
    }

    suspend fun changeQuantity(productId: Int, newQuantity: Int) {
        if (newQuantity <= 0) cartDao.deleteItem(productId)
        else cartDao.updateQuantity(productId, newQuantity)
    }

    suspend fun removeItem(productId: Int) = cartDao.deleteItem(productId)

    suspend fun clear() = cartDao.clearCart()
}
