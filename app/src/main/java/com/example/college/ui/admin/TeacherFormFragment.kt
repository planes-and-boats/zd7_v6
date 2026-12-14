package com.example.college.ui.admin

import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.data.local.TeacherEntity
import com.example.college.data.local.TeacherSpecialtyCrossRef
import com.example.college.data.remote.RetrofitClient
import com.example.college.databinding.FragmentTeacherFormBinding
import kotlinx.coroutines.launch

class TeacherFormFragment : Fragment(R.layout.fragment_teacher_form) {
    private var _binding: FragmentTeacherFormBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private var teacherId: Long = 0
    private val checkBoxMap = mutableMapOf<Long, CheckBox>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTeacherFormBinding.bind(view)
        db = AppDatabase.getDatabase(requireContext())
        teacherId = arguments?.getLong("teacherId") ?: 0

        loadSpecialtiesForCheckboxes()

        if (teacherId != 0L) {
            binding.tvFormTitle.setText(R.string.form_edit_teacher)
            loadTeacherData()
        } else {
            binding.tvFormTitle.setText(R.string.form_add_teacher)
        }

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.btnFormSave.setOnClickListener {
            saveTeacher()
        }

        binding.btnGeneratePhotoTeacher.setOnClickListener {
            lifecycleScope.launch {
                try {
                    val response = RetrofitClient.apiService.getRandomCatImage()
                    if (response.isNotEmpty()) {
                        binding.etFormPhoto.setText(response[0].url)
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), R.string.api_error, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun loadSpecialtiesForCheckboxes() {
        lifecycleScope.launch {
            db.specialtyDao().getAllSpecialties().collect { specialties ->
                binding.layoutSpecialties.removeAllViews()
                checkBoxMap.clear()
                for (spec in specialties) {
                    val checkBox = CheckBox(requireContext())
                    checkBox.text = spec.name
                    checkBox.textSize = 16f
                    checkBox.setTextColor(resources.getColor(R.color.text_primary_light, null))
                    checkBoxMap[spec.id] = checkBox
                    binding.layoutSpecialties.addView(checkBox)
                }
            }
        }
    }

    private fun loadTeacherData() {
        lifecycleScope.launch {
            val t = db.teacherDao().getTeacherById(teacherId)
            t?.let {
                binding.etFormName.setText(it.fullName)
                binding.etFormPhoto.setText(it.photoUrl)
                binding.etFormHours.setText(it.currentHours.toString())
            }

            val links = db.teacherDao().getTeacherSpecialtyLinks(teacherId)
            for (link in links) {
                val checkBox = checkBoxMap[link.specialtyId]
                checkBox?.isChecked = true
            }
        }
    }

    private fun saveTeacher() {
        val name = binding.etFormName.text.toString().trim()
        val photo = binding.etFormPhoto.text.toString().trim()
        val hours = binding.etFormHours.text.toString().trim().toIntOrNull() ?: 0

        if (name.isEmpty()) {
            Toast.makeText(requireContext(), R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            val email = if (teacherId == 0L) {
                "teacher_${name.replace(" ", "_").lowercase()}@college.ru"
            } else {
                "teacher_$teacherId@college.ru"
            }

            val teacher = TeacherEntity(
                id = teacherId,
                email = email,
                fullName = name,
                photoUrl = photo.ifEmpty { null },
                currentHours = hours
            )

            val savedId = if (teacherId == 0L) {
                db.teacherDao().insertTeacher(teacher)
            } else {
                db.teacherDao().updateTeacher(teacher)
                teacherId
            }

            db.teacherDao().deleteSpecialtiesForTeacher(savedId)

            // Сохраняем связи (часы распределяем поровну для простоты)
            val selectedSpecs = checkBoxMap.filterValues { it.isChecked }.keys
            if (selectedSpecs.isNotEmpty()) {
                val hoursPerSpec = hours / selectedSpecs.size
                for (specId in selectedSpecs) {
                    db.crossRefDao().insertTeacherSpecialty(
                        TeacherSpecialtyCrossRef(teacherId = savedId, specialtyId = specId, hours = hoursPerSpec)
                    )
                }
            }

            Toast.makeText(requireContext(), if (teacherId == 0L) R.string.form_success_added else R.string.form_success_updated, Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}