package com.example.e_commerceshoppingapp.user

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.adapters.ProductAdapter
import com.example.e_commerceshoppingapp.auth.LoginActivity
import com.example.e_commerceshoppingapp.database.AppDatabase
import com.example.e_commerceshoppingapp.model.Product
import com.example.e_commerceshoppingapp.model.WishlistItem
import com.example.e_commerceshoppingapp.repository.ProductRepository
import com.example.e_commerceshoppingapp.utils.SharedPrefManager
import com.example.e_commerceshoppingapp.utils.ThemeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

// ពីមុន: class MainActivity : AppCompatActivity() {
class MainActivity : AppCompatActivity() {

    private lateinit var productRepository: ProductRepository
    private lateinit var productAdapter: ProductAdapter
    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var database: AppDatabase
    private lateinit var tvAiRecommendation: TextView
    private var currentUserId: Int = -1
    private var flashTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        sharedPrefManager = SharedPrefManager(this)
        ThemeUtils.applyDarkMode(sharedPrefManager.isDarkMode())
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        currentUserId = sharedPrefManager.getUserId()
        tvAiRecommendation = findViewById(R.id.tvAiRecommendation)

        // Setup Database and Repository
        database = AppDatabase.getDatabase(this, lifecycleScope)
        productRepository = ProductRepository(database.productDao())

        // Setup RecyclerView (Using a 2-column Grid for products)
        val rvProducts = findViewById<RecyclerView>(R.id.rvProducts) // Ensure matching ID in activity_main.xml
        rvProducts.layoutManager = GridLayoutManager(this, 2)

        productAdapter = ProductAdapter(
            this,
            emptyList(),
            onWishlistClick = { product -> toggleWishlist(product) },
            onProductClick = { selectedProduct ->
                // Open Product Detail Activity on Item Click
                val intent = Intent(this, ProductDetailActivity::class.java).apply {
                    putExtra("PRODUCT_ID", selectedProduct.id)
                }
                startActivity(intent)
            }
        )
        rvProducts.setAdapter(productAdapter)

        // Setup Navigation Actions
        val btnCart = findViewById<ImageButton>(R.id.btnCartHeader)
        btnCart?.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        val btnOrderHistory = findViewById<ImageButton>(R.id.btnOrderHistoryHeader)
        btnOrderHistory?.setOnClickListener {
            startActivity(Intent(this, OrderHistoryActivity::class.java))
        }

        val btnProfile = findViewById<ImageButton>(R.id.btnProfileHeader)
        btnProfile?.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        val btnTheme = findViewById<ImageButton>(R.id.btnThemeHeader)
        btnTheme?.setOnClickListener {
            val nextMode = !sharedPrefManager.isDarkMode()
            sharedPrefManager.setDarkMode(nextMode)
            ThemeUtils.applyDarkMode(nextMode)
            recreate()
        }

        val btnLogout = findViewById<ImageButton>(R.id.btnLogoutHeader)
        btnLogout?.setOnClickListener {
            sharedPrefManager.clearSession()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        startFlashSaleCountdown()
        loadProducts()
    }

    override fun onResume() {
        super.onResume()
        if (::productAdapter.isInitialized) {
            loadProducts()
        }
    }

    override fun onDestroy() {
        flashTimer?.cancel()
        super.onDestroy()
    }

    private fun loadProducts() {
        lifecycleScope.launch(Dispatchers.IO) {
            val products = productRepository.getAllProducts()
            val wishlistIds = database.wishlistDao().getProductIds(currentUserId).toSet()
            val orders = database.orderDao().getOrderHistory(currentUserId)
            val cartItems = database.orderDao().getCartItems(currentUserId)
            withContext(Dispatchers.Main) {
                productAdapter.updateData(products)
                productAdapter.updateWishlistIds(wishlistIds)
                tvAiRecommendation.text = buildRecommendation(products, wishlistIds, orders.flatMap { it.itemsSummary.lines() }, cartItems.map { it.productName })
            }
        }
    }

    private fun toggleWishlist(product: Product) {
        if (currentUserId == -1) {
            Toast.makeText(this, "Please log in again to use wishlist.", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch(Dispatchers.IO) {
            val wishlistDao = database.wishlistDao()
            val isWishlisted = wishlistDao.isWishlisted(currentUserId, product.id)
            if (isWishlisted) {
                wishlistDao.remove(currentUserId, product.id)
            } else {
                wishlistDao.add(WishlistItem(userId = currentUserId, productId = product.id))
            }
            val wishlistIds = wishlistDao.getProductIds(currentUserId).toSet()
            withContext(Dispatchers.Main) {
                productAdapter.updateWishlistIds(wishlistIds)
                Toast.makeText(
                    this@MainActivity,
                    if (isWishlisted) "Removed from wishlist" else "Saved to wishlist",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun startFlashSaleCountdown() {
        val countdown = findViewById<TextView>(R.id.tvFlashCountdown)
        flashTimer = object : CountDownTimer(TimeUnit.MINUTES.toMillis(30), 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(millisUntilFinished)
                val seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) % 60
                countdown.text = "Flash sale ends in ${String.format("%02d:%02d", minutes, seconds)}"
            }

            override fun onFinish() {
                countdown.text = "Flash sale refreshed. New deals are live."
            }
        }.start()
    }

    private fun buildRecommendation(
        products: List<Product>,
        wishlistIds: Set<Int>,
        orderLines: List<String>,
        cartNames: List<String>
    ): String {
        val signalText = (orderLines + cartNames).joinToString(" ").lowercase()
        val wishlistedProducts = products.filter { wishlistIds.contains(it.id) }
        val recommended = when {
            wishlistedProducts.isNotEmpty() -> wishlistedProducts.first()
            "laptop" in signalText || "phone" in signalText -> products.firstOrNull { it.name.contains("Watch", ignoreCase = true) }
            "shoes" in signalText -> products.firstOrNull { it.name.contains("Backpack", ignoreCase = true) }
            else -> products.maxByOrNull { it.stock }
        }
        return recommended?.let { "AI pick for you: ${it.name} pairs with your vibe today." }
            ?: "AI pick for you: Explore the newest drop."
    }
}
