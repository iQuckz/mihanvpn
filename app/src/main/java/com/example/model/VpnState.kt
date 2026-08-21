package com.example.model

enum class VpnState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    PAUSED;

    val isConnected: Boolean
        get() = this == CONNECTED

    val isConnecting: Boolean
        get() = this == CONNECTING

    val isDisconnected: Boolean
        get() = this == DISCONNECTED

    val isPaused: Boolean
        get() = this == PAUSED
}
