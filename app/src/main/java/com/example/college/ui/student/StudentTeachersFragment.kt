package com.example.college.ui.student

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentStudentTeachersBinding
import com.example.college.utils.SessionManager
import kotlinx.coroutines.launch

class StudentTeachersFragment : Fragment(R.layout.fragment_student_teachers) {
    private var _binding: FragmentStudentTeachersBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStudentTeachersBinding.bind(view)
        val db = AppDatabase.getDatabase(requireContext())

        // Получаем email текущего студента и ищем его ID
        val email = SessionManager(requireContext()).getUserEmail() ?: ""

        val adapter = StudentTeacherAdapter(emptyList()) { teacher ->
            val bundle = Bundle().apply { putLong("teacherId", teacher.id) }
            findNavController().navigate(R.id.action_student_teachers_to_detail, bundle)
        }
        binding.rvStudentTeachers.adapter = adapter

        lifecycleScope.launch {
            // Находим студента по email
            val student = db.studentDao().getStudentByEmail(email)
            val studentId = student?.id ?: 1L // Если не нашли, ставим 1 (для демо)

            // Загружаем преподавателей для ЭТОГО студента
            db.studentDao().getTeachersWithSpecialties(studentId).collect { list ->
                adapter.updateList(list)
            }
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}