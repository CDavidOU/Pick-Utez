package mx.edu.utez.pickutez.data.repository

import kotlinx.coroutines.flow.Flow
import mx.edu.utez.pickutez.data.local.dao.ProductDao
import mx.edu.utez.pickutez.data.local.entity.ProductEntity
import mx.edu.utez.pickutez.data.remote.ApiService
import mx.edu.utez.pickutez.data.remote.dto.CreateProductRequest
import mx.edu.utez.pickutez.data.remote.dto.IdRequest
import mx.edu.utez.pickutez.data.remote.dto.UpdateProductWithIdRequest
import mx.edu.utez.pickutez.util.ImageUtils

class ProductRepository(
    private val apiService: ApiService,
    private val productDao: ProductDao
) {
    fun observeProducts(): Flow<List<ProductEntity>> = productDao.observeActiveProducts()

    fun observeProductById(productId: Int): Flow<ProductEntity?> =
        productDao.observeProductById(productId)

    suspend fun getProductById(productId: Int): ProductEntity? =
        productDao.getProductById(productId)

    suspend fun refreshProductsFromRemote(): Result<Unit> {
        return try {
            syncPendingProducts()
            val response = apiService.getProducts()
            if (response.isSuccessful && response.body() != null) {
                val remoteList = response.body()?.items.orEmpty()
                for (dto in remoteList) {
                    val existing = productDao.getProductByRemoteId(dto.id)
                    if (existing != null && !existing.isSynced) continue

                    productDao.insertProduct(
                        ProductEntity(
                            id = existing?.id ?: 0,
                            nombre = dto.nombre,
                            tipo = dto.tipo,
                            descripcion = dto.descripcion,
                            precio = dto.precio,
                            imageFilename = dto.imageFilename,
                            isDeleted = 0,
                            isSynced = true,
                            localImagePath = existing?.localImagePath,
                            remoteId = dto.id
                        )
                    )
                }
                val remoteIds = remoteList.map { it.id }.toSet()
                productDao.getSyncedProducts()
                    .filter { it.remoteId !in remoteIds }
                    .forEach { productDao.deleteProductById(it.id) }
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error HTTP ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createProduct(
        nombre: String,
        tipo: String,
        descripcion: String,
        precio: Double,
        localImagePath: String?
    ): Result<Boolean> {
        val localId = productDao.insertProduct(
            ProductEntity(
                nombre = nombre,
                tipo = tipo,
                descripcion = descripcion,
                precio = precio,
                isSynced = false,
                localImagePath = localImagePath
            )
        ).toInt()

        val saved = productDao.getProductById(localId) ?: return Result.success(false)
        return Result.success(syncOne(saved))
    }

    suspend fun updateProduct(
        productId: Int,
        nombre: String,
        tipo: String,
        descripcion: String,
        precio: Double
    ): Result<Boolean> {
        val current = productDao.getProductById(productId)
            ?: return Result.failure(Exception("Producto no encontrado"))
        val updated = current.copy(
            nombre = nombre,
            tipo = tipo,
            descripcion = descripcion,
            precio = precio,
            isSynced = false
        )
        productDao.updateProduct(updated)
        return Result.success(syncOne(updated))
    }

    suspend fun deleteProduct(productId: Int): Result<Unit> {
        val current = productDao.getProductById(productId)
            ?: return Result.failure(Exception("Producto no encontrado"))
        val marked = current.copy(isDeleted = 1, isSynced = false)
        productDao.updateProduct(marked)
        syncOne(marked)
        return Result.success(Unit)
    }

    suspend fun syncPendingProducts(): Int {
        var syncedCount = 0
        for (product in productDao.getUnsyncedProducts()) {
            if (syncOne(product)) syncedCount++
        }
        return syncedCount
    }

    private suspend fun syncOne(product: ProductEntity): Boolean {
        return try {
            val remoteId = product.remoteId
            when {
                product.isDeleted == 1 && remoteId == null -> {
                    productDao.deleteProductById(product.id)
                    true
                }
                product.isDeleted == 1 && remoteId != null -> {
                    val resp = apiService.deleteProduct(IdRequest(remoteId))
                    if (resp.isSuccessful) {
                        productDao.deleteProductById(product.id)
                        true
                    } else false
                }
                remoteId == null -> uploadNewProduct(product)
                else -> {
                    val resp = apiService.updateProduct(
                        UpdateProductWithIdRequest(
                            id = remoteId,
                            nombre = product.nombre,
                            tipo = product.tipo,
                            descripcion = product.descripcion,
                            precio = product.precio
                        )
                    )
                    if (resp.isSuccessful) {
                        productDao.updateProduct(product.copy(isSynced = true))
                        true
                    } else false
                }
            }
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun uploadNewProduct(product: ProductEntity): Boolean {
        val request = CreateProductRequest(
            nombre = product.nombre,
            tipo = product.tipo,
            descripcion = product.descripcion,
            precio = product.precio,
            imagenBase64 = ImageUtils.fileToBase64(product.localImagePath)
        )

        val response = apiService.createProduct(request)

        return if (response.isSuccessful && response.body() != null) {
            val dto = response.body()!!
            productDao.updateProduct(
                product.copy(
                    imageFilename = dto.imageFilename,
                    isSynced = true,
                    remoteId = dto.id
                )
            )
            true
        } else false
    }
}