package com.example.expense_tracker

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application entry point. [HiltAndroidApp] generates the Hilt component tree and
 * makes constructor injection available throughout the app.
 */
@HiltAndroidApp
class ExpenseApplication : Application()
