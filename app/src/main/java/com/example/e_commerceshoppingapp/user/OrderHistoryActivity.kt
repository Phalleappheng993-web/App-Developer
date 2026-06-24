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

class OrderHistoryActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var orderAdapter: OrderAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        sharedPrefManager = SharedPrefManager(this)
        ThemeUtils.applyDarkMode(sharedPrefManager.isDarkMode())
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_history)

        database = AppDatabase.getDatabase(this, lifecycleScope)

        val rvOrders = findViewById<RecyclerView>(R.id.rvOrderHistory) // Match IDs in activity_order_history.xml
        val tvNoOrders = findViewById<TextView>(R.id.tvNoOrdersMessage)
        val btnBackToProducts = findViewById<Button>(R.id.btnBackToProductsFromHistory)

        btnBackToProducts.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        rvOrders.layoutManager = LinearLayoutManager(this)
        orderAdapter = OrderAdapter(this, emptyList())
        rvOrders.adapter = orderAdapter

        val userId = sharedPrefManager.getUserId()

        lifecycleScope.launch(Dispatchers.IO) {
            val history = database.orderDao().getOrderHistory(userId)
            withContext(Dispatchers.Main) {
                if (history.isEmpty()) {
                    tvNoOrders.visibility = View.VISIBLE
                    rvOrders.visibility = View.GONE
                } else {
                    tvNoOrders.visibility = View.GONE
                    rvOrders.visibility = View.VISIBLE
                    orderAdapter.updateData(history)
                }
            }
        }
    }
}
