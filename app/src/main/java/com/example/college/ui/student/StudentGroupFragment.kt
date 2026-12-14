package com.example.college.ui.student

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentStudentGroupBinding
import com.example.college.ui.admin.StudentAdapter
import com.example.college.utils.SessionManager
import kotlinx.coroutines.launch

class StudentGroupFragment : Fragment(R.layout.fragment_student_group) {
    private var _binding: FragmentStudentGroupBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStudentGroupBinding.bind(view)
        val db = AppDatabase.getDatabase(requireContext())
        val email = SessionManager(requireContext()).getUserEmail() ?: ""

        val adapter = StudentAdapter(emptyList()) { student ->
            val bundle = Bundle().apply { putLong("studentId", student.id) }
            findNavController().navigate(R.id.action_student_group_to_detail, bundle)
        }
        binding.rvGroupStudents.adapter = adapter

        lifecycleScope.launch {
            // Находим текущего студента по email, чтобы узнать его группу
            val currentStudent = db.studentDao().getStudentByEmail(email)
            val groupName = currentStudent?.groupName ?: "ВЕБ-21" // fallback

            db.studentDao().getStudentsByGroup(groupName).collect { list ->
                adapter.updateList(list)
            }
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}