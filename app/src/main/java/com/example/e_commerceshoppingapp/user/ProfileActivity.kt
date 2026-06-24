package com.example.e_commerceshoppingapp.user

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.adapters.OrderAdapter
import com.example.e_commerceshoppingapp.database.AppDatabase
import com.example.e_commerceshoppingapp.utils.SharedPrefManager
import com.example.e_commerceshoppingapp.utils.ThemeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileActivity : AppCompatActivity() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var database: AppDatabase
    private lateinit var orderAdapter: OrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        sharedPrefManager = SharedPrefManager(this)
        ThemeUtils.applyDarkMode(sharedPrefManager.isDarkMode())
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        database = AppDatabase.getDatabase(this, lifecycleScope)

        val userId = sharedPrefManager.getUserId()
        val username = sharedPrefManager.getUsername().orEmpty().ifBlank { "Shopper" }
        val email = sharedPrefManager.getEmail().orEmpty().ifBlank { "No email saved" }

        val tvTitle = findViewById<TextView>(R.id.tvProfileTitle)
        val tvEmail = findViewById<TextView>(R.id.tvProfileEmail)
        val tvStats = findViewById<TextView>(R.id.tvProfileStats)
        val tvRecommendation = findViewById<TextView>(R.id.tvProfileRecommendation)
        val tvEmpty = findViewById<TextView>(R.id.tvProfileEmpty)
        val rvOrders = findViewById<RecyclerView>(R.id.rvProfileOrders)
        val btnBack = findViewById<Button>(R.id.btnProfileBack)

        tvTitle.text = "$username's profile"
        tvEmail.text = email

        rvOrders.layoutManager = LinearLayoutManager(this)
        orderAdapter = OrderAdapter(this, emptyList())
        rvOrders.adapter = orderAdapter

        btnBack.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val orders = database.orderDao().getOrderHistory(userId)
            val wishlistIds = database.wishlistDao().getProductIds(userId)
            val wishlistProducts = if (wishlistIds.isEmpty()) {
                emptyList()
            } else {
                database.productDao().getProductsByIds(wishlistIds)
            }
            val recommended = wishlistProducts.firstOrNull()?.name
                ?: orders.firstOrNull()?.itemsSummary?.lineSequence()?.firstOrNull()?.substringBefore(" (")
                ?: "Premium Laptop"

            withContext(Dispatchers.Main) {
                tvStats.text = "${orders.size} orders - ${wishlistIds.size} wishlist items"
                tvRecommendation.text = "AI pick: Try $recommended with one of today's flash-sale finds."

                if (orders.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                    rvOrders.visibility = View.GONE
                } else {
                    tvEmpty.visibility = View.GONE
                    rvOrders.visibility = View.VISIBLE
                    orderAdapter.updateData(orders)
                }
            }
        }
    }
}
