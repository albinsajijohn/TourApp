package com.manorama.tourapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val email = findViewById<EditText>(R.id.emailInput)
        val password = findViewById<EditText>(R.id.passwordInput)
        val loginButton = findViewById<Button>(R.id.loginBtn)
        val registerText = findViewById<TextView>(R.id.registerText)

        registerText.setOnClickListener {
            startActivity(Intent(this, SignupActivity::class.java))
        }


        loginButton.setOnClickListener {

            val mail = email.text.toString().trim()
            val pass = password.text.toString().trim()

            if (mail.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(mail, pass)
                .addOnSuccessListener {

                    val uid = auth.currentUser!!.uid

                    db.collection("users").document(uid).get()
                        .addOnSuccessListener { doc ->

                            val role = doc.getString("role") ?: ""

                            when (role) {

                                // ---- USER ----
                                "user" -> {
                                    startActivity(Intent(this, UserHomeActivity::class.java))
                                    finish()
                                }

                                // ---- COMPANY (CHECK IN COMPANIES COLLECTION) ----
                                "company" -> {

                                    db.collection("companies").document(uid).get()
                                        .addOnSuccessListener { cDoc ->

                                            val approved = cDoc.getBoolean("approved") ?: false

                                            if (!approved) {
                                                Toast.makeText(
                                                    this,
                                                    "Your account is waiting for admin approval.",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                                return@addOnSuccessListener
                                            }

                                            startActivity(Intent(this, CompanyDashboardActivity::class.java))
                                            finish()
                                        }
                                }

                                // ---- ADMIN ----
                                "admin" -> {
                                    startActivity(Intent(this, AdminPanelActivity::class.java))
                                    finish()
                                }

                                else -> {
                                    Toast.makeText(this, "Invalid role", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Login failed: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
