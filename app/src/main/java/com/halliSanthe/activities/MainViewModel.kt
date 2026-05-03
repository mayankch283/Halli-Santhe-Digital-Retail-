package com.halliSanthe.activities

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.halliSanthe.models.Product
import com.halliSanthe.repository.ProductRepository
import com.halliSanthe.utils.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val repository = ProductRepository()

    private val _products = MutableLiveData<Resource<List<Product>>>()
    val products: LiveData<Resource<List<Product>>> = _products

    private val _searchResults = MutableLiveData<Resource<List<Product>>>()
    val searchResults: LiveData<Resource<List<Product>>> = _searchResults

    private var allProducts: List<Product> = emptyList()
    private var currentCategory = "All"
    private var currentSearchQuery = ""
    private var productJob: Job? = null

    init {
        loadProducts()
    }

    fun loadProducts(category: String = "All") {
        currentCategory = category
        currentSearchQuery = ""
        productJob?.cancel()
        productJob = repository.getProducts(if (category == "All") null else category)
            .onEach { resource ->
                if (resource is Resource.Success) {
                    allProducts = resource.data ?: emptyList()
                }
                _products.value = resource
            }
            .launchIn(viewModelScope)
    }

    fun searchProducts(query: String) {
        currentSearchQuery = query
        if (query.isBlank()) {
            _products.value = Resource.Success(allProducts)
            return
        }

        // Search locally if we have all products for current category
        // But if we want global search, we should probably trigger a repo search
        // For this small app, local filter on 'allProducts' is fine if 'allProducts' 
        // contains everything, but loadProducts(category) restricts it.
        
        // FIX: If query is active, ignore current category for global reach
        val filtered = allProducts.filter { product ->
            product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true) ||
                    product.sellerName.contains(query, ignoreCase = true) ||
                    product.village.contains(query, ignoreCase = true)
        }
        _products.value = Resource.Success(filtered)
    }

    fun filterByCategory(category: String) {
        loadProducts(category)
    }

    override fun onCleared() {
        super.onCleared()
        productJob?.cancel()
    }
}
