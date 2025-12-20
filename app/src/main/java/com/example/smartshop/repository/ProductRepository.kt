package com.example.smartshop.repository

import android.util.Log
import com.example.smartshop.data.Product
import com.example.smartshop.data.ProductApi
import com.example.smartshop.data.ProductDao
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val productDao: ProductDao,
    private val api: ProductApi,
    private val firestore: FirebaseFirestore
) {
    
    companion object {
        private const val TAG = "ProductRepository"
        private const val PRODUCTS_COLLECTION = "products"
    }
    
    // Single source of truth: UI observes Room database
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    
    val totalProductsCount: Flow<Int> = productDao.getTotalProductsCount()
    
    val totalStockValue: Flow<Double?> = productDao.getTotalStockValue()
    
    // Fetch products from API and update Room
    suspend fun refreshProducts() {
        try {
            val remoteProducts = api.getProducts()
            productDao.insertAll(remoteProducts)
            Log.d(TAG, "Refreshed ${remoteProducts.size} products from API")
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching products from API: ${e.message}", e)
            // Fallback: try to fetch from Firestore
            try {
                fetchFromFirestore()
            } catch (firestoreError: Exception) {
                Log.e(TAG, "Error fetching from Firestore: ${firestoreError.message}", firestoreError)
            }
        }
    }
    
    // Fetch products from Firestore
    private suspend fun fetchFromFirestore() {
        try {
            val snapshot = firestore.collection(PRODUCTS_COLLECTION).get().await()
            val products = snapshot.documents.mapNotNull { doc ->
                try {
                    Product(
                        id = doc.getLong("id")?.toInt() ?: 0,
                        name = doc.getString("name") ?: "",
                        quantity = doc.getLong("quantity")?.toInt() ?: 0,
                        price = doc.getDouble("price") ?: 0.0
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing Firestore document: ${e.message}")
                    null
                }
            }
            productDao.insertAll(products)
            Log.d(TAG, "Fetched ${products.size} products from Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching from Firestore: ${e.message}", e)
        }
    }
    
    // Add a new product
    suspend fun addProduct(product: Product) {
        // 1. Save to local database first (immediate UI update)
        val productId = productDao.insertProduct(product).toInt()
        val savedProduct = product.copy(id = productId)
        
        // 2. Sync to API (background)
        try {
            api.createProduct(savedProduct)
            Log.d(TAG, "Product synced to API: ${savedProduct.name}")
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing product to API: ${e.message}", e)
        }
        
        // 3. Sync to Firestore (background)
        try {
            firestore.collection(PRODUCTS_COLLECTION)
                .add(savedProduct.toMap())
                .await()
            Log.d(TAG, "Product synced to Firestore: ${savedProduct.name}")
        } catch (e: Exception) {
            Log.e(TAG, "Error syncing product to Firestore: ${e.message}", e)
        }
    }
    
    // Update an existing product
    suspend fun updateProduct(product: Product) {
        // 1. Update local database first
        productDao.updateProduct(product)
        
        // 2. Sync to API
        try {
            api.updateProduct(product.id, product)
            Log.d(TAG, "Product updated in API: ${product.name}")
        } catch (e: Exception) {
            Log.e(TAG, "Error updating product in API: ${e.message}", e)
        }
        
        // 3. Sync to Firestore (find document by ID and update)
        try {
            val snapshot = firestore.collection(PRODUCTS_COLLECTION)
                .whereEqualTo("id", product.id)
                .get()
                .await()
            
            if (!snapshot.isEmpty) {
                val docId = snapshot.documents[0].id
                firestore.collection(PRODUCTS_COLLECTION)
                    .document(docId)
                    .set(product.toMap())
                    .await()
                Log.d(TAG, "Product updated in Firestore: ${product.name}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating product in Firestore: ${e.message}", e)
        }
    }
    
    // Delete a product
    suspend fun deleteProduct(product: Product) {
        // 1. Delete from local database first
        productDao.deleteProduct(product)
        
        // 2. Delete from API
        try {
            api.deleteProduct(product.id)
            Log.d(TAG, "Product deleted from API: ${product.name}")
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting product from API: ${e.message}", e)
        }
        
        // 3. Delete from Firestore
        try {
            val snapshot = firestore.collection(PRODUCTS_COLLECTION)
                .whereEqualTo("id", product.id)
                .get()
                .await()
            
            if (!snapshot.isEmpty) {
                val docId = snapshot.documents[0].id
                firestore.collection(PRODUCTS_COLLECTION)
                    .document(docId)
                    .delete()
                    .await()
                Log.d(TAG, "Product deleted from Firestore: ${product.name}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting product from Firestore: ${e.message}", e)
        }
    }
    
    // Get a single product by ID
    suspend fun getProductById(productId: Int): Product? {
        return productDao.getProductById(productId)
    }
}
