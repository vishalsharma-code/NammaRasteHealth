package com.nammaraste.health.ui.map

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.nammaraste.health.data.local.db.AppDatabase
import com.nammaraste.health.data.local.entity.Road

class MapViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val roadDao = db.roadDao()

    val allRoads: LiveData<List<Road>> = roadDao.getAllRoads().asLiveData()
}
