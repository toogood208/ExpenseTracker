package com.example.expensetracker

import android.app.Application
import com.example.expensetracker.app.AppContainer

class ExpenseTrackerApplication : Application() {
    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
        appContainer.otpNotificationManager.createChannel()
    }
}
