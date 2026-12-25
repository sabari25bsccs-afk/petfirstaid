package com.petfirstaid.app

import android.app.Application
import com.petfirstaid.app.data.local.PetFirstAidDatabase
import com.petfirstaid.app.data.repository.PetFirstAidRepository
import com.petfirstaid.app.util.NetworkMonitor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration

class PetFirstAidApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: PetFirstAidDatabase
        private set

    lateinit var repository: PetFirstAidRepository
        private set

    lateinit var networkMonitor: NetworkMonitor
        private set

    override fun onCreate() {
        super.onCreate()
        // Configure OSMDroid user agent so OpenStreetMap tiles load properly
        Configuration.getInstance().userAgentValue = packageName

        database = PetFirstAidDatabase.getInstance(this)
        repository = PetFirstAidRepository(database)
        networkMonitor = NetworkMonitor(this)

        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
