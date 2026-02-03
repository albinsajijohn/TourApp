package com.manorama.tourapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PackageAdapter(
    private val list: ArrayList<TourPackage>,
    private val onItemClick: (TourPackage) -> Unit
) : RecyclerView.Adapter<PackageAdapter.PackageViewHolder>() {

    class PackageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.packageTitle)
        val price: TextView = itemView.findViewById(R.id.packagePrice)
        val duration: TextView = itemView.findViewById(R.id.packageDuration)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PackageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_package, parent, false)
        return PackageViewHolder(view)
    }

    override fun onBindViewHolder(holder: PackageViewHolder, position: Int) {
        val pack = list[position]
        holder.title.text = pack.title
        holder.price.text = "₹${pack.price}"
        holder.duration.text = pack.duration

        holder.itemView.setOnClickListener {
            onItemClick(pack)
        }
    }

    override fun getItemCount(): Int = list.size
}
