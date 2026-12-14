package com.example.college.ui.admin

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentTeacherListBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TeacherListFragment : Fragment(R.layout.fragment_teacher_list) {
    private var _binding: FragmentTeacherListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: TeacherAdapter
    private lateinit var db: AppDatabase

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTeacherListBinding.bind(view)
        db = AppDatabase.getDatabase(requireContext())

        adapter = TeacherAdapter(emptyList()) { teacher ->
            val bundle = Bundle().apply { putLong("teacherId", teacher.id) }
            findNavController().navigate(R.id.action_teacher_list_to_detail, bundle)
        }
        binding.rvTeachers.adapter = adapter
        binding.fabAddTeacher.setOnClickListener {
            findNavController().navigate(R.id.action_teacher_list_to_form)
        }

        lifecycleScope.launch {
            db.teacherDao().getAllTeachers().collectLatest { list ->
                if (_binding != null) {
                    adapter.updateList(list)
                }
            }
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}