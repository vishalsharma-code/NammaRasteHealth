package com.nammaraste.health.ui.map

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.nammaraste.health.R
import com.nammaraste.health.data.local.entity.Road
import com.nammaraste.health.databinding.FragmentMapBinding
import java.util.concurrent.TimeUnit

class MapFragment : Fragment(), OnMapReadyCallback {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MapViewModel by viewModels()
    private var googleMap: GoogleMap? = null
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<View>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment?
        mapFragment?.getMapAsync(this)

        // Setup Bottom Sheet
        bottomSheetBehavior = BottomSheetBehavior.from(binding.bottomSheet.bottomSheetContainer)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN

        binding.fabReport.setOnClickListener {
            findNavController().navigate(R.id.reportDamageFragment)
        }
        
        binding.bottomSheet.btnSheetReport.setOnClickListener {
            findNavController().navigate(R.id.reportDamageFragment)
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        
        // Custom Map Styling (Silver Theme)
        try {
            val success = googleMap?.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(requireContext(), R.raw.map_style_silver)
            )
            if (success == false) {
                Log.e("MapFragment", "Style parsing failed.")
            }
        } catch (e: Exception) {
            Log.e("MapFragment", "Can't find style. Error: ${e.message}")
        }

        // Default location (Bengaluru)
        val bengaluru = LatLng(12.9716, 77.5946)
        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(bengaluru, 12f))

        viewModel.allRoads.observe(viewLifecycleOwner) { roads ->
            drawRoadPolylines(roads)
            
            // Check if a specific road was passed as an argument
            val selectedRoad = arguments?.getSerializable("selectedRoad") as? Road
            selectedRoad?.let { road ->
                // Small delay to ensure map is ready and polylines are drawn
                focusOnRoad(road)
                // Clear argument after use to prevent re-focusing on rotation
                arguments?.remove("selectedRoad")
            }
        }

        googleMap?.setOnPolylineClickListener { polyline ->
            val road = polyline.tag as? Road
            road?.let { showRoadDetails(it) }
        }
    }

    private fun focusOnRoad(road: Road) {
        if (road.centerLat != 0.0 && road.centerLng != 0.0) {
            val destination = LatLng(road.centerLat, road.centerLng)
            googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(destination, 15f))
            showRoadDetails(road)
        }
    }

    private fun drawRoadPolylines(roads: List<Road>) {
        googleMap?.clear()
        roads.forEach { road ->
            val points = parsePolylinePoints(road.polylinePoints)
            if (points.isNotEmpty()) {
                val color = when {
                    road.healthScore > 80 -> 0xFF388E3C.toInt() // Green
                    road.healthScore >= 50 -> 0xFFFFEB3B.toInt() // Yellow
                    else -> 0xFFD32F2F.toInt() // Red
                }

                val polyline = googleMap?.addPolyline(
                    PolylineOptions()
                        .addAll(points)
                        .color(color)
                        .width(15f)
                        .clickable(true)
                        .startCap(RoundCap())
                        .endCap(RoundCap())
                        .jointType(JointType.ROUND)
                )
                polyline?.tag = road
            }
        }
    }

    private fun parsePolylinePoints(pointsStr: String): List<LatLng> {
        return try {
            pointsStr.split(";").map {
                val latLng = it.split(",")
                LatLng(latLng[0].toDouble(), latLng[1].toDouble())
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun showRoadDetails(road: Road) {
        binding.bottomSheet.textSheetRoadName.text = road.name
        binding.bottomSheet.textHealthPercentage.text = getString(R.string.health_percentage_format, road.healthScore)
        binding.bottomSheet.progressHealth.progress = road.healthScore
        
        // Road Digital Life Book Info
        binding.bottomSheet.textContractor.text = getString(R.string.contractor_format, road.contractorName)
        
        val daysRemaining = TimeUnit.MILLISECONDS.toDays(road.warrantyDate - System.currentTimeMillis())
        binding.bottomSheet.textWarranty.text = if (daysRemaining > 0) {
            getString(R.string.warranty_days_format, daysRemaining)
        } else {
            getString(R.string.warranty_expired)
        }

        // Color based on health
        val colorRes = when {
            road.healthScore > 80 -> R.color.green_vibrant
            road.healthScore >= 50 -> R.color.accent_soft_yellow
            else -> R.color.red_vibrant
        }
        
        val color = resources.getColor(colorRes, null)
        binding.bottomSheet.progressHealth.setIndicatorColor(color)
        
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
