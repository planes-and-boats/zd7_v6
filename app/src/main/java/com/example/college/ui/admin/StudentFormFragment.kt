package com.example.college.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.data.local.StudentEntity
import com.example.college.data.local.StudentSpecialtyCrossRef
import com.example.college.data.remote.RetrofitClient
import com.example.college.databinding.FragmentStudentFormBinding
import kotlinx.coroutines.launch
import java.util.Calendar

class StudentFormFragment : Fragment(R.layout.fragment_student_form) {
    private var _binding: FragmentStudentFormBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var studentId: Long = 0
    private val checkBoxMap = mutableMapOf<Long, CheckBox>()
    private val radioButtonMap = mutableMapOf<Long, RadioButton>()

    private var selectedGroup: String = ""
    private var groupList: List<String> = emptyList()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStudentFormBinding.bind(view)
        db = AppDatabase.getDatabase(requireContext())
        studentId = arguments?.getLong("studentId") ?: 0

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        // Загрузка групп и специальностей
        loadGroups()
        loadSpecialties()

        if (studentId != 0L) {
            binding.tvFormTitle.setText(R.string.form_edit_student)
        } else {
            binding.tvFormTitle.setText(R.string.form_add_student)
        }

        // ДАТАПИКЕР С ОГРАНИЧЕНИЯМИ (15-70 лет)
        binding.etFormBirthDate.setOnClickListener {
            val calendar = Calendar.getInstance()

            val minCalendar = Calendar.getInstance()
            minCalendar.add(Calendar.YEAR, -70)

            val maxCalendar = Calendar.getInstance()
            maxCalendar.add(Calendar.YEAR, -15)

            val datePickerDialog = android.app.DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    binding.etFormBirthDate.setText(String.format("%04d-%02d-%02d", year, month + 1, day))
                },
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
            )

            datePickerDialog.datePicker.minDate = minCalendar.timeInMillis
            datePickerDialog.datePicker.maxDate = maxCalendar.timeInMillis

            datePickerDialog.show()
        }

        binding.btnGeneratePhoto.setOnClickListener {
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.apiService.getRandomCatImage()
                    if (response.isNotEmpty()) binding.etFormPhoto.setText(response[0].url)
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), R.string.api_error, Toast.LENGTH_SHORT).show()
                }
            }
        }

        binding.btnFormSave.setOnClickListener {
            saveStudent()
        }
    }

    private fun loadGroups() {
        lifecycleScope.launch {
            db.groupDao().getAllGroups().collect { groups ->
                groupList = groups.map { it.name }

                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, groupList)
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                binding.spinnerFormGroup.adapter = adapter

                binding.spinnerFormGroup.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        selectedGroup = groupList[position]
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }

                // Если редактируем — загружаем данные после того, как группы загружены
                if (studentId != 0L) {
                    loadStudentData()
                }
            }
        }
    }

    private fun loadSpecialties() {
        lifecycleScope.launch {
            db.specialtyDao().getAllSpecialties().collect { specialties ->
                binding.layoutSpecialties.removeAllViews()
                checkBoxMap.clear()
                radioButtonMap.clear()

                for (spec in specialties) {
                    val container = LinearLayout(requireContext())
                    container.orientation = LinearLayout.HORIZONTAL
                    container.layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )

                    val checkBox = CheckBox(requireContext())
                    checkBox.text = spec.name
                    checkBox.textSize = 16f
                    checkBox.setTextColor(resources.getColor(R.color.text_primary_light, null))
                    checkBox.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                    checkBoxMap[spec.id] = checkBox

                    val radioButton = RadioButton(requireContext())
                    radioButton.text = "Бюджет"
                    radioButton.textSize = 14f
                    radioButton.setTextColor(resources.getColor(R.color.status_budget, null))
                    radioButton.layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    radioButton.isEnabled = false
                    radioButtonMap[spec.id] = radioButton

                    radioButton.setOnCheckedChangeListener { _, isChecked ->
                        if (isChecked) {
                            for ((id, rb) in radioButtonMap) {
                                if (id != spec.id) rb.isChecked = false
                            }
                        }
                    }

                    checkBox.setOnCheckedChangeListener { _, isChecked ->
                        radioButton.isEnabled = isChecked
                        if (!isChecked) radioButton.isChecked = false
                    }

                    container.addView(checkBox)
                    container.addView(radioButton)
                    binding.layoutSpecialties.addView(container)
                }
            }
        }
    }

    private fun loadStudentData() {
        lifecycleScope.launch {
            val s = db.studentDao().getStudentById(studentId)
            s?.let {
                binding.etFormName.setText(it.fullName)
                binding.etFormPhoto.setText(it.photoUrl)
                binding.etFormBirthDate.setText(it.birthDate)
                binding.etFormCourse.setText(it.course.toString())
                binding.etFormTicket.setText(it.ticketNumber)

                // Устанавливаем группу в спиннер
                if (it.groupName.isNotEmpty() && groupList.contains(it.groupName)) {
                    val position = groupList.indexOf(it.groupName)
                    binding.spinnerFormGroup.setSelection(position)
                    selectedGroup = it.groupName
                }
            }

            // Загрузка связей и отметка чекбоксов
            val links = db.studentDao().getSpecialtiesForStudent(studentId)
            for (link in links) {
                val checkBox = checkBoxMap[link.specialtyId]
                checkBox?.isChecked = true
                if (link.isBudget) {
                    val radioButton = radioButtonMap[link.specialtyId]
                    radioButton?.isChecked = true
                }
            }
        }
    }

    private fun saveStudent() {
        val name = binding.etFormName.text.toString().trim()
        val photo = binding.etFormPhoto.text.toString().trim()
        val birthDate = binding.etFormBirthDate.text.toString().trim()
        val course = binding.etFormCourse.text.toString().trim().toIntOrNull() ?: 1
        val group = selectedGroup
        val ticket = binding.etFormTicket.text.toString().trim()

        if (name.isEmpty() || group.isEmpty() || ticket.isEmpty()) {
            Toast.makeText(requireContext(), R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val email = if (studentId == 0L) {
                "student_${name.replace(" ", "_").lowercase()}@college.ru"
            } else {
                "student_$studentId@college.ru"
            }

            val student = StudentEntity(
                id = studentId,
                email = email,
                fullName = name,
                birthDate = birthDate,
                photoUrl = photo.ifEmpty { null },
                course = course,
                groupName = group,
                ticketNumber = ticket,
                isBudget = false
            )

            val savedId = if (studentId == 0L) {
                db.studentDao().insertStudent(student)
            } else {
                db.studentDao().updateStudent(student)
                studentId
            }

            // Удаляем старые связи
            db.studentDao().deleteSpecialtiesForStudent(savedId)

            // Сохраняем новые
            for ((specId, checkBox) in checkBoxMap) {
                if (checkBox.isChecked) {
                    val isBudgetSpec = radioButtonMap[specId]?.isChecked ?: false
                    db.crossRefDao().insertStudentSpecialty(
                        StudentSpecialtyCrossRef(
                            studentId = savedId,
                            specialtyId = specId,
                            isBudget = isBudgetSpec
                        )
                    )
                }
            }

            Toast.makeText(requireContext(), if (studentId == 0L) R.string.form_success_added else R.string.form_success_updated, Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}