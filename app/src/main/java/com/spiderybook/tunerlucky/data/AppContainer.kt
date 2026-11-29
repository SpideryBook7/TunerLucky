package com.spiderybook.tunerlucky.data

import android.content.Context
import com.spiderybook.tunerlucky.domain.managers.PerformanceManager
import com.spiderybook.tunerlucky.domain.managers.StatsMonitor

/**
 * Lightweight singleton container to share managers across Activities, Services, and Composables
 * without repeated instantiation.
 */
object AppContainer {
    @Volatile
    private var libraryManager: LibraryManager? = null

    @Volatile
    private var statsMonitor: StatsMonitor? = null

    val performanceManager: PerformanceManager by lazy { PerformanceManager() }

    fun libraryManager(context: Context): LibraryManager =
        libraryManager ?: synchronized(this) {
            libraryManager ?: LibraryManager(context.applicationContext).also { libraryManager = it }
        }

    fun statsMonitor(context: Context): StatsMonitor =
        statsMonitor ?: synchronized(this) {
            statsMonitor ?: StatsMonitor(context.applicationContext).also { statsMonitor = it }
        }
}

