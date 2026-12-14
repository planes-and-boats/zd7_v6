package com.example.college.ui.home

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.college.R
import com.example.college.databinding.FragmentHomeBinding
import com.example.college.utils.SessionManager

class HomeFragment : Fragment(R.layout.fragment_home) {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        val sessionManager = SessionManager(requireContext())
        val role = sessionManager.getUserRole()
        val email = sessionManager.getUserEmail() ?: ""
        val userName = email.substringBefore("@").replaceFirstChar { it.uppercaseChar() }

        val cards = when (role) {
            "admin" -> listOf(
                HomeCard(R.drawable.ic_home_dashboard, getString(R.string.home_admin_title1), getString(R.string.home_admin_text1)),
                HomeCard(R.drawable.ic_admin, getString(R.string.home_admin_title2), getString(R.string.home_admin_text2)),
                HomeCard(R.drawable.ic_home_analytics, getString(R.string.home_admin_title3), getString(R.string.home_admin_text3))
            )
            "teacher" -> listOf(
                HomeCard(R.drawable.ic_home_students_list, getString(R.string.home_teacher_title1), getString(R.string.home_teacher_text1)),
                HomeCard(R.drawable.ic_students, getString(R.string.home_teacher_title2), getString(R.string.home_teacher_text2)),
                HomeCard(R.drawable.ic_home_load, getString(R.string.home_teacher_title3), getString(R.string.home_teacher_text3))
            )
            "student" -> listOf(
                HomeCard(R.drawable.ic_students, getString(R.string.home_student_title1), getString(R.string.home_student_text1)),
                HomeCard(R.drawable.ic_teachers, getString(R.string.home_student_title2), getString(R.string.home_student_text2)),
                HomeCard(R.drawable.ic_home, getString(R.string.home_student_title3), getString(R.string.home_student_text3))
            )
            else -> emptyList()
        }

        val adapter = HomeCarouselAdapter(cards)
        binding.viewPagerHome.adapter = adapter

        // РУЧНОЕ СОЗДАНИЕ ТОЧЕК
        val dots = arrayOfNulls<ImageView>(cards.size)
        val dotSize = 12
        val margin = 8

        for (i in cards.indices) {
            dots[i] = ImageView(requireContext())
            val params = LinearLayout.LayoutParams(
                (dotSize * resources.displayMetrics.density).toInt(),
                (dotSize * resources.displayMetrics.density).toInt()
            )
            params.setMargins(margin, margin, margin, margin)
            dots[i]?.layoutParams = params
            if (i == 0) dots[i]?.setImageResource(R.drawable.tab_selected) else dots[i]?.setImageResource(R.drawable.tab_unselected)
            binding.layoutDotsHome.addView(dots[i])
        }

        binding.viewPagerHome.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                for (i in cards.indices) {
                    if (i == position) dots[i]?.setImageResource(R.drawable.tab_selected) else dots[i]?.setImageResource(R.drawable.tab_unselected)
                }
            }
        })
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}