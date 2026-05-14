package com.dairy.ksheera

import android.app.Application
import com.dairy.ksheera.data.db.AppDatabase
import com.dairy.ksheera.data.repository.AppRepository
import com.dairy.ksheera.utils.AppPreferences

class KsheeraApp : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { AppRepository(database) }
    val preferences by lazy { AppPreferences(this) }
}