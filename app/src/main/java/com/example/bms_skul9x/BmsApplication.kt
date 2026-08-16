package com.example.bms_skul9x

import android.app.Application
import com.example.bms_skul9x.data.ble.BleConnectionManager
import com.example.bms_skul9x.data.ble.BleScanner
import com.example.bms_skul9x.data.repository.BmsRepositoryImpl
import com.example.bms_skul9x.data.storage.BmsPasswordRepositoryImpl
import com.example.bms_skul9x.domain.repository.BmsPasswordRepository
import com.example.bms_skul9x.domain.repository.BmsRepository

class BmsApplication : Application() {

    lateinit var repository: BmsRepository
        private set

    lateinit var passwordRepository: BmsPasswordRepository
        private set

    override fun onCreate() {
        super.onCreate()
        val bleScanner = BleScanner(this)
        val bleConnectionManager = BleConnectionManager(this)
        repository = BmsRepositoryImpl(bleScanner, bleConnectionManager)
        passwordRepository = BmsPasswordRepositoryImpl(this)
    }
}
