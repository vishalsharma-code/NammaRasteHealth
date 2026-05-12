package com.nammaraste.health.ui.report

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.nammaraste.health.data.local.db.AppDatabase
import com.nammaraste.health.data.local.entity.DamageReport

class ReportsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val damageReportDao = db.damageReportDao()

    val allReports: LiveData<List<DamageReport>> = damageReportDao.getAllReports().asLiveData()
}
