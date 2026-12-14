package com.example.college.ui.teacher

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentTeacherProfileBinding
import com.example.college.utils.SessionManager
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

class TeacherProfileFragment : Fragment(R.layout.fragment_teacher_profile) {
    private var _binding: FragmentTeacherProfileBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTeacherProfileBinding.bind(view)
        val db = AppDatabase.getDatabase(requireContext())
        val email = SessionManager(requireContext()).getUserEmail() ?: ""

        lifecycleScope.launch {
            val t = db.teacherDao().getTeacherByEmail(email)
            t?.let {
                binding.tvTProfileName.text = it.fullName
                binding.tvTProfileHours.text = getString(R.string.teacher_hours) + ": " + it.currentHours

                if (it.currentHours > 1440) {
                    binding.tvTProfileBonus.setText(R.string.teacher_premium)
                } else {
                    binding.tvTProfileBonus.text = "Нет премии"
                }

                if (!it.photoUrl.isNullOrEmpty()) {
                    Picasso.get().load(it.photoUrl).placeholder(R.drawable.ic_launcher_foreground).into(binding.ivTeacherAvatar)
                }

                // Специальности
                db.teacherDao().getSpecialtiesForTeacher(it.id).collect { specs ->
                    binding.tvProfileSpecialties.text = specs.joinToString(", ") { spec -> spec.name }
                }
            }
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}