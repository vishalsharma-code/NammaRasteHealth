package com.nammaraste.health.ui.report

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammaraste.health.databinding.FragmentReportsListBinding

class ReportsListFragment : Fragment() {

    private var _binding: FragmentReportsListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ReportsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = ReportsAdapter(emptyList())
        binding.recyclerViewReports.apply {
            this.adapter = adapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        viewModel.allReports.observe(viewLifecycleOwner) { reports ->
            if (reports.isNullOrEmpty()) {
                binding.textNoReports.visibility = View.VISIBLE
                binding.recyclerViewReports.visibility = View.GONE
            } else {
                binding.textNoReports.visibility = View.GONE
                binding.recyclerViewReports.visibility = View.VISIBLE
                adapter.updateData(reports)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
