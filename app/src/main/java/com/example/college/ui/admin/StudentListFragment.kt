package com.example.college.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentStudentListBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class StudentListFragment : Fragment(R.layout.fragment_student_list) {
    private var _binding: FragmentStudentListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: StudentAdapter
    private lateinit var db: AppDatabase

    private var currentGroup: String = "Все" // По умолчанию показываем всех
    private var currentQuery: String = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStudentListBinding.bind(view)
        db = AppDatabase.getDatabase(requireContext())

        adapter = StudentAdapter(emptyList()) { student ->
            val bundle = Bundle().apply { putLong("studentId", student.id) }
            findNavController().navigate(R.id.action_student_list_to_detail, bundle)
        }
        binding.rvStudents.adapter = adapter
        binding.fabAddStudent.setOnClickListener {
            findNavController().navigate(R.id.action_student_list_to_form)
        }

        setupSpinner()

        binding.etSearch.doAfterTextChanged { text ->
            currentQuery = text.toString().trim()
            loadStudents(currentGroup, currentQuery)
        }

        loadStudents(currentGroup, currentQuery)
    }

    private fun setupSpinner() {
        // Берем список групп из БД
        lifecycleScope.launch {
            db.groupDao().getAllGroups().collectLatest { groups ->
                val groupNames = mutableListOf("Все")
                groupNames.addAll(groups.map { it.name })

                val adapterSpinner = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, groupNames)
                adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerGroups.adapter = adapterSpinner

                // Обработка выбора группы
                binding.spinnerGroups.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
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
        lifecycleScope.launch {
            val flow = when {
                query.isNotEmpty() -> db.studentDao().searchStudents(query)
                group != "Все" -> db.studentDao().getStudentsByGroup(group)
                else -> db.studentDao().getAllStudents()
            }

            flow.collectLatest { students ->
                if (_binding != null) {
                    adapter.updateList(students)
                    binding.tvEmpty.visibility = if (students.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}