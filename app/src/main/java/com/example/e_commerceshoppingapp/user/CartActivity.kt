package com.example.e_commerceshoppingapp.user

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.adapters.CartAdapter
import com.example.e_commerceshoppingapp.database.AppDatabase
import com.example.e_commerceshoppingapp.utils.SharedPrefManager
import com.example.e_commerceshoppingapp.utils.ThemeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CartActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var cartAdapter: CartAdapter
    private lateinit var tvTotalPrice: TextView
    private var currentUserId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        sharedPrefManager = SharedPrefManager(this)
        ThemeUtils.applyDarkMode(sharedPrefManager.isDarkMode())
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        currentUserId = sharedPrefManager.getUserId()
        database = AppDatabase.getDatabase(this, lifecycleScope)

        tvTotalPrice = findViewById(R.id.tvCartTotalPrice) // Match IDs in activity_cart.xml
        val rvCart = findViewById<RecyclerView>(R.id.rvCartItems)
        val btnCheckout = findViewById<Button>(R.id.btnGoToCheckout)
        val btnContinueShopping = findViewById<Button>(R.id.btnContinueShoppingFromCart)

        rvCart.layoutManager = LinearLayoutManager(this)

        cartAdapter = CartAdapter(
            this,
            emptyList(),
            onQuantityChanged = { item, newQuantity -> updateQuantity(item.id, newQuantity) },
            onItemDeleted = { item -> deleteItem(item) }
        )
        rvCart.adapter = cartAdapter

        btnCheckout.setOnClickListener {
            if (cartAdapter.itemCount == 0) {
                Toast.makeText(this, "Your cart is empty!", Toast.LENGTH_SHORT).show()
            } else {
                startActivity(Intent(this, CheckoutActivity::class.java))
            }
        }

        btnContinueShopping.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        loadCartItems()
    }

    private fun loadCartItems() {
        lifecycleScope.launch(Dispatchers.IO) {
            val items = database.orderDao().getCartItems(currentUserId)
            withContext(Dispatchers.Main) {
                cartAdapter.updateData(items)
                calculateTotal(items)
            }
        }
    }

    private fun updateQuantity(cartItemId: Int, newQuantity: Int) {
        lifecycleScope.launch(Dispatchers.IO) {
            database.orderDao().updateCartQuantity(cartItemId, newQuantity)
            loadCartItems() // Refresh UI instantly
        }
    }

    private fun deleteItem(item: com.example.e_commerceshoppingapp.model.CartItem) {
        lifecycleScope.launch(Dispatchers.IO) {
            database.orderDao().removeCartItem(item)
            loadCartItems()
        }
    }

    private fun calculateTotal(items: List<com.example.e_commerceshoppingapp.model.CartItem>) {
        var total = 0.0
        for (item in items) {
            total += item.productPrice * item.quantity
        }
        tvTotalPrice.text = "Total: $${String.format("%.2f", total)}"
    }
}
