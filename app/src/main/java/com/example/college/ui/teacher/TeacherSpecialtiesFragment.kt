package com.example.college.ui.teacher

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentSpecialtyListBinding
import com.example.college.ui.admin.SpecialtyAdapter
import com.example.college.utils.SessionManager
import kotlinx.coroutines.launch

class TeacherSpecialtiesFragment : Fragment(R.layout.fragment_specialty_list) {
    private var _binding: FragmentSpecialtyListBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSpecialtyListBinding.bind(view)
        val db = AppDatabase.getDatabase(requireContext())
        val email = SessionManager(requireContext()).getUserEmail() ?: ""

        val adapter = SpecialtyAdapter(emptyList())
        binding.rvSpecialties.adapter = adapter

        lifecycleScope.launch {
            // Получаем ID текущего преподавателя по email
            val teacher = db.teacherDao().getTeacherByEmail(email)
            teacher?.let {
                db.teacherDao().getSpecialtiesWithCountForTeacher(it.id).collect { list ->
                    adapter.update(list)
                }
            }
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}