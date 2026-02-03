package com.manorama.tourapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class SignupActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        auth = FirebaseAuth.getInstance()

        val edtName = findViewById<EditText>(R.id.edtName)
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtPassword = findViewById<EditText>(R.id.edtPassword)
        val rgRole = findViewById<RadioGroup>(R.id.rgRole)
        val rbUser = findViewById<RadioButton>(R.id.rbUser)
        val rbCompany = findViewById<RadioButton>(R.id.rbCompany)
        val edtCompanyName = findViewById<EditText>(R.id.edtCompanyName)
        val edtCompanyPhone = findViewById<EditText>(R.id.edtCompanyPhone)
        val btnSignup = findViewById<Button>(R.id.btnSignup)

        findViewById<TextView>(R.id.tvLogin).setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        rgRole.setOnCheckedChangeListener { _, checkedId ->
            edtCompanyName.visibility =
                if (checkedId == R.id.rbCompany) View.VISIBLE else View.GONE

            edtCompanyPhone.visibility =
                if (checkedId == R.id.rbCompany) View.VISIBLE else View.GONE
        }

        btnSignup.setOnClickListener {
            val name = edtName.text.toString().trim()
            val email = edtEmail.text.toString().trim()
            val pass = edtPassword.text.toString().trim()
            val role = if (rbCompany.isChecked) "company" else "user"

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { t ->
                if (t.isSuccessful) {
                    val uid = auth.currentUser!!.uid

                    val userMap = hashMapOf(
                        "name" to name,
                        "email" to email,
                        "role" to role
                    )

                    db.collection("users").document(uid).set(userMap)
                        .addOnSuccessListener {

                            if (role == "company") {

                                val companyMap = hashMapOf(
                                    "name" to edtCompanyName.text.toString().trim(),
                                    "phone" to edtCompanyPhone.text.toString().trim(),
                                    "ownerUserId" to uid,
                                    "email" to email,
                                    "approved" to false
                                )

                                // ❗ FIX: Use UID as document ID
                                db.collection("companies").document(uid)
                                    .set(companyMap)
                                    .addOnSuccessListener {

                                        // link companyId inside user document
                                        db.collection("users").document(uid)
                                            .update("companyId", uid)

                                        Toast.makeText(
                                            this,
                                            "Registered. Waiting for admin approval.",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        startActivity(Intent(this, LoginActivity::class.java))
                                        finish()
                                    }

                            } else {
                                Toast.makeText(this, "Registered successful", Toast.LENGTH_LONG)
                                    .show()
                                startActivity(Intent(this, LoginActivity::class.java))
                                finish()
                            }
                        }
                } else {
                    Toast.makeText(
                        this,
                        "Signup failed: ${t.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
