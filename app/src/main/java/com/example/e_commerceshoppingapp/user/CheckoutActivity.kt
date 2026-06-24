package com.example.e_commerceshoppingapp.user

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.database.AppDatabase
import com.example.e_commerceshoppingapp.model.Order
import com.example.e_commerceshoppingapp.utils.SharedPrefManager
import com.example.e_commerceshoppingapp.utils.ThemeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CheckoutActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var sharedPrefManager: SharedPrefManager
    private var currentUserId: Int = -1
    private var finalTotal = 0.0
    private var orderSummaryString = ""
    private lateinit var tvSuccessMessage: TextView
    private lateinit var btnPlaceOrder: Button
    private lateinit var btnBackToCart: Button
    private lateinit var btnViewOrderHistory: Button
    private lateinit var btnContinueShoppingAfterOrder: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        sharedPrefManager = SharedPrefManager(this)
        ThemeUtils.applyDarkMode(sharedPrefManager.isDarkMode())
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        currentUserId = sharedPrefManager.getUserId()
        database = AppDatabase.getDatabase(this, lifecycleScope)

        val tvSummary = findViewById<TextView>(R.id.tvCheckoutSummary) // Match IDs in activity_checkout.xml
        val tvTotal = findViewById<TextView>(R.id.tvCheckoutTotal)
        tvSuccessMessage = findViewById(R.id.tvCheckoutSuccessMessage)
        btnPlaceOrder = findViewById(R.id.btnPlaceOrderConfirm)
        btnBackToCart = findViewById(R.id.btnBackToCart)
        btnViewOrderHistory = findViewById(R.id.btnViewOrderHistory)
        btnContinueShoppingAfterOrder = findViewById(R.id.btnContinueShoppingAfterOrder)

        // Load current cart items to build order invoice
        lifecycleScope.launch(Dispatchers.IO) {
            val cartItems = database.orderDao().getCartItems(currentUserId)

            var total = 0.0
            val summaryBuilder = StringBuilder()

            for (item in cartItems) {
                total += item.productPrice * item.quantity
                summaryBuilder.append("${item.productName} (x${item.quantity})\n")
            }

            finalTotal = total
            orderSummaryString = summaryBuilder.toString()

            withContext(Dispatchers.Main) {
                tvSummary.text = if (orderSummaryString.isEmpty()) "No items found." else orderSummaryString
                tvTotal.text = "Total Amount: $${String.format("%.2f", finalTotal)}"
            }
        }

        btnPlaceOrder.setOnClickListener {
            if (currentUserId == -1) {
                Toast.makeText(this, "Please log in again before placing an order.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (orderSummaryString.isEmpty()) {
                Toast.makeText(this, "Your checkout is invalid.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            btnPlaceOrder.isEnabled = false
            processOrderCheckout()
        }

        btnBackToCart.setOnClickListener {
            finish()
        }

        btnViewOrderHistory.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        btnContinueShoppingAfterOrder.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun processOrderCheckout() {
        lifecycleScope.launch(Dispatchers.IO) {
            // 1. Get exact current date time
            val dateFormat = SimpleDateFormat("dd-MMM-yyyy HH:mm", Locale.getDefault())
            val currentDateStr = dateFormat.format(Date())

            // 2. Instantiate and save the final Order Entity
            val newOrder = Order(
                userId = currentUserId,
                totalPrice = finalTotal,
                orderDate = currentDateStr,
                itemsSummary = orderSummaryString.trim()
            )
            val orderId = database.orderDao().placeOrder(newOrder)
            if (orderId <= 0L) {
                withContext(Dispatchers.Main) {
                    btnPlaceOrder.isEnabled = true
                    Toast.makeText(this@CheckoutActivity, "Order could not be saved. Please try again.", Toast.LENGTH_LONG).show()
                }
                return@launch
            }

            // 3. Clear the shopping cart completely for this specific user
            database.orderDao().clearCart(currentUserId)

            withContext(Dispatchers.Main) {
                Toast.makeText(this@CheckoutActivity, "Thank you! Order Placed Successfully.", Toast.LENGTH_LONG).show()
                showOrderSuccessActions()
            }
        }
    }

    private fun showOrderSuccessActions() {
        tvSuccessMessage.visibility = View.VISIBLE
        btnPlaceOrder.visibility = View.GONE
        btnBackToCart.visibility = View.GONE
        btnViewOrderHistory.text = "View Profile History"
        btnViewOrderHistory.visibility = View.VISIBLE
        btnContinueShoppingAfterOrder.visibility = View.VISIBLE
    }
}
