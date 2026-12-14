package com.example.college.ui.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.college.R
import com.example.college.data.local.TeacherEntity
import com.squareup.picasso.Picasso

class TeacherAdapter(
    private var teachers: List<TeacherEntity>,
    private val onItemClick: (TeacherEntity) -> Unit
) : RecyclerView.Adapter<TeacherAdapter.TeacherViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeacherViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_teacher, parent, false)
        return TeacherViewHolder(view)
    }

    override fun onBindViewHolder(holder: TeacherViewHolder, position: Int) {
        holder.bind(teachers[position])
    }

    override fun getItemCount(): Int = teachers.size

    fun updateList(newTeachers: List<TeacherEntity>) {
        teachers = newTeachers
        notifyDataSetChanged()
    }

    inner class TeacherViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivPhoto: ImageView = itemView.findViewById(R.id.ivTeacherPhoto)
        private val tvName: TextView = itemView.findViewById(R.id.tvTeacherName)
        private val tvEmail: TextView = itemView.findViewById(R.id.tvTeacherEmail)
        private val tvHours: TextView = itemView.findViewById(R.id.tvTeacherHours)

        fun bind(teacher: TeacherEntity) {
            tvName.text = teacher.fullName
            tvEmail.text = teacher.email // <-- ВЫВОДИМ EMAIL
            tvHours.text = itemView.context.getString(R.string.teacher_hours) + ": " + teacher.currentHours

            if (!teacher.photoUrl.isNullOrEmpty()) {
                Picasso.get().load(teacher.photoUrl).placeholder(R.drawable.ic_launcher_foreground).into(ivPhoto)
            } else {
                ivPhoto.setImageResource(R.drawable.ic_launcher_foreground)
            }

            itemView.setOnClickListener { onItemClick(teacher) }
        }
    }
}