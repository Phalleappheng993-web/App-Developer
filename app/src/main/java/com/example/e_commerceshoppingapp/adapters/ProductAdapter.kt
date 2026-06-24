package com.example.e_commerceshoppingapp.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.model.Product

class ProductAdapter(
    private val context: Context,
    private var productList: List<Product>,
    private var wishlistIds: Set<Int> = emptySet(),
    private val onWishlistClick: (Product) -> Unit,
    private val onProductClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgProduct: ImageView = view.findViewById(R.id.imgProduct) // Ensure IDs match item_product.xml
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val tvProductPrice: TextView = view.findViewById(R.id.tvProductPrice)
        val tvWishlistHeart: TextView = view.findViewById(R.id.tvWishlistHeart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        holder.tvProductName.text = product.name
        holder.tvProductPrice.text = "$${product.price}"
        holder.tvWishlistHeart.text = if (wishlistIds.contains(product.id)) "♥" else "♡"

        // Dynamically match resource name string to the actual drawable ID
        val imageResId = getProductImageRes(product.imageName)
        holder.imgProduct.setImageResource(imageResId)

        holder.tvWishlistHeart.setOnClickListener {
            onWishlistClick(product)
        }

        holder.itemView.setOnClickListener { onProductClick(product) }
    }

    override fun getItemCount(): Int = productList.size

    fun updateData(newProducts: List<Product>) {
        productList = newProducts
        notifyDataSetChanged()
    }

    fun updateWishlistIds(newWishlistIds: Set<Int>) {
        wishlistIds = newWishlistIds
        notifyDataSetChanged()
    }
    private fun getProductImageRes(imageName: String): Int {
        return when (imageName) {
            "product_laptop" -> R.drawable.product_laptop
            "product_phone"  -> R.drawable.product_phone
            "product_shoes"  -> R.drawable.product_shoes
            "product_watch"  -> R.drawable.product_watch
            "product_bag"    -> R.drawable.product_bag
            else             -> R.drawable.app_logo
        }
    }
}
