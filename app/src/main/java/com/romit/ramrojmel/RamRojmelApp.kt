package com.romit.ramrojmel

import android.app.Application

class RamRojmelApp : Application() {
    override fun onCreate() {
        super.onCreate()
        System.loadLibrary("sqlcipher")
    }
}
