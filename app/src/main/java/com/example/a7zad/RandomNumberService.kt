package com.example.a7zad

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RandomNumberService : Service() {

    private val binder = LocalBinder()
    private var job: Job? = null
    private var currentNumber: Int = 0
    private var listener: ((Int) -> Unit)? = null

    inner class LocalBinder : Binder() {
        fun getService(): RandomNumberService = this@RandomNumberService
    }

    override fun onBind(intent: Intent): IBinder {
        startGenerating()
        return binder
    }

    override fun onUnbind(intent: Intent?): Boolean {
        stopGenerating()
        listener = null
        return false
    }

    fun setListener(listener: (Int) -> Unit) {
        this.listener = listener
    }

    private fun startGenerating() {
        job = CoroutineScope(Dispatchers.Main).launch {
            while (true) {
                currentNumber = (0..100).random()
                listener?.invoke(currentNumber)
                delay(1000)
            }
        }
    }

    private fun stopGenerating() {
        job?.cancel()
        job = null
    }

    fun getCurrentNumber(): Int = currentNumber
}