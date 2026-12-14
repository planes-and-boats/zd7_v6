package com.example.college.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentTeacherDetailBinding
import com.example.college.utils.SessionManager
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

class TeacherDetailFragment : Fragment(R.layout.fragment_teacher_detail) {
    private var _binding: FragmentTeacherDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var teacherId: Long = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTeacherDetailBinding.bind(view)
        db = AppDatabase.getDatabase(requireContext())
        teacherId = arguments?.getLong("teacherId") ?: 0

        val role = SessionManager(requireContext()).getUserRole()

        // ЛОГИКА ОТОБРАЖЕНИЯ
        if (role != "admin") {
            // Студент: скрываем кнопки, нагрузку. Показываем специальности.
            binding.layoutActions.visibility = View.GONE
            binding.cardInfo.visibility = View.GONE
            binding.cardSpecialties.visibility = View.VISIBLE
        } else {
            // Админ: показываем всё.
            binding.layoutActions.visibility = View.VISIBLE
            binding.cardInfo.visibility = View.VISIBLE
            binding.cardSpecialties.visibility = View.VISIBLE
        }

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.btnEdit.setOnClickListener {
            val bundle = Bundle().apply { putLong("teacherId", teacherId) }
            findNavController().navigate(R.id.action_teacher_detail_to_form, bundle)
        }

        binding.btnDelete.setOnClickListener {
            val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.btn_delete) { _, _ ->
                    lifecycleScope.launch {
                        val t = db.teacherDao().getTeacherById(teacherId)
                        if (t != null) {
                            db.teacherDao().deleteTeacher(t)
                            findNavController().navigateUp()
                            Toast.makeText(requireContext(), R.string.form_success_deleted, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .create()

            dialog.setOnShowListener {
                dialog.window?.setBackgroundDrawableResource(android.R.color.white)
                dialog.findViewById<android.widget.TextView>(android.R.id.message)?.setTextColor(android.graphics.Color.BLACK)
                dialog.findViewById<android.widget.TextView>(androidx.appcompat.R.id.alertTitle)?.setTextColor(android.graphics.Color.BLACK)
            }
            dialog.show()
        }

        lifecycleScope.launch {
            val t = db.teacherDao().getTeacherById(teacherId)
            t?.let {
                binding.tvDetailName.text = it.fullName
                binding.tvDetailEmail.text = it.email

                // ЗАПОЛНЯЕМ НАГРУЗКУ ТОЛЬКО ДЛЯ АДМИНА
                if (role == "admin") {
                    binding.tvDetailHours.text = getString(R.string.teacher_hours) + ": " + it.currentHours
                    if (it.currentHours > 1440) {
                        binding.tvDetailBonus.setText(R.string.teacher_premium)
                    } else {
                        binding.tvDetailBonus.visibility = View.GONE
                    }
                }

                // Загрузка фото
                if (!it.photoUrl.isNullOrEmpty()) {
                    Picasso.get()
                        .load(it.photoUrl)
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .into(binding.ivDetailPhoto)
                }

                // ЗАГРУЗКА СПЕЦИАЛЬНОСТЕЙ (для всех)
                db.teacherDao().getSpecialtiesForTeacher(teacherId).collect { specs ->
                    val names = specs.joinToString(", ") { spec -> spec.name }
                    binding.tvDetailSpecialties.text = names.ifEmpty { "Нет специальностей" }
                }
            }
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}