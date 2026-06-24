package com.example.e_commerceshoppingapp.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.e_commerceshoppingapp.model.CartItem
import com.example.e_commerceshoppingapp.model.Order
import com.example.e_commerceshoppingapp.model.ProductReview
import com.example.e_commerceshoppingapp.model.Product
import com.example.e_commerceshoppingapp.model.User
import com.example.e_commerceshoppingapp.model.WishlistItem
import kotlinx.coroutines.CoroutineScope

@Database(
    entities = [User::class, Product::class, CartItem::class, Order::class, WishlistItem::class, ProductReview::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
    abstract fun orderDao(): OrderDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun reviewDao(): ReviewDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ecommerce_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(AppDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            seedProducts(db)
            seedAdmin(db)
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            val productCursor = db.query("SELECT COUNT(*) FROM products")
            productCursor.moveToFirst()
            val productCount = productCursor.getInt(0)
            productCursor.close()
            if (productCount == 0) {
                seedProducts(db)
            }
            val adminCursor = db.query("SELECT COUNT(*) FROM users WHERE role = 'admin'")
            adminCursor.moveToFirst()
            val adminCount = adminCursor.getInt(0)
            adminCursor.close()
            if (adminCount == 0) {
                seedAdmin(db)
            }
        }

        private fun seedProducts(db: SupportSQLiteDatabase) {
            db.execSQL("INSERT INTO products (name, description, price, imageName, stock)" +
                    " VALUES ('Premium Laptop', 'High performance laptop for development and gaming.', 999.99, 'product_laptop', 10)")
            db.execSQL("INSERT INTO products (name, description, price, imageName, stock) " +
                    "VALUES ('Smartphone Pro', 'Latest 5G smartphone with stunning OLED display.', 699.99, 'product_phone', 15)")
            db.execSQL("INSERT INTO products (name, description, price, imageName, stock) " +
                    "VALUES ('Running Shoes', 'Comfortable athletic shoes built for endurance.', 89.99, 'product_shoes', 25)")
            db.execSQL("INSERT INTO products (name, description, price, imageName, stock) " +
                    "VALUES ('Classic Leather Watch', 'Elegant analog wristwatch with premium genuine leather band.', 149.99, 'product_watch', 8)")
            db.execSQL("INSERT INTO products (name, description, price, imageName, stock) " +
                    "VALUES ('Travel Backpack', 'Waterproof bag with multiple compartments and laptop sleeve.', 49.99, 'product_bag', 30)")
        }

        private fun seedAdmin(db: SupportSQLiteDatabase) {
            db.execSQL("DELETE FROM users WHERE email = 'admin@shop.com'")
            db.execSQL("INSERT INTO users (username, email, password, role) VALUES ('Admin', 'admin@shop.com', 'admin123', 'admin')")
            android.util.Log.d("DB_SEED", "Admin seeded!")
        }
    }
}