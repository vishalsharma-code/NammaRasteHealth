package com.nammaraste.health.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.nammaraste.health.data.local.entity.Road
import com.nammaraste.health.databinding.ItemRoadCardBinding

class RoadAdapter(
    private var roads: List<Road>,
    private val onRoadClick: (Road) -> Unit
) : RecyclerView.Adapter<RoadAdapter.RoadViewHolder>() {

    class RoadViewHolder(val binding: ItemRoadCardBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoadViewHolder {
        val binding = ItemRoadCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RoadViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RoadViewHolder, position: Int) {
        val road = roads[position]
        holder.binding.textRoadName.text = road.name
        holder.binding.textHealthScore.text = "Score: ${road.healthScore}"
        
        holder.itemView.setOnClickListener {
            onRoadClick(road)
        }
    }

    override fun getItemCount(): Int = roads.size

    fun updateData(newRoads: List<Road>) {
        this.roads = newRoads
        notifyDataSetChanged()
    }
}
