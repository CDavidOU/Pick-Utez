package mx.edu.utez.pickutez.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import mx.edu.utez.pickutez.data.local.entity.CartItemEntity

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items ORDER BY nombre ASC")
    fun observeCart(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE product_id = :productId LIMIT 1")
    suspend fun getItem(productId: Int): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: CartItemEntity)

    @Query("UPDATE cart_items SET cantidad = :cantidad WHERE product_id = :productId")
    suspend fun updateQuantity(productId: Int, cantidad: Int)

    @Query("DELETE FROM cart_items WHERE product_id = :productId")
    suspend fun deleteItem(productId: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()
}
