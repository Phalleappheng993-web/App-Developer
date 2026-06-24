package com.example.e_commerceshoppingapp.admin

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.auth.LoginActivity
import com.example.e_commerceshoppingapp.database.AppDatabase
import com.example.e_commerceshoppingapp.utils.SharedPrefManager
import com.example.e_commerceshoppingapp.utils.ThemeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardActivity : AppCompatActivity() {

    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        sharedPrefManager = SharedPrefManager(this)
        ThemeUtils.applyDarkMode(sharedPrefManager.isDarkMode())
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        // Check admin role
        if (sharedPrefManager.getRole() != "admin") {
            Toast.makeText(this, "Access Denied", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        database = AppDatabase.getDatabase(this, lifecycleScope)

        val tvAdminName = findViewById<TextView>(R.id.tvAdminName)
        val tvTotalProducts = findViewById<TextView>(R.id.tvTotalProducts)
        val tvTotalOrders = findViewById<TextView>(R.id.tvTotalOrders)
        val tvTotalUsers = findViewById<TextView>(R.id.tvTotalUsers)
        val btnManageProducts = findViewById<LinearLayout>(R.id.btnManageProducts)
        val btnManageOrders = findViewById<LinearLayout>(R.id.btnManageOrders)
        val btnManageUsers = findViewById<LinearLayout>(R.id.btnManageUsers)
        val btnAdminLogout = findViewById<Button>(R.id.btnAdminLogout)

        tvAdminName.text = "Welcome, ${sharedPrefManager.getUsername()} 👋"

        loadStats(tvTotalProducts, tvTotalOrders, tvTotalUsers)

        btnManageProducts.setOnClickListener {
            startActivity(Intent(this, ProductManagementActivity::class.java))
        }

        btnManageOrders.setOnClickListener {
            startActivity(Intent(this, OrderManagementActivity::class.java))
        }

        btnManageUsers.setOnClickListener {
            startActivity(Intent(this, UserManagementActivity::class.java))
        }

        btnAdminLogout.setOnClickListener {
            sharedPrefManager.clearSession()
            startActivity(Intent(this, LoginActivity::class.java))
            finishAffinity()
        }
    }

    override fun onResume() {
        super.onResume()
        val tvTotalProducts = findViewById<TextView>(R.id.tvTotalProducts)
        val tvTotalOrders = findViewById<TextView>(R.id.tvTotalOrders)
        val tvTotalUsers = findViewById<TextView>(R.id.tvTotalUsers)
        loadStats(tvTotalProducts, tvTotalOrders, tvTotalUsers)
    }

    private fun loadStats(
        tvProducts: TextView,
        tvOrders: TextView,
        tvUsers: TextView
    ) {
        lifecycleScope.launch(Dispatchers.IO) {
            val totalProducts = database.productDao().getAllProducts().size
            val totalOrders = database.orderDao().getAllOrders().size
            val totalUsers = database.userDao().getAllUsers().size
            withContext(Dispatchers.Main) {
                tvProducts.text = totalProducts.toString()
                tvOrders.text = totalOrders.toString()
                tvUsers.text = totalUsers.toString()
            }
        }
    }
}