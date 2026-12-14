package com.example.college.ui.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.college.R
import com.example.college.data.local.StudentEntity
import com.squareup.picasso.Picasso

class StudentAdapter(
    private var students: List<StudentEntity>,
    private val onItemClick: (StudentEntity) -> Unit
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_student, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        holder.bind(students[position])
    }

    override fun getItemCount(): Int = students.size

    fun updateList(newStudents: List<StudentEntity>) {
        students = newStudents
        notifyDataSetChanged()
    }

    inner class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivPhoto: ImageView = itemView.findViewById(R.id.ivStudentPhoto)
        private val tvName: TextView = itemView.findViewById(R.id.tvStudentName)
        private val tvEmail: TextView = itemView.findViewById(R.id.tvStudentEmail) // <-- НОВОЕ
        private val tvGroup: TextView = itemView.findViewById(R.id.tvStudentGroup)
        private val tvBudget: TextView = itemView.findViewById(R.id.tvStudentBudget)

        fun bind(student: StudentEntity) {
            tvName.text = student.fullName
            tvEmail.text = student.email
            tvGroup.text = itemView.context.getString(R.string.student_group_info, student.groupName, student.course)

            // Бюджет только для админа
            val role = com.example.college.utils.SessionManager(itemView.context).getUserRole()
            if (role == "admin") {
                tvBudget.visibility = View.VISIBLE
                if (student.isBudget) {
                    tvBudget.text = itemView.context.getString(R.string.student_budget)
                    tvBudget.setBackgroundResource(R.drawable.bg_badge_budget)
                } else {
                    tvBudget.text = itemView.context.getString(R.string.student_paid)
                    tvBudget.setBackgroundResource(R.drawable.bg_badge_paid)
                }
            } else {
                tvBudget.visibility = View.GONE
            }

            if (!student.photoUrl.isNullOrEmpty()) {
                Picasso.get().load(student.photoUrl).placeholder(R.drawable.ic_launcher_foreground).error(R.drawable.ic_launcher_foreground).into(ivPhoto)
            } else {
                ivPhoto.setImageResource(R.drawable.ic_launcher_foreground)
            }

            itemView.setOnClickListener { onItemClick(student) }
        }
    }
}