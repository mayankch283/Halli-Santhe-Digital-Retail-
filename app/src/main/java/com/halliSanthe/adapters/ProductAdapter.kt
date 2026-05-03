package com.halliSanthe.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.halliSanthe.R
import com.halliSanthe.databinding.ItemProductBinding
import com.halliSanthe.models.Product

class ProductAdapter(
    private val onProductClick: (Product) -> Unit
) : ListAdapter<Product, ProductAdapter.ProductViewHolder>(ProductDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ProductViewHolder(
        private val binding: ItemProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(product: Product) {
            with(binding) {
                tvProductName.text = product.name
                tvSellerName.text = product.sellerName
                tvPrice.text = product.priceFormatted()
                tvCategory.text = "${Product.CATEGORY_EMOJIS[product.category] ?: ""} ${product.category}"
                tvStock.text = product.stockLabel()

                tvStock.setBackgroundResource(
                    if (!product.isAvailable) R.drawable.bg_out_of_stock
                    else if (product.stockCount <= 3) R.drawable.bg_low_stock
                    else R.drawable.bg_in_stock
                )

                if (product.imageUrl.isNotEmpty()) {
                    Glide.with(root.context)
                        .load(product.imageUrl)
                        .placeholder(R.drawable.ic_product_placeholder)
                        .transition(DrawableTransitionOptions.withCrossFade())
                        .centerCrop()
                        .into(ivProductImage)
                } else {
                    ivProductImage.setImageResource(R.drawable.ic_product_placeholder)
                    // Show category emoji background for products without image
                    tvCategoryEmoji.text = Product.CATEGORY_EMOJIS[product.category] ?: "🎁"
                }

                root.setOnClickListener { onProductClick(product) }
            }
        }
    }

    class ProductDiffCallback : DiffUtil.ItemCallback<Product>() {
        override fun areItemsTheSame(oldItem: Product, newItem: Product) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Product, newItem: Product) = oldItem == newItem
    }
}
