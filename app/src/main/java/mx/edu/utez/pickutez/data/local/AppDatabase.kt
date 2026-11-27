package mx.edu.utez.pickutez.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import mx.edu.utez.pickutez.data.local.dao.CartDao
import mx.edu.utez.pickutez.data.local.dao.ProductDao
import mx.edu.utez.pickutez.data.local.dao.UserDao
import mx.edu.utez.pickutez.data.local.entity.CartItemEntity
import mx.edu.utez.pickutez.data.local.entity.ProductEntity
import mx.edu.utez.pickutez.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        ProductEntity::class,
        CartItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun cartDao(): CartDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pickutez_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
