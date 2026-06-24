package com.example.e_commerceshoppingapp.user

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.database.AppDatabase
import com.example.e_commerceshoppingapp.model.CartItem
import com.example.e_commerceshoppingapp.model.ProductReview
import com.example.e_commerceshoppingapp.model.WishlistItem
import com.example.e_commerceshoppingapp.repository.ProductRepository
import com.example.e_commerceshoppingapp.utils.SharedPrefManager
import com.example.e_commerceshoppingapp.utils.ThemeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var productRepository: ProductRepository
    private lateinit var database: AppDatabase
    private lateinit var sharedPrefManager: SharedPrefManager
    private var productId: Int = -1
    private var currentUserId: Int = -1
    private lateinit var btnWishlist: Button
    private lateinit var tvReviewSummary: TextView
    private lateinit var tvReviewList: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        sharedPrefManager = SharedPrefManager(this)
        ThemeUtils.applyDarkMode(sharedPrefManager.isDarkMode())
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_detail)

        productId = intent.getIntExtra("PRODUCT_ID", -1)
        currentUserId = sharedPrefManager.getUserId()
        database = AppDatabase.getDatabase(this, lifecycleScope)
        productRepository = ProductRepository(database.productDao())

        val imgDetail = findViewById<ImageView>(R.id.imgProductDetail) // Ensure matching IDs in activity_product_detail.xml
        val tvName = findViewById<TextView>(R.id.tvProductDetailName)
        val tvPrice = findViewById<TextView>(R.id.tvProductDetailPrice)
        val tvDesc = findViewById<TextView>(R.id.tvProductDetailDesc)
        btnWishlist = findViewById(R.id.btnWishlistDetail)
        tvReviewSummary = findViewById(R.id.tvReviewSummary)
        tvReviewList = findViewById(R.id.tvReviewList)
        val ratingProduct = findViewById<RatingBar>(R.id.ratingProduct)
        val etReviewComment = findViewById<EditText>(R.id.etReviewComment)
        val btnSubmitReview = findViewById<Button>(R.id.btnSubmitReview)
        val btnAddToCart = findViewById<Button>(R.id.btnAddToCart)
        val btnViewCart = findViewById<Button>(R.id.btnViewCart)
        val btnContinueShopping = findViewById<Button>(R.id.btnContinueShopping)

        btnViewCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        btnContinueShopping.setOnClickListener {
            finish()
        }

        btnWishlist.setOnClickListener {
            toggleWishlist()
        }

        btnSubmitReview.setOnClickListener {
            val rating = ratingProduct.rating.toInt().coerceIn(1, 5)
            val comment = etReviewComment.text.toString().trim().ifBlank { "Loved this drop." }
            submitReview(rating, comment) {
                etReviewComment.text.clear()
            }
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val product = productRepository.getProductById(productId)
            val isWishlisted = database.wishlistDao().isWishlisted(currentUserId, productId)
            product?.let {
                withContext(Dispatchers.Main) {
                    tvName.text = it.name
                    tvPrice.text = "$${it.price}"
                    tvDesc.text = it.description

                    val imageResId = resources.getIdentifier(it.imageName, "drawable", packageName)
                    if (imageResId != 0) imgDetail.setImageResource(imageResId)

                    btnAddToCart.setOnClickListener {
                        addItemToCart(product.id, product.name, product.price, product.imageName)
                    }
                    updateWishlistButton(isWishlisted)
                }
            }
        }
        loadReviews()
    }

    private fun addItemToCart(prodId: Int, name: String, price: Double, image: String) {
        val userId = sharedPrefManager.getUserId()
        if (userId == -1) {
            Toast.makeText(this, "Please re-login to manage cart actions", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val existingItem = database.orderDao().getCartItem(userId, prodId)
            if (existingItem == null) {
                val cartItem = CartItem(
                    userId = userId,
                    productId = prodId,
                    productName = name,
                    productPrice = price,
                    productImage = image,
                    quantity = 1
                )
                database.orderDao().addToCart(cartItem)
            } else {
                database.orderDao().updateCartQuantity(existingItem.id, existingItem.quantity + 1)
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(this@ProductDetailActivity, "Added to cart. You can continue shopping or view cart.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun toggleWishlist() {
        if (currentUserId == -1 || productId == -1) {
            Toast.makeText(this, "Please log in again to use wishlist.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val wishlistDao = database.wishlistDao()
            val isWishlisted = wishlistDao.isWishlisted(currentUserId, productId)
            if (isWishlisted) {
                wishlistDao.remove(currentUserId, productId)
            } else {
                wishlistDao.add(WishlistItem(userId = currentUserId, productId = productId))
            }
            withContext(Dispatchers.Main) {
                updateWishlistButton(!isWishlisted)
                Toast.makeText(
                    this@ProductDetailActivity,
                    if (isWishlisted) "Removed from wishlist" else "Saved to wishlist",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateWishlistButton(isWishlisted: Boolean) {
        btnWishlist.text = if (isWishlisted) "♥ In Wishlist" else "♡ Add to Wishlist"
    }

    private fun submitReview(rating: Int, comment: String, onDone: () -> Unit) {
        if (currentUserId == -1 || productId == -1) {
            Toast.makeText(this, "Please log in again to review products.", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val date = SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault()).format(Date())
            val review = ProductReview(
                userId = currentUserId,
                productId = productId,
                username = sharedPrefManager.getUsername().orEmpty().ifBlank { "Shopper" },
                rating = rating,
                comment = comment,
                createdAt = date
            )
            database.reviewDao().upsert(review)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@ProductDetailActivity, "Review posted", Toast.LENGTH_SHORT).show()
                onDone()
                loadReviews()
            }
        }
    }

    private fun loadReviews() {
        if (productId == -1) return
        lifecycleScope.launch(Dispatchers.IO) {
            val reviews = database.reviewDao().getReviewsForProduct(productId)
            val average = database.reviewDao().getAverageRating(productId) ?: 0.0
            withContext(Dispatchers.Main) {
                tvReviewSummary.text = if (reviews.isEmpty()) {
                    "Reviews: No ratings yet"
                } else {
                    "Reviews: ${String.format("%.1f", average)} / 5 from ${reviews.size} shoppers"
                }
                tvReviewList.text = if (reviews.isEmpty()) {
                    "Be the first to review this product."
                } else {
                    reviews.take(3).joinToString("\n\n") {
                        "${"★".repeat(it.rating)} ${it.username} - ${it.comment} (${it.createdAt})"
                    }
                }
            }
        }
    }
}
