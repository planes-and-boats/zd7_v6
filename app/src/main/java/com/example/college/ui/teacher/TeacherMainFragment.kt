package com.example.college.ui.teacher

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.college.R
import com.example.college.databinding.FragmentTeacherMainBinding // <-- ИСПРАВЛЕНО

class TeacherMainFragment : Fragment(R.layout.fragment_teacher_main) {
    private var _binding: FragmentTeacherMainBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTeacherMainBinding.bind(view)

        val navHostFragment = childFragmentManager.findFragmentById(R.id.teacherNavHost) as NavHostFragment
        val navController = navHostFragment.navController
        binding.bottomNav.setupWithNavController(navController)

        binding.bottomNav.setOnItemReselectedListener { item ->
            navController.popBackStack(item.itemId, false)
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}