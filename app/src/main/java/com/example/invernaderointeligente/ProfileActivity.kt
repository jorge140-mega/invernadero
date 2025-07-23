package com.example.invernaderointeligente

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.compose.ui.tooling.preview.Preview

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        // Configurar Toolbar con botón de regreso
        val toolbar = findViewById<Toolbar>(R.id.toolbarProfile)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Obtener datos del usuario
        val sharedPref = getSharedPreferences("userData", MODE_PRIVATE)
        val name = sharedPref.getString("name", "Nombre no disponible")
        val email = sharedPref.getString("email", "Correo no disponible")

        // Mostrar datos
        val txtName = findViewById<TextView>(R.id.txtProfileName)
        val txtEmail = findViewById<TextView>(R.id.txtProfileEmail)
        txtName.text = "Nombre: $name"
        txtEmail.text = "Correo: $email"
    }

    // Manejar clic en botón de regreso
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
