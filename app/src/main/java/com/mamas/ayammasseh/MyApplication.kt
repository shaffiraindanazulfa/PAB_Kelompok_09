package com.mamas.ayammasseh

import android.app.Application
import com.mamas.ayammasseh.data.remote.ApiClient

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        ApiClient.init(this)
    }
}
