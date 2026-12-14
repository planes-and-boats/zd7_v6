package com.example.college.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentAuthBinding
import com.example.college.utils.SessionManager
import android.widget.LinearLayout
import androidx.viewpager2.widget.ViewPager2
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController

class AuthFragment : Fragment(R.layout.fragment_auth) {

    private var _binding: FragmentAuthBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: AppDatabase
    private lateinit var sessionManager: SessionManager

    private val roles = listOf(
        Role(R.string.role_admin, R.drawable.ic_admin),
        Role(R.string.role_teacher, R.drawable.ic_teacher),
        Role(R.string.role_student, R.drawable.ic_student)
    )

    private val roleKeys = listOf("admin", "teacher", "student")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAuthBinding.bind(view)

        db = AppDatabase.getDatabase(requireContext())
        sessionManager = SessionManager(requireContext())

        setupCarousel()
        setupLoginButton()
    }

    private fun setupCarousel() {
        val adapter = RoleAdapter(roles)
        binding.viewPagerRoles.adapter = adapter

        // Создаем точки динамически
        val dots = arrayOfNulls<ImageView>(roles.size)
        val dotSize = 12
        val margin = 8

        for (i in roles.indices) {
            dots[i] = ImageView(requireContext())
            val params = LinearLayout.LayoutParams(
                (dotSize * resources.displayMetrics.density).toInt(),
                (dotSize * resources.displayMetrics.density).toInt()
            )
            params.setMargins(margin, margin, margin, margin)
            dots[i]?.layoutParams = params

            // Если это первая точка, делаем ее активной
            if (i == 0) {
                dots[i]?.setImageResource(R.drawable.tab_selected)
            } else {
                dots[i]?.setImageResource(R.drawable.tab_unselected)
            }
            binding.layoutDots.addView(dots[i])
        }

        // Слушаем смену страницы
        binding.viewPagerRoles.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                for (i in roles.indices) {
                    if (i == position) {
                        dots[i]?.setImageResource(R.drawable.tab_selected)
                    } else {
                        dots[i]?.setImageResource(R.drawable.tab_unselected)
                    }
                }
            }
        })
    }

    private fun setupLoginButton() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(requireContext(), R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedRoleKey = roleKeys[binding.viewPagerRoles.currentItem]
            binding.btnLogin.isEnabled = false

            lifecycleScope.launch {
                val user = db.userDao().login(email, password, selectedRoleKey)

                if (user != null) {
                    sessionManager.saveSession(user.email, user.role)
                    val message = getString(R.string.auth_success, user.role)
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

                    when (user.role) {
                        "admin" -> findNavController().navigate(R.id.action_auth_to_admin)
                        "teacher" -> findNavController().navigate(R.id.action_auth_to_teacher)
                        "student" -> findNavController().navigate(R.id.action_auth_to_student)
                    }
                } else {
                    Toast.makeText(requireContext(), R.string.auth_error_invalid_role, Toast.LENGTH_LONG).show()
                    binding.btnLogin.isEnabled = true
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}