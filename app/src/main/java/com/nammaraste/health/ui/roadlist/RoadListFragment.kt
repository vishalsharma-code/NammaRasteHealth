package com.nammaraste.health.ui.roadlist

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammaraste.health.R
import com.nammaraste.health.databinding.FragmentRoadListBinding
import com.nammaraste.health.ui.dashboard.RoadAdapter

class RoadListFragment : Fragment() {

    private var _binding: FragmentRoadListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RoadListViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRoadListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = RoadAdapter(emptyList()) { road ->
            val bundle = Bundle().apply {
                putSerializable("selectedRoad", road)
            }
            findNavController().navigate(R.id.mapFragment, bundle)
        }
        
        binding.recyclerViewRoads.apply {
            this.adapter = adapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        viewModel.roads.observe(viewLifecycleOwner) { roads ->
            adapter.updateData(roads)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
