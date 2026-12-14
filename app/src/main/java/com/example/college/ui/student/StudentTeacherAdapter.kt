package com.example.college.ui.student

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.college.R
import com.example.college.data.local.TeacherWithSpecialties
import com.squareup.picasso.Picasso

class StudentTeacherAdapter(
    private var list: List<TeacherWithSpecialties>,
    private val onItemClick: (TeacherWithSpecialties) -> Unit
) : RecyclerView.Adapter<StudentTeacherAdapter.VH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_teacher, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]
        holder.tvName.text = item.fullName
        holder.tvEmail.text = item.email
        holder.tvHours.text = item.specialties // Специальности вместо нагрузки

        if (!item.photoUrl.isNullOrEmpty()) {
            Picasso.get().load(item.photoUrl).placeholder(R.drawable.ic_launcher_foreground).into(holder.ivPhoto)
        } else {
            holder.ivPhoto.setImageResource(R.drawable.ic_launcher_foreground)
        }

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = list.size

    fun updateList(newList: List<TeacherWithSpecialties>) {
        list = newList
        notifyDataSetChanged()
    }

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivPhoto: ImageView = itemView.findViewById(R.id.ivTeacherPhoto)
        val tvName: TextView = itemView.findViewById(R.id.tvTeacherName)
        val tvEmail: TextView = itemView.findViewById(R.id.tvTeacherEmail) // <-- НОВОЕ
        val tvHours: TextView = itemView.findViewById(R.id.tvTeacherHours)
    }
}