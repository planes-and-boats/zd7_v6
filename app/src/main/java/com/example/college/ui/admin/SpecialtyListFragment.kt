package com.example.college.ui.admin

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.college.R
import com.example.college.data.local.AppDatabase
import com.example.college.databinding.FragmentSpecialtyListBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class SpecialtyListFragment : Fragment(R.layout.fragment_specialty_list) {
    private var _binding: FragmentSpecialtyListBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentSpecialtyListBinding.bind(view)
        val db = AppDatabase.getDatabase(requireContext())
        val adapter = SpecialtyAdapter(emptyList())
        binding.rvSpecialties.adapter = adapter

        lifecycleScope.launch {
            db.specialtyDao().getSpecialtiesWithCount().collectLatest { list ->
                if (_binding != null) {
                    adapter.update(list)
                }
            }
        }
    }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}