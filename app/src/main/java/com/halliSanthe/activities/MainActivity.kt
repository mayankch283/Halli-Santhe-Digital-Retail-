package com.halliSanthe.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.chip.Chip
import com.halliSanthe.R
import com.halliSanthe.adapters.ProductAdapter
import com.halliSanthe.databinding.ActivityMainBinding
import com.halliSanthe.models.Product
import com.halliSanthe.utils.Resource
import com.halliSanthe.utils.hide
import com.halliSanthe.utils.show
import com.halliSanthe.utils.toast

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var productAdapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupCategoryChips()
        setupSearch()
        setupBottomNav()
        observeProducts()
        setupSwipeRefresh()
        
        binding.bottomNav.selectedItemId = R.id.nav_home
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter { product ->
            val intent = Intent(this, ProductDetailActivity::class.java)
            intent.putExtra(ProductDetailActivity.EXTRA_PRODUCT, product)
            startActivity(intent)
        }

        binding.rvProducts.apply {
            adapter = productAdapter
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            setHasFixedSize(true)
        }
    }

    private fun setupCategoryChips() {
        Product.CATEGORIES.forEach { category ->
            val chip = Chip(this).apply {
                text = if (category == "All") category
                else "${Product.CATEGORY_EMOJIS[category] ?: ""} $category"
                isCheckable = true
                isChecked = category == "All"
                setChipBackgroundColorResource(R.color.chip_background_selector)
                setTextColor(resources.getColorStateList(R.color.chip_text_selector, theme))
                chipStrokeWidth = 1f
                setChipStrokeColorResource(R.color.saffron_light)
            }
            chip.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    viewModel.filterByCategory(category)
                }
            }
            binding.cgCategories.addView(chip)
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                viewModel.searchProducts(s.toString())
            }
        })

        binding.ivClearSearch.setOnClickListener {
            binding.etSearch.text?.clear()
        }
    }

    private fun setupBottomNav() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_sell -> {
                    startActivity(Intent(this, UploadProductActivity::class.java))
                    false
                }
                R.id.nav_messages -> {
                    startActivity(Intent(this, MessagesActivity::class.java))
                    false
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    false
                }
                else -> false
            }
        }
    }

    private fun observeProducts() {
        viewModel.products.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.swipeRefresh.isRefreshing = false
                    binding.emptyState.root.hide()
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    binding.swipeRefresh.isRefreshing = false
                    val products = resource.data ?: emptyList()
                    if (products.isEmpty()) {
                        binding.rvProducts.hide()
                        binding.emptyState.root.show()
                    } else {
                        binding.rvProducts.show()
                        binding.emptyState.root.hide()
                        productAdapter.submitList(products)
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.swipeRefresh.isRefreshing = false
                    toast(resource.message ?: "Failed to load products")
                }
            }
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(R.color.saffron)
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadProducts()
        }
    }
}
