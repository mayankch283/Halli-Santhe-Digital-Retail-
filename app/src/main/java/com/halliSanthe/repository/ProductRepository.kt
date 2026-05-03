package com.halliSanthe.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.halliSanthe.models.Product
import com.halliSanthe.utils.Resource
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.io.File

class ProductRepository {

    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val productsRef = db.collection(Product.COLLECTION)

    fun getProducts(category: String? = null): Flow<Resource<List<Product>>> = callbackFlow {
        trySend(Resource.Loading())

        val query: Query = if (category != null && category != "All") {
            productsRef
                .whereEqualTo(Product.FIELD_CATEGORY, category)
                .whereEqualTo(Product.FIELD_IS_AVAILABLE, true)
                .orderBy(Product.FIELD_CREATED_AT, Query.Direction.DESCENDING)
        } else {
            productsRef
                .whereEqualTo(Product.FIELD_IS_AVAILABLE, true)
                .orderBy(Product.FIELD_CREATED_AT, Query.Direction.DESCENDING)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error(error.message ?: "Unknown error"))
                return@addSnapshotListener
            }
            val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
            trySend(Resource.Success(products))
        }

        awaitClose { listener.remove() }
    }

    fun searchProducts(query: String): Flow<Resource<List<Product>>> = callbackFlow {
        trySend(Resource.Loading())

        val listener = productsRef
            .orderBy(Product.FIELD_NAME)
            .startAt(query)
            .endAt(query + "\uf8ff")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Search failed"))
                    return@addSnapshotListener
                }
                val products = snapshot?.toObjects(Product::class.java) ?: emptyList()
                trySend(Resource.Success(products))
            }

        awaitClose { listener.remove() }
    }

    suspend fun getProductById(productId: String): Resource<Product> {
        return try {
            val doc = productsRef.document(productId).get().await()
            val product = doc.toObject(Product::class.java)
            if (product != null) Resource.Success(product)
            else Resource.Error("Product not found")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch product")
        }
    }

    suspend fun uploadProduct(product: Product, imageFile: File?): Resource<String> {
        return try {
            var imageUrl = ""
            if (imageFile != null && imageFile.exists()) {
                val imageRef = storage.reference
                    .child("products/${System.currentTimeMillis()}_${imageFile.name}")
                imageRef.putFile(android.net.Uri.fromFile(imageFile)).await()
                imageUrl = imageRef.downloadUrl.await().toString()
            }

            val productWithImage = product.copy(imageUrl = imageUrl)
            val docRef = productsRef.add(productWithImage).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to upload product")
        }
    }

    suspend fun getSellerProducts(sellerId: String): Resource<List<Product>> {
        return try {
            val snapshot = productsRef
                .whereEqualTo(Product.FIELD_SELLER_ID, sellerId)
                .orderBy(Product.FIELD_CREATED_AT, Query.Direction.DESCENDING)
                .get()
                .await()
            val products = snapshot.toObjects(Product::class.java)
            Resource.Success(products)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch your products")
        }
    }

    suspend fun deleteProduct(productId: String): Resource<Unit> {
        return try {
            productsRef.document(productId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete product")
        }
    }
}
