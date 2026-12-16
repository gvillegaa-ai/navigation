
package com.example.navigationview

import android.graphics.Color
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView

class MainActivity : AppCompatActivity() {

    private var drawer: DrawerLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Color de la barra de estado
        window.statusBarColor = Color.parseColor("#0F522E")

        drawer = findViewById(R.id.drawer_layout)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        val navView = findViewById<NavigationView>(R.id.nav_view)

        // Configuración de navegación
        val host = supportFragmentManager.findFragmentById(
            R.id.nav_host_fragment
        ) as NavHostFragment

        val navController = host.navController

        val config = AppBarConfiguration(
            setOf(
                R.id.homeFragment,
                R.id.noticiasFragment,
                R.id.revistasFragment,
                R.id.videosFragment,
                R.id.tiktokFragment
            ),
            drawer!!
        )

        // Conectar Toolbar y menú lateral
        NavigationUI.setupWithNavController(
            toolbar,
            navController,
            config
        )

        NavigationUI.setupWithNavController(
            navView,
            navController
        )

        val iconoMenu = androidx.appcompat.content.res.AppCompatResources
            .getDrawable(this, R.drawable.ic_menu)
            ?.mutate()

        toolbar.navigationIcon = iconoMenu
        // COLOR AMARILLO PARA LAS TRES RAYITAS
        val amarilloUTEQ = Color.parseColor("#FDCB45")

        toolbar.setNavigationIconTint(amarilloUTEQ)
        toolbar.navigationIcon?.mutate()?.setTint(amarilloUTEQ)

        // Control del botón de retroceso
        val closeDrawer = object : OnBackPressedCallback(false) {

            override fun handleOnBackPressed() {
                drawer?.closeDrawer(GravityCompat.START)
            }
        }

        onBackPressedDispatcher.addCallback(this, closeDrawer)

        drawer?.addDrawerListener(
            object : DrawerLayout.SimpleDrawerListener() {

                override fun onDrawerSlide(
                    drawerView: android.view.View,
                    slideOffset: Float
                ) {
                    closeDrawer.isEnabled = slideOffset > 0f
                }

                override fun onDrawerClosed(
                    drawerView: android.view.View
                ) {
                    closeDrawer.isEnabled = false
                }
            }
        )

        closeDrawer.isEnabled =
            drawer?.isDrawerVisible(GravityCompat.START) == true

        // Ajuste de espacios para la pantalla
        val content = findViewById<android.view.View>(
            R.id.main_content
        )

        ViewCompat.setOnApplyWindowInsetsListener(content) { v, insets ->

            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )

            v.setPadding(
                bars.left,
                bars.top,
                bars.right,
                bars.bottom
            )

            insets
        }
    }

    // Función para abrir el menú lateral
    fun openDrawer() {
        drawer?.openDrawer(GravityCompat.START)
    }
}
