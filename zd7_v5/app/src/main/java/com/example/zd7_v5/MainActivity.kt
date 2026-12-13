package com.example.zd7_v5

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var navController: NavController
    private lateinit var toolbar: MaterialToolbar
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        toolbar = findViewById(R.id.toolbar)
        bottomNav = findViewById(R.id.bottomNav)

        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHost.navController
        bottomNav.setupWithNavController(navController)

        toolbar.inflateMenu(R.menu.role_menu)
        toolbar.setOnMenuItemClickListener { item ->
            val prefs = getSharedPreferences("autopark_prefs", Context.MODE_PRIVATE)
            when (item.itemId) {
                R.id.role_dispatcher -> changeRole("Диспетчер")
                R.id.role_driver -> changeRole("Водитель")
                R.id.role_passenger -> changeRole("Пассажир")
                R.id.role_logout -> {
                    prefs.edit().putBoolean("logged_in", false).apply()
                    navController.navigate(R.id.loginFragment)
                    true
                }
                else -> false
            }
        }

        navController.addOnDestinationChangedListener { _, destination, _ ->
            val isLogin = destination.id == R.id.loginFragment
            toolbar.visibility = if (isLogin) View.GONE else View.VISIBLE
            bottomNav.visibility = if (isLogin) View.GONE else View.VISIBLE
            if (!isLogin) {
                toolbar.title = destination.label
                updateSubtitle()
            }
        }
    }

    private fun updateSubtitle() {
        val prefs = getSharedPreferences("autopark_prefs", Context.MODE_PRIVATE)
        val role = prefs.getString("role", "Диспетчер") ?: "Диспетчер"
        val login = prefs.getString("login", "") ?: ""
        toolbar.subtitle = "Режим: $role ($login)"
    }

    private fun changeRole(newRole: String): Boolean {
        val prefs = getSharedPreferences("autopark_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("role", newRole).apply()
        updateSubtitle()
        Toast.makeText(this, "Режим: $newRole", Toast.LENGTH_SHORT).show()

        val currentId = navController.currentDestination?.id
        if (currentId != null && currentId != R.id.loginFragment) {
            navController.popBackStack(currentId, true)
            navController.navigate(currentId)
        }
        return true
    }
}
