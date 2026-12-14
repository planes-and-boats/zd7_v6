package com.example.college.ui.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.college.R
import com.example.college.data.local.SpecialtyWithCount

class SpecialtyAdapter(private var list: List<SpecialtyWithCount>) : RecyclerView.Adapter<SpecialtyAdapter.VH>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(LayoutInflater.from(parent.context).inflate(R.layout.item_specialty, parent, false))
    }
    override fun onBindViewHolder(holder: VH, position: Int) {
        val s = list[position]
        holder.tvName.text = s.name
        holder.tvCode.text = holder.itemView.context.getString(R.string.specialty_code_info, s.code) +
                " | Студентов: ${s.studentCount}"
    }
    override fun getItemCount(): Int = list.size
    fun update(newList: List<SpecialtyWithCount>) { list = newList; notifyDataSetChanged() }
    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvSpecName)
        val tvCode: TextView = view.findViewById(R.id.tvSpecCode)
    }
}