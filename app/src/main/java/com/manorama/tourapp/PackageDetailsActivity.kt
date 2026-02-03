package com.manorama.tourapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore

class PackageDetailsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_package_details)

        val packageId = intent.getStringExtra("packageId") ?: return

        db = FirebaseFirestore.getInstance()

        val titleTv = findViewById<TextView>(R.id.titleTv)
        val priceTv = findViewById<TextView>(R.id.priceTv)
        val durationTv = findViewById<TextView>(R.id.durationTv)
        val itineraryTv = findViewById<TextView>(R.id.itineraryTv)
        val contactBtn = findViewById<Button>(R.id.contactBtn)

        db.collection("packages").document(packageId).get()
            .addOnSuccessListener { doc ->

                titleTv.text = doc.getString("title")
                priceTv.text = "₹${doc.getString("price")}"
                durationTv.text = doc.getString("duration")
                itineraryTv.text = doc.get("itinerary").toString().replace(",", "\n")

                val companyId = doc.getString("companyId")

                contactBtn.setOnClickListener {
                    val intent = Intent(this, CompanyDetailsActivity::class.java)
                    intent.putExtra("companyId", companyId)
                    startActivity(intent)
                }
            }
    }
}
