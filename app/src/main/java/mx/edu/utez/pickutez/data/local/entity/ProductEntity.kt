package mx.edu.utez.pickutez.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Int = 0,
    @ColumnInfo(name = "nombre")
    val nombre: String,
    @ColumnInfo(name = "tipo")
    val tipo: String,
    @ColumnInfo(name = "descripcion")
    val descripcion: String,
    @ColumnInfo(name = "precio")
    val precio: Double,
    @ColumnInfo(name = "image_filename")
    val imageFilename: String? = null,
    @ColumnInfo(name = "is_deleted")
    val isDeleted: Int = 0, // 0 = activo, 1 = eliminado lógicamente

    // Banderas locales para soporte Offline-First
    @ColumnInfo(name = "is_synced")
    val isSynced: Boolean = true,
    @ColumnInfo(name = "local_image_path")
    val localImagePath: String? = null,
    @ColumnInfo(name = "remote_id")
    val remoteId: Int? = null
)
