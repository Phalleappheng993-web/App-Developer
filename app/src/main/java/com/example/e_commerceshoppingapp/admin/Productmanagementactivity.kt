package com.example.e_commerceshoppingapp.admin

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.database.AppDatabase
import com.example.e_commerceshoppingapp.model.Product
import com.example.e_commerceshoppingapp.utils.SharedPrefManager
import com.example.e_commerceshoppingapp.utils.ThemeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProductManagementActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var listView: ListView
    private var productList = mutableListOf<Product>()

    override fun onCreate(savedInstanceState: Bundle?) {
        val sharedPrefManager = SharedPrefManager(this)
        ThemeUtils.applyDarkMode(sharedPrefManager.isDarkMode())
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_product_management)

        database = AppDatabase.getDatabase(this, lifecycleScope)
        listView = findViewById(R.id.lvProducts)
        val btnAddProduct = findViewById<Button>(R.id.btnAddProduct)
        val btnBack = findViewById<Button>(R.id.btnBackFromProducts)

        btnBack.setOnClickListener { finish() }

        btnAddProduct.setOnClickListener {
            showProductDialog(null)
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            val product = productList[position]
            showProductDialog(product)
        }

        listView.setOnItemLongClickListener { _, _, position, _ ->
            val product = productList[position]
            AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Delete \"${product.name}\"?")
                .setPositiveButton("Delete") { _, _ -> deleteProduct(product) }
                .setNegativeButton("Cancel", null)
                .show()
            true
        }

        loadProducts()
    }

    private fun loadProducts() {
        lifecycleScope.launch(Dispatchers.IO) {
            val products = database.productDao().getAllProducts()
            withContext(Dispatchers.Main) {
                productList.clear()
                productList.addAll(products)
                val displayList = products.map {
                    "${it.name}  |  $${it.price}  |  Stock: ${it.stock}"
                }
                listView.adapter = ArrayAdapter(
                    this@ProductManagementActivity,
                    android.R.layout.simple_list_item_1,
                    displayList
                )
            }
        }
    }

    private fun showProductDialog(product: Product?) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_product, null)
        val etName = dialogView.findViewById<EditText>(R.id.etProductName)
        val etDesc = dialogView.findViewById<EditText>(R.id.etProductDesc)
        val etPrice = dialogView.findViewById<EditText>(R.id.etProductPrice)
        val etImageName = dialogView.findViewById<EditText>(R.id.etProductImageName)
        val etStock = dialogView.findViewById<EditText>(R.id.etProductStock)

        // Pre-fill if editing
        product?.let {
            etName.setText(it.name)
            etDesc.setText(it.description)
            etPrice.setText(it.price.toString())
            etImageName.setText(it.imageName)
            etStock.setText(it.stock.toString())
        }

        AlertDialog.Builder(this)
            .setTitle(if (product == null) "Add Product" else "Edit Product")
            .setView(dialogView)
            .setPositiveButton(if (product == null) "Add" else "Update") { _, _ ->
                val name = etName.text.toString().trim()
                val desc = etDesc.text.toString().trim()
                val price = etPrice.text.toString().toDoubleOrNull()
                val imageName = etImageName.text.toString().trim()
                val stock = etStock.text.toString().toIntOrNull()

                if (name.isEmpty() || desc.isEmpty() || price == null || imageName.isEmpty() || stock == null) {
                    Toast.makeText(this, "Please fill all fields correctly", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val newProduct = Product(
                    id = product?.id ?: 0,
                    name = name,
                    description = desc,
                    price = price,
                    imageName = imageName,
                    stock = stock
                )

                lifecycleScope.launch(Dispatchers.IO) {
                    database.productDao().upsertProduct(newProduct)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@ProductManagementActivity,
                            if (product == null) "Product Added!" else "Product Updated!",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadProducts()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteProduct(product: Product) {
        lifecycleScope.launch(Dispatchers.IO) {
            database.productDao().deleteProduct(product)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@ProductManagementActivity, "Product Deleted", Toast.LENGTH_SHORT).show()
                loadProducts()
            }
        }
    }
}