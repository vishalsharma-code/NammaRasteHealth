package com.nammaraste.health.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.nammaraste.health.data.local.db.AppDatabase
import com.nammaraste.health.data.local.entity.Road

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val roadDao = db.roadDao()

    // Observe DB directly so it updates when health is recalculated
    val recentRoads: LiveData<List<Road>> = roadDao.getAllRoads().asLiveData()
}
