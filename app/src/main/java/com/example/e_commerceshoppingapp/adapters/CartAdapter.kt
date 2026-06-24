package com.example.e_commerceshoppingapp.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.model.CartItem

class CartAdapter(
    private val context: Context,
    private var cartList: List<CartItem>,
    private val onQuantityChanged: (CartItem, Int) -> Unit,
    private val onItemDeleted: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgCartProduct: ImageView = view.findViewById(R.id.imgCartProduct) // Match IDs in item_cart.xml
        val tvCartProductName: TextView = view.findViewById(R.id.tvCartProductName)
        val tvCartProductPrice: TextView = view.findViewById(R.id.tvCartProductPrice)
        val tvCartQuantity: TextView = view.findViewById(R.id.tvCartQuantity)
        val btnMinus: ImageButton = view.findViewById(R.id.btnMinusQuantity)
        val btnPlus: ImageButton = view.findViewById(R.id.btnPlusQuantity)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeleteCartItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartList[position]
        holder.tvCartProductName.text = item.productName
        holder.tvCartProductPrice.text = "$${String.format("%.2f", item.productPrice * item.quantity)}"
        holder.tvCartQuantity.text = item.quantity.toString()

// ADD:
        val imageResId = getProductImageRes(item.productImage)
        holder.imgCartProduct.setImageResource(imageResId)

        holder.btnPlus.setOnClickListener {
            onQuantityChanged(item, item.quantity + 1)
        }

        holder.btnMinus.setOnClickListener {
            if (item.quantity > 1) {
                onQuantityChanged(item, item.quantity - 1)
            }
        }

        holder.btnDelete.setOnClickListener {
            onItemDeleted(item)
        }
    }

    override fun getItemCount(): Int = cartList.size

    fun updateData(newCartItems: List<CartItem>) {
        cartList = newCartItems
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