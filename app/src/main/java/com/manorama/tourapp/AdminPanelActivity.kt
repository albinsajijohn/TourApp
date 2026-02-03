package com.manorama.tourapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class AdminPanelActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var recycler: RecyclerView
    private val list = ArrayList<Company>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_panel)

        recycler = findViewById(R.id.adminCompanyRecycler)
        recycler.layoutManager = LinearLayoutManager(this)

        db = FirebaseFirestore.getInstance()

        loadAllCompanies()
    }

    /** Loads ALL companies (approved + pending) */
    private fun loadAllCompanies() {

        db.collection("companies")
            .get()
            .addOnSuccessListener { result ->

                list.clear()

                for (doc in result) {
                    val company = Company(
                        id = doc.id,
                        name = doc.getString("name") ?: "No Name",
                        location = doc.getString("location") ?: "No Location",
                        phone = doc.getString("phone") ?: "No Phone",
                        approved = doc.getBoolean("approved") ?: false
                    )
                    list.add(company)
                }

                recycler.adapter = AdminCompanyAdapter(list)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Error loading: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
