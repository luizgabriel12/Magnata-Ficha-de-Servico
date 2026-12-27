package com.magnata.oficina

import android.app.Application
import com.magnata.oficina.data.Repository

class MagnataApp : Application() {
    lateinit var repository: Repository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = Repository(this)
    }
}

