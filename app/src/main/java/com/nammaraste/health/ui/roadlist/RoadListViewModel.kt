package com.nammaraste.health.ui.roadlist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.nammaraste.health.data.local.entity.Road

class RoadListViewModel : ViewModel() {

    private val _roads = MutableLiveData<List<Road>>()
    val roads: LiveData<List<Road>> = _roads

    init {
        _roads.value = listOf(
            Road(1, "MG Road", 5.2, 85),
            Road(2, "Brigade Road", 1.2, 45),
            Road(3, "Bannerghatta Road", 12.5, 30),
            Road(4, "Indiranagar 100ft Road", 3.0, 92),
            Road(5, "Old Airport Road", 8.4, 65),
            Road(6, "Koramangala 80ft Road", 2.5, 78)
        )
    }
}
