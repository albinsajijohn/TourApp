package com.manorama.tourapp

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class UserHomeActivity : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: CompanyAdapter
    private lateinit var db: FirebaseFirestore
    private val companyList = ArrayList<Company>()
    private val fullList = ArrayList<Company>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_home)

        recycler = findViewById(R.id.companyRecycler)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = CompanyAdapter(companyList) { company ->
            val intent = Intent(this, CompanyDetailsActivity::class.java)
            intent.putExtra("companyId", company.id)
            startActivity(intent)
        }

        recycler.adapter = adapter

        db = FirebaseFirestore.getInstance()

        fetchCompanies()
        setupSearch()
    }

    private fun setupSearch() {
        val search = findViewById<EditText>(R.id.searchBar)

        search.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                filterList(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun filterList(text: String) {
        companyList.clear()

        if (text.isEmpty()) {
            companyList.addAll(fullList)
        } else {
            val searchText = text.lowercase()
            for (company in fullList) {
                if (company.name.lowercase().contains(searchText) ||
                    company.location.lowercase().contains(searchText)
                ) {
                    companyList.add(company)
                }
            }
        }
        adapter.notifyDataSetChanged()
    }

    private fun fetchCompanies() {
        db.collection("companies")
            .whereEqualTo("approved", true)
            .get()
            .addOnSuccessListener { result ->
                companyList.clear()
                fullList.clear()

                for (doc in result) {
                    val company = Company(
                        id = doc.id,
                        name = doc.getString("name") ?: "",
                        location = doc.getString("location") ?: "",
                        approved = true
                    )
                    companyList.add(company)
                    fullList.add(company)
                }
                adapter.notifyDataSetChanged()
            }
    }
}
