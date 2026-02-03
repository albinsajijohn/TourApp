package com.manorama.tourapp

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class CompanyDetailsActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var packageList: ArrayList<TourPackage>
    private lateinit var adapter: PackageAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_company_details)

        val companyId = intent.getStringExtra("companyId")

        val nameTv = findViewById<TextView>(R.id.companyNameTitle)
        val locationTv = findViewById<TextView>(R.id.companyLocation)
        val phoneTv = findViewById<TextView>(R.id.companyPhone)

        val recycler = findViewById<RecyclerView>(R.id.packageRecycler)
        recycler.layoutManager = LinearLayoutManager(this)

        packageList = ArrayList()
        adapter = PackageAdapter(packageList) { pack ->
            val intent = Intent(this, PackageDetailsActivity::class.java)
            intent.putExtra("packageId", pack.id)
            startActivity(intent)
        }
        recycler.adapter = adapter

        db = FirebaseFirestore.getInstance()

        // 🔹 Load company info
        db.collection("companies").document(companyId!!).get()
            .addOnSuccessListener { doc ->
                nameTv.text = doc.getString("name")
                locationTv.text = doc.getString("location")
                phoneTv.text = doc.getString("phone")
            }

        // 🔹 Load packages for that company
        db.collection("packages")
            .whereEqualTo("companyId", companyId)
            .get()
            .addOnSuccessListener { result ->
                packageList.clear()
                for (doc in result.documents) {
                    val pack = TourPackage(
                        id = doc.id,
                        companyId = companyId,
                        title = doc.getString("title") ?: "",
                        price = doc.getString("price") ?: "",
                        duration = doc.getString("duration") ?: ""
                    )
                    packageList.add(pack)
                }
                adapter.notifyDataSetChanged()
            }
    }
}
