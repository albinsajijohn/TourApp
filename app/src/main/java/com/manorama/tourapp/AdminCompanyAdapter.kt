package com.manorama.tourapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class AdminCompanyAdapter(
    private val items: ArrayList<Company>
) : RecyclerView.Adapter<AdminCompanyAdapter.Holder>() {

    private val db = FirebaseFirestore.getInstance()

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTv: TextView = itemView.findViewById(R.id.companyName)
        val phoneTv: TextView = itemView.findViewById(R.id.companyPhone)
        val statusTv: TextView = itemView.findViewById(R.id.companyStatus)
        val approveBtn: Button = itemView.findViewById(R.id.approveBtn)
        val rejectBtn: Button = itemView.findViewById(R.id.rejectBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_admin_company, parent, false)
        return Holder(v)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val company = items[position]

        holder.nameTv.text = company.name
        holder.phoneTv.text = company.phone

        // STATUS TEXT + COLOR
        when {
            company.approved -> {
                holder.statusTv.text = "Approved"
                holder.statusTv.background =
                    holder.itemView.context.getDrawable(R.drawable.status_badge_approved)
                holder.approveBtn.visibility = View.GONE
                holder.rejectBtn.visibility = View.GONE
            }

            else -> {
                holder.statusTv.text = "Pending"
                holder.statusTv.background =
                    holder.itemView.context.getDrawable(R.drawable.status_badge_pending)
            }
        }

        // APPROVE
        holder.approveBtn.setOnClickListener {
            db.collection("companies").document(company.id)
                .update("approved", true)
                .addOnSuccessListener {
                    items.removeAt(holder.adapterPosition)
                    notifyItemRemoved(holder.adapterPosition)
                }
        }

        // REJECT
        holder.rejectBtn.setOnClickListener {
            db.collection("companies").document(company.id)
                .delete()
                .addOnSuccessListener {
                    items.removeAt(holder.adapterPosition)
                    notifyItemRemoved(holder.adapterPosition)
                }
        }
    }

    override fun getItemCount(): Int = items.size
}
