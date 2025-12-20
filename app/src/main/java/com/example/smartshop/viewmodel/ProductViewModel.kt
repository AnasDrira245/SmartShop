package com.example.smartshop.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartshop.data.Product
import com.example.smartshop.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {
    
    // Expose products as StateFlow for UI
    val products: StateFlow<List<Product>> = repository.allProducts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    // Statistics
    val totalProducts: StateFlow<Int> = repository.totalProductsCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )
    
    val totalStockValue: StateFlow<Double> = repository.totalStockValue
        .map { it ?: 0.0 }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )
    
    init {
        // Initial data refresh
        refreshProducts()
    }
    
    fun refreshProducts() {
        viewModelScope.launch {
            repository.refreshProducts()
        }
    }
    
    fun addProduct(name: String, quantity: String, price: String): Boolean {
        // Validation
        if (name.isBlank()) return false
        
        val qty = quantity.toIntOrNull()
        if (qty == null || qty < 0) return false
        
        val prc = price.toDoubleOrNull()
        if (prc == null || prc <= 0) return false
        
        // Create and save product
        viewModelScope.launch {
            val product = Product(
                name = name.trim(),
                quantity = qty,
                price = prc
            )
            repository.addProduct(product)
        }
        
        return true
    }
    
    fun updateProduct(id: Int, name: String, quantity: String, price: String): Boolean {
        // Validation
        if (name.isBlank()) return false
        
        val qty = quantity.toIntOrNull()
        if (qty == null || qty < 0) return false
        
        val prc = price.toDoubleOrNull()
        if (prc == null || prc <= 0) return false
        
        // Update product
        viewModelScope.launch {
            val product = Product(
                id = id,
                name = name.trim(),
                quantity = qty,
                price = prc
            )
            repository.updateProduct(product)
        }
        
        return true
    }
    
    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }
}
