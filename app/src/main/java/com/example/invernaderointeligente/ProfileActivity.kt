package com.example.invernaderointeligente

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val sharedPref = getSharedPreferences("userData", MODE_PRIVATE)
        val name = sharedPref.getString("name", "Nombre no disponible")
        val email = sharedPref.getString("email", "Correo no disponible")

        val txtName = findViewById<TextView>(R.id.txtProfileName)
        val txtEmail = findViewById<TextView>(R.id.txtProfileEmail)

        txtName.text = "Nombre: $name"
        txtEmail.text = "Correo: $email"
    }
}
