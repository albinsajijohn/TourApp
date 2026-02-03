package com.manorama.tourapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CompanyDashboardActivity : AppCompatActivity() {

    private lateinit var db: FirebaseFirestore
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: PackageAdapter
    private val packageList = ArrayList<TourPackage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_company_dashboard)

        val addBtn = findViewById<Button>(R.id.addPackageBtn)
        recycler = findViewById(R.id.companyPackageRecycler)

        recycler.layoutManager = LinearLayoutManager(this)

        adapter = PackageAdapter(packageList) { pack ->
            val intent = Intent(this, PackageDetailsActivity::class.java)
            intent.putExtra("packageId", pack.id)
            startActivity(intent)
        }

        recycler.adapter = adapter

        db = FirebaseFirestore.getInstance()

        val uid = FirebaseAuth.getInstance().currentUser!!.uid

        // Get company ID for logged-in user
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val companyId = doc.getString("companyId")
                if (companyId != null) loadPackages(companyId)
            }

        addBtn.setOnClickListener {
            startActivity(Intent(this, AddPackageActivity::class.java))
        }
    }

    private fun loadPackages(companyId: String) {
        db.collection("packages")
            .whereEqualTo("companyId", companyId)
            .get()
            .addOnSuccessListener { result ->
                packageList.clear()
                for (doc in result) {
                    packageList.add(
                        TourPackage(
                            id = doc.id,
                            companyId = companyId,
                            title = doc.getString("title")!!,
                            price = doc.getString("price")!!,
                            duration = doc.getString("duration")!!
                        )
                    )
                }
                adapter.notifyDataSetChanged()
            }
    }
}
