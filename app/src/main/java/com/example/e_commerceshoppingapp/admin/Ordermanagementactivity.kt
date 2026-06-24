package com.example.e_commerceshoppingapp.admin

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.database.AppDatabase
import com.example.e_commerceshoppingapp.utils.SharedPrefManager
import com.example.e_commerceshoppingapp.utils.ThemeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OrderManagementActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPrefManager = SharedPrefManager(this)
        ThemeUtils.applyDarkMode(sharedPrefManager.isDarkMode())
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_order_management)

        database = AppDatabase.getDatabase(this, lifecycleScope)

        val lvOrders = findViewById<ListView>(R.id.lvOrders)
        val btnBack = findViewById<Button>(R.id.btnBackFromOrders)

        btnBack.setOnClickListener { finish() }

        lifecycleScope.launch(Dispatchers.IO) {
            val orders = database.orderDao().getAllOrders()
            withContext(Dispatchers.Main) {
                if (orders.isEmpty()) {
                    lvOrders.adapter = ArrayAdapter(
                        this@OrderManagementActivity,
                        android.R.layout.simple_list_item_1,
                        listOf("No orders yet.")
                    )
                } else {
                    val displayList = orders.map {
                        "Order #${it.orderId}  |  User: ${it.userId}  |  $${String.format("%.2f", it.totalPrice)}\n${it.itemsSummary}\n${it.orderDate}"
                    }
                    lvOrders.adapter = ArrayAdapter(
                        this@OrderManagementActivity,
                        android.R.layout.simple_list_item_1,
                        displayList
                    )
                }
            }
        }
    }
}