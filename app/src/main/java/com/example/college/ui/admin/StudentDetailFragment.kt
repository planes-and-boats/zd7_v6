package com.example.college.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentStudentDetailBinding
import com.example.college.utils.SessionManager
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

class StudentDetailFragment : Fragment(R.layout.fragment_student_detail) {
    private var _binding: FragmentStudentDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var studentId: Long = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStudentDetailBinding.bind(view)
        db = AppDatabase.getDatabase(requireContext())
        studentId = arguments?.getLong("studentId") ?: 0
        val role = SessionManager(requireContext()).getUserRole()
        if (role != "admin") {
            binding.layoutActions.visibility = View.GONE // Скрываем кнопки удаления/редактирования
        }

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.btnEdit.setOnClickListener {
            val bundle = Bundle().apply { putLong("studentId", studentId) }
            findNavController().navigate(R.id.action_student_detail_to_form, bundle)
        }

        binding.btnDelete.setOnClickListener {
            val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.btn_delete) { _, _ ->
                    lifecycleScope.launch {
                        val s = db.studentDao().getStudentById(studentId)
                        if (s != null) {
                            db.studentDao().deleteStudent(s)
                            findNavController().navigateUp()
                            Toast.makeText(requireContext(), R.string.form_success_deleted, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .create()

            // ПРИНУДИТЕЛЬНО СТАВИМ БЕЛЫЙ ФОН И ЧЕРНЫЙ ТЕКСТ ДЛЯ ДИАЛОГА
            dialog.setOnShowListener {
                dialog.window?.setBackgroundDrawableResource(android.R.color.white)
                dialog.findViewById<android.widget.TextView>(android.R.id.message)?.setTextColor(android.graphics.Color.BLACK)
                dialog.findViewById<android.widget.TextView>(androidx.appcompat.R.id.alertTitle)?.setTextColor(android.graphics.Color.BLACK)
            }
            dialog.show()
        }

        lifecycleScope.launch {
            val s = db.studentDao().getStudentById(studentId)
            s?.let {
                binding.tvDetailName.text = it.fullName
                binding.tvDetailEmail.text = it.email
                binding.tvDetailGroup.text = getString(R.string.detail_group, it.groupName, it.course)
                binding.tvDetailTicket.text = getString(R.string.detail_ticket, it.ticketNumber)
                binding.tvDetailBirthDate.text = getString(R.string.detail_birth_date, it.birthDate)

                // ЗАПОЛНЯЕМ БЮДЖЕТ ТОЛЬКО ДЛЯ АДМИНА
                if (role == "admin") {
                    val budgetText = if (it.isBudget) getString(R.string.detail_yes) else getString(R.string.detail_no)
                    binding.tvDetailBudget.text = getString(R.string.detail_budget, budgetText)
                    binding.tvDetailBudget.visibility = View.VISIBLE
                } else {
                    binding.tvDetailBudget.visibility = View.GONE
                }

                if (!it.photoUrl.isNullOrEmpty()) {
                    Picasso.get().load(it.photoUrl).placeholder(R.drawable.ic_launcher_foreground).into(binding.ivDetailPhoto)
                } else {
                    binding.ivDetailPhoto.setImageResource(R.drawable.ic_launcher_foreground)
                }
            }
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}