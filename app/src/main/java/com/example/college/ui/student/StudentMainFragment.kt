package com.example.college.ui.student

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.college.R
import com.example.college.databinding.FragmentStudentMainBinding

class StudentMainFragment : Fragment(R.layout.fragment_student_main) {
    private var _binding: FragmentStudentMainBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentStudentMainBinding.bind(view)

        val navHostFragment = childFragmentManager.findFragmentById(R.id.studentNavHost) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNav.setupWithNavController(navController)

        binding.bottomNav.setOnItemReselectedListener { item ->
            navController.popBackStack(item.itemId, false)
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}