package com.example.college.ui.student

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentStudentProfileBinding
import com.example.college.utils.SessionManager
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch

class StudentProfileFragment : Fragment(R.layout.fragment_student_profile) {
    private var _binding: FragmentStudentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStudentProfileBinding.bind(view)
        val db = AppDatabase.getDatabase(requireContext())
        val email = SessionManager(requireContext()).getUserEmail() ?: ""

        lifecycleScope.launch {
            val s = db.studentDao().getStudentByEmail(email)
            s?.let {
                binding.tvProfileName.text = it.fullName
                binding.tvProfileGroup.text = getString(R.string.student_group) + ": " + it.groupName
                binding.tvProfileTicket.text = getString(R.string.student_ticket) + ": " + it.ticketNumber

                val budgetText = if (it.isBudget) getString(R.string.detail_yes) else getString(R.string.detail_no)
                binding.tvProfileBudget.text = getString(R.string.detail_budget, budgetText)

                binding.tvProfileBirthDate.text = getString(R.string.form_birth_date) + ": " + it.birthDate

                db.studentDao().getSpecialtiesForStudent(it.id).let { links ->
                    val specNames = mutableListOf<String>()
                    for (link in links) {
                        val spec = db.specialtyDao().getSpecialtyById(link.specialtyId)
                        spec?.let { s -> specNames.add(s.name) }
                    }
                    binding.tvProfileSpecialties.text = getString(R.string.profile_my_specialties) + ": " +
                            if (specNames.isEmpty()) "Нет" else specNames.joinToString(", ")
                }

                if (!it.photoUrl.isNullOrEmpty()) {
                    Picasso.get().load(it.photoUrl).placeholder(R.drawable.ic_launcher_foreground).into(binding.ivStudentAvatar)
                }
            }
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}