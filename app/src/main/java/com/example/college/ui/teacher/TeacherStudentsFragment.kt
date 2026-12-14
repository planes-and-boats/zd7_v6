package com.example.college.ui.teacher

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentTeacherStudentsBinding
import com.example.college.ui.admin.StudentAdapter
import com.example.college.utils.SessionManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TeacherStudentsFragment : Fragment(R.layout.fragment_teacher_students) {
    private var _binding: FragmentTeacherStudentsBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: StudentAdapter
    private lateinit var db: AppDatabase

    private var currentGroup: String = "Все"
    private var currentQuery: String = ""
    private var teacherId: Long = 0L // Будем брать из сессии

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTeacherStudentsBinding.bind(view)
        db = AppDatabase.getDatabase(requireContext())

        // Получаем email текущего препода и ищем его ID
        val email = SessionManager(requireContext()).getUserEmail() ?: ""
        lifecycleScope.launch {
            val teacher = db.teacherDao().getTeacherByEmail(email)
            teacherId = teacher?.id ?: 1L // Если не нашли, ставим 1 (для демо)

            // После получения ID загружаем студентов
            loadStudents(currentGroup, currentQuery)
        }

        adapter = StudentAdapter(emptyList()) { student ->
            val bundle = Bundle().apply { putLong("studentId", student.id) }
            findNavController().navigate(R.id.action_teacher_students_to_detail, bundle)
        }
        binding.rvTeacherStudents.adapter = adapter

        setupSpinner()

        binding.etSearchTeacher.doAfterTextChanged { text ->
            currentQuery = text.toString().trim()
            loadStudents(currentGroup, currentQuery)
        }
    }

    private fun setupSpinner() {
        lifecycleScope.launch {
            db.groupDao().getAllGroups().collectLatest { groups ->
                val groupNames = mutableListOf("Все")
                groupNames.addAll(groups.map { it.name })

                val adapterSpinner = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, groupNames)
                adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerGroupsTeacher.adapter = adapterSpinner

                binding.spinnerGroupsTeacher.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        currentGroup = groupNames[position]
                        loadStudents(currentGroup, currentQuery)
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            }
        }
    }

    private fun loadStudents(group: String, query: String) {
        if (teacherId == 0L) return // Ждем, пока загрузится ID

        lifecycleScope.launch {
            val flow = when {
                query.isNotEmpty() -> db.studentDao().searchStudentsForTeacher(teacherId, query)
                group != "Все" -> db.studentDao().getStudentsForTeacherByGroup(teacherId, group)
                else -> db.studentDao().getStudentsForTeacher(teacherId)
            }

            flow.collectLatest { students ->
                if (_binding != null) {
                    adapter.updateList(students)
                }
            }
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}