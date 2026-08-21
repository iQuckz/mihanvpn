package com.example.data

import com.example.model.ConnectionLog
import com.example.model.LogLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ConnectionLogRepository {
    private val _logs = MutableStateFlow<List<ConnectionLog>>(initialLogs)
    val logs: StateFlow<List<ConnectionLog>> = _logs.asStateFlow()

    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

    fun addLog(tag: String, message: String, level: LogLevel = LogLevel.INFO) {
        val newLog = ConnectionLog(
            timestamp = timeFormat.format(Date()),
            tag = tag,
            message = message,
            level = level
        )
        _logs.update { (listOf(newLog) + it).take(150) }
    }

    fun clearLogs() {
        _logs.value = emptyList()
    }

    companion object {
        private val initialLogs = listOf(
            ConnectionLog(
                timestamp = "00:00:01.120",
                tag = "CORE",
                message = "SuperVPN cryptographic engine initialized successfully. Ready.",
                level = LogLevel.SUCCESS
            ),
            ConnectionLog(
                timestamp = "00:00:01.125",
                tag = "TUNNEL",
                message = "Routing table initialized with default MTU 1500.",
                level = LogLevel.INFO
            )
        )
    }
}
