package com.halliSanthe.activities

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.halliSanthe.R
import com.halliSanthe.databinding.ActivityProductDetailBinding
import com.halliSanthe.models.Product
import com.halliSanthe.utils.PrefsHelper
import com.halliSanthe.utils.toast
import kotlinx.coroutines.launch

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding
    private lateinit var product: Product

    companion object {
        const val EXTRA_PRODUCT = "extra_product"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        product = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_PRODUCT, Product::class.java)!!
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_PRODUCT)!!
        }

        setupToolbar()
        populateUI()
        setupButtons()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = ""
        binding.toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun populateUI() {
        with(binding) {
            tvProductName.text = product.name
            tvSellerName.text = "by ${product.sellerName}"
            tvVillage.text = product.village
            tvPrice.text = product.priceFormatted()
            tvDescription.text = product.description
            tvCategory.text = "${Product.CATEGORY_EMOJIS[product.category] ?: ""} ${product.category}"
            tvStock.text = product.stockLabel()

            tvStock.setBackgroundResource(
                if (!product.isAvailable) R.drawable.bg_out_of_stock
                else if (product.stockCount <= 3) R.drawable.bg_low_stock
                else R.drawable.bg_in_stock
            )

            if (product.imageUrl.isNotEmpty()) {
                Glide.with(this@ProductDetailActivity)
                    .load(product.imageUrl)
                    .placeholder(R.drawable.ic_product_placeholder)
                    .transition(DrawableTransitionOptions.withCrossFade())
                    .centerCrop()
                    .into(ivProductImage)
            } else {
                ivProductImage.setImageResource(R.drawable.ic_product_placeholder)
            }

            // disable CTA if out of stock
            btnCheckStock.isEnabled = product.isAvailable
            btnCheckStock.alpha = if (product.isAvailable) 1f else 0.5f
        }
    }

    private fun setupButtons() {
        binding.btnCheckStock.setOnClickListener {
            sendStockCheckMessage()
        }

        binding.btnShareProduct.setOnClickListener {
            shareProduct()
        }
    }

    private fun sendStockCheckMessage() {
        val buyerName = PrefsHelper.getUserName(this)
        val message = "Hello ${product.sellerName}! I'm $buyerName, interested in your product " +
                "\"${product.name}\" (${product.priceFormatted()}) listed on Halli-Santhe Digital. " +
                "Is it available?"

        // Try WhatsApp first, fall back to SMS
        try {
            val phone = product.sellerPhone.ifEmpty { "" }
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://wa.me/$phone?text=${Uri.encode(message)}")
            }
            startActivity(intent)
        } catch (e: Exception) {
            val smsIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("sms:${product.sellerPhone}")
                putExtra("sms_body", message)
            }
            startActivity(smsIntent)
        }

        // Also log in Firestore messages
        logMessageInFirestore(message)
    }

    private fun logMessageInFirestore(messageText: String) {
        val userId = PrefsHelper.getUserId()
        val userName = PrefsHelper.getUserName(this)
        if (userId.isEmpty()) return

        val msg = com.halliSanthe.models.Message(
            senderId = userId,
            receiverId = product.sellerId,
            productId = product.id,
            productName = product.name,
            message = messageText,
            senderName = userName,
            receiverName = product.sellerName,
            timestamp = System.currentTimeMillis()
        )

        val repo = com.halliSanthe.repository.MessageRepository()
        lifecycleScope.launch {
            repo.sendMessage(msg)
        }
    }

    private fun shareProduct() {
        val shareText = "Check out \"${product.name}\" by ${product.sellerName} from ${product.village} " +
                "on Halli-Santhe Digital! Price: ${product.priceFormatted()}"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(intent, "Share Product"))
    }
}
