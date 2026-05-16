package com.nammaraste.health.ui.roaddetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.nammaraste.health.R
import com.nammaraste.health.data.local.entity.Road
import com.nammaraste.health.databinding.FragmentRoadDetailBinding
import java.util.concurrent.TimeUnit

class RoadDetailFragment : Fragment() {

    private var _binding: FragmentRoadDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RoadDetailViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRoadDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // For demo purposes, we'll assume a road object is passed via arguments
        // If not, we'll show dummy data for the preview
        val road = arguments?.getSerializable("selectedRoad") as? Road
        
        if (road != null) {
            setupUI(road)
        } else {
            // Default demo data if opened directly
            binding.textRoadName.text = "Sample MG Road"
            binding.textLength.text = "2.5 km"
            binding.textHealth.text = "85%"
        }

        binding.btnViewOnMap.setOnClickListener {
            // Navigate to map and pass the road
            val bundle = Bundle().apply {
                putSerializable("selectedRoad", road)
            }
            findNavController().navigate(R.id.mapFragment, bundle)
        }
    }

    private fun setupUI(road: Road) {
        binding.textRoadName.text = road.name
        binding.textLength.text = "${road.length} km"
        binding.textHealth.text = "${road.healthScore}%"
        
        binding.textContractorInfo.text = "Contractor: ${road.contractorName}"
        
        val diff = road.warrantyDate - System.currentTimeMillis()
        val daysRemaining = TimeUnit.MILLISECONDS.toDays(diff)
        binding.textWarrantyInfo.text = if (daysRemaining > 0) {
            "Warranty: $daysRemaining days remaining"
        } else {
            "Warranty: Expired"
        }

        // Color health text based on score
        val healthColor = when {
            road.healthScore > 80 -> resources.getColor(R.color.green_vibrant, null)
            road.healthScore >= 50 -> resources.getColor(R.color.accent_soft_yellow, null)
            else -> resources.getColor(R.color.red_vibrant, null)
        }
        binding.textHealth.setTextColor(healthColor)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
