package com.hermes.android.app

import android.app.Application
import com.hermes.android.app.runtime.HermesAppRuntime
import com.hermes.android.app.service.HermesCronWorker

class HermesApplication : Application() {
    lateinit var runtime: HermesAppRuntime
        private set

    override fun onCreate() {
        super.onCreate()
        runtime = HermesAppRuntime(this)
        HermesCronWorker.schedulePeriodicSweep(this)
    }

    override fun onTerminate() {
        runtime.close()
        super.onTerminate()
    }
}
