package com.example.service

import android.service.notification.NotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow

class MediaNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        isConnected.value = true
    }

    override fun onListenerDisconnected() {
        isConnected.value = false
        super.onListenerDisconnected()
    }

    companion object {
        val isConnected = MutableStateFlow(false)
    }
}
