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
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.nammaraste.health.R
import com.nammaraste.health.data.local.entity.Road
import com.nammaraste.health.databinding.FragmentMapBinding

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
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        
        // 5. Custom Map Styling (Silver Theme)
        try {
            val success = googleMap?.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(requireContext(), R.raw.map_style_silver)
            )
            if (success == false) {
                Log.e("MapFragment", "Style parsing failed.")
            }
        } catch (e: Exception) {
            Log.e("MapFragment", "Can't find style. Error: ", e)
        }

        val bengaluru = LatLng(12.9716, 77.5946)
        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(bengaluru, 11f))

        viewModel.allRoads.observe(viewLifecycleOwner) { roads ->
            updateMapMarkers(roads)
        }

        googleMap?.setOnMarkerClickListener { marker ->
            val road = marker.tag as? Road
            road?.let { showRoadDetails(it) }
            false
        }
    }

    private fun showRoadDetails(road: Road) {
        binding.bottomSheet.textSheetRoadName.text = road.name
        binding.bottomSheet.textHealthPercentage.text = "${road.healthScore}%"
        binding.bottomSheet.progressHealth.progress = road.healthScore
        
        // Color based on health
        val color = if (road.healthScore < 50) R.color.red_error else R.color.primary_forest
        binding.bottomSheet.progressHealth.setIndicatorColor(resources.getColor(color, null))
        binding.bottomSheet.textSheetHealthLabel.setTextColor(resources.getColor(color, null))
        
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
    }

    private fun updateMapMarkers(roads: List<Road>) {
        googleMap?.clear()
        roads.forEach { road ->
            val latLng = LatLng(12.9716 + (road.id * 0.01), 77.5946 + (road.id * 0.01))
            
            val markerColor = if (road.healthScore < 50) {
                BitmapDescriptorFactory.HUE_RED
            } else {
                BitmapDescriptorFactory.HUE_GREEN
            }

            val marker = googleMap?.addMarker(
                MarkerOptions()
                    .position(latLng)
                    .title(road.name)
                    .icon(BitmapDescriptorFactory.defaultMarker(markerColor))
            )
            marker?.tag = road
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
