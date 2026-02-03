package com.manorama.tourapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AddPackageActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_package)

        val title = findViewById<EditText>(R.id.titleInput)
        val price = findViewById<EditText>(R.id.priceInput)
        val duration = findViewById<EditText>(R.id.durationInput)
        val itinerary = findViewById<EditText>(R.id.itineraryInput)
        val saveBtn = findViewById<Button>(R.id.saveBtn)

        db = FirebaseFirestore.getInstance()

        val uid = FirebaseAuth.getInstance().currentUser!!.uid

        saveBtn.setOnClickListener {

            db.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    val companyId = doc.getString("companyId")!!

                    val itineraryList = itinerary.text.toString().split(";")

                    val map = hashMapOf(
                        "companyId" to companyId,
                        "title" to title.text.toString(),
                        "price" to price.text.toString(),
                        "duration" to duration.text.toString(),
                        "itinerary" to itineraryList
                    )

                    db.collection("packages").add(map)
                        .addOnSuccessListener {
                            Toast.makeText(this, "Package Added!", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                }
        }
    }
}
