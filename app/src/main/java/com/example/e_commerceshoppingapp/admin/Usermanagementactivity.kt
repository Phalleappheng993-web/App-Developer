package com.example.e_commerceshoppingapp.admin

import android.app.AlertDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.e_commerceshoppingapp.R
import com.example.e_commerceshoppingapp.database.AppDatabase
import com.example.e_commerceshoppingapp.model.User
import com.example.e_commerceshoppingapp.utils.SharedPrefManager
import com.example.e_commerceshoppingapp.utils.ThemeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class UserManagementActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private var userList = mutableListOf<User>()
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        sharedPrefManager = SharedPrefManager(this)
        ThemeUtils.applyDarkMode(sharedPrefManager.isDarkMode())
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_management)

        database = AppDatabase.getDatabase(this, lifecycleScope)

        val lvUsers = findViewById<ListView>(R.id.lvUsers)
        val btnBack = findViewById<Button>(R.id.btnBackFromUsers)

        btnBack.setOnClickListener { finish() }

        lvUsers.setOnItemLongClickListener { _, _, position, _ ->
            val user = userList[position]
            val currentAdminId = sharedPrefManager.getUserId()

            if (user.id == currentAdminId) {
                Toast.makeText(this, "Cannot delete your own account", Toast.LENGTH_SHORT).show()
                return@setOnItemLongClickListener true
            }

            AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage("Delete user \"${user.username}\"?")
                .setPositiveButton("Delete") { _, _ ->
                    lifecycleScope.launch(Dispatchers.IO) {
                        database.userDao().deleteUser(user)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@UserManagementActivity, "User Deleted", Toast.LENGTH_SHORT).show()
                            loadUsers(lvUsers)
                        }
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
            true
        }

        loadUsers(lvUsers)
    }

    private fun loadUsers(lvUsers: ListView) {
        lifecycleScope.launch(Dispatchers.IO) {
            val users = database.userDao().getAllUsers()
            withContext(Dispatchers.Main) {
                userList.clear()
                userList.addAll(users)
                if (users.isEmpty()) {
                    lvUsers.adapter = ArrayAdapter(
                        this@UserManagementActivity,
                        android.R.layout.simple_list_item_1,
                        listOf("No users found.")
                    )
                } else {
                    val displayList = users.map {
                        "${it.username}  |  ${it.email}  |  Role: ${it.role}"
                    }
                    lvUsers.adapter = ArrayAdapter(
                        this@UserManagementActivity,
                        android.R.layout.simple_list_item_1,
                        displayList
                    )
                }
            }
        }
    }
}