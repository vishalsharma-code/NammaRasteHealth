package com.nammaraste.health.ui.common

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.nammaraste.health.data.local.db.AppDatabase
import com.nammaraste.health.data.local.entity.User
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val userDao = db.userDao()

    fun getUser(email: String): LiveData<User?> {
        return userDao.getUserByEmail(email).asLiveData()
    }

    fun saveProfile(user: User) {
        viewModelScope.launch {
            userDao.insertUser(user)
        }
    }
}
