package com.solosoft.hooppulse

import android.app.Application
import com.solosoft.hooppulse.billing.ProManager

class HoopPulseApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ProManager.init(this)
    }
}
