package com.manorama.tourapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class AdminLoginActivity : AppCompatActivity() {

    private val adminEmail = "admin@gmail.com"
    private val adminPassword = "admin123"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_login)

        val email = findViewById<EditText>(R.id.adminEmail)
        val password = findViewById<EditText>(R.id.adminPassword)
        val loginBtn = findViewById<Button>(R.id.adminLoginBtn)
        val golog = findViewById<TextView>(R.id.loginnn)

        golog.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        loginBtn.setOnClickListener {
            val inputEmail = email.text.toString().trim()
            val inputPass = password.text.toString().trim()

            if (inputEmail == adminEmail && inputPass == adminPassword) {

                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()

                val intent = Intent(this, AdminPanelActivity::class.java)
                startActivity(intent)
                finish()

            } else {
                Toast.makeText(this, "Invalid Admin Credentials", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
