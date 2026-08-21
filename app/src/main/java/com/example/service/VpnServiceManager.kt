package com.example.service

import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.example.model.VpnConfig
import com.example.model.VpnMetrics
import com.example.model.VpnServer
import com.example.model.VpnState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object VpnServiceManager {

    private val _vpnState = MutableStateFlow(VpnState.DISCONNECTED)
    val vpnState: StateFlow<VpnState> = _vpnState.asStateFlow()

    private val _metrics = MutableStateFlow(VpnMetrics())
    val metrics: StateFlow<VpnMetrics> = _metrics.asStateFlow()

    private val _currentServer = MutableStateFlow<VpnServer?>(null)
    val currentServer: StateFlow<VpnServer?> = _currentServer.asStateFlow()

    private val _config = MutableStateFlow(VpnConfig())
    val config: StateFlow<VpnConfig> = _config.asStateFlow()

    fun updateState(state: VpnState) {
        _vpnState.value = state
    }

    fun updateMetrics(newMetrics: VpnMetrics) {
        _metrics.value = newMetrics
    }

    fun updateServer(server: VpnServer) {
        _currentServer.value = server
    }

    fun updateConfig(newConfig: VpnConfig) {
        _config.value = newConfig
    }

    fun startVpn(context: Context, server: VpnServer, config: VpnConfig) {
        _currentServer.value = server
        _config.value = config
        _vpnState.value = VpnState.CONNECTING

        val intent = Intent(context, SuperVpnService::class.java).apply {
            action = SuperVpnService.ACTION_CONNECT
            putExtra(SuperVpnService.EXTRA_SERVER_ID, server.id)
            putExtra(SuperVpnService.EXTRA_SERVER_NAME, server.name)
            putExtra(SuperVpnService.EXTRA_SERVER_IP, server.ipAddress)
            putExtra(SuperVpnService.EXTRA_SERVER_COUNTRY, server.country)
            putExtra(SuperVpnService.EXTRA_PROTOCOL, config.selectedProtocol.name)
            putExtra(SuperVpnService.EXTRA_DNS_PRIMARY, config.dnsProvider.primaryDns)
            putExtra(SuperVpnService.EXTRA_DNS_SECONDARY, config.dnsProvider.secondaryDns)
            putExtra(SuperVpnService.EXTRA_KILL_SWITCH, config.killSwitchEnabled)
            putExtra(SuperVpnService.EXTRA_SPLIT_TUNNEL, config.splitTunnelingEnabled)
            putStringArrayListExtra(
                SuperVpnService.EXTRA_BYPASS_PACKAGES,
                ArrayList(config.bypassedPackages)
            )
        }
        context.startForegroundService(intent)
    }

    fun stopVpn(context: Context) {
        val intent = Intent(context, SuperVpnService::class.java).apply {
            action = SuperVpnService.ACTION_DISCONNECT
        }
        context.startService(intent)
    }

    fun pauseVpn(context: Context) {
        val intent = Intent(context, SuperVpnService::class.java).apply {
            action = SuperVpnService.ACTION_PAUSE
        }
        context.startService(intent)
    }

    fun resumeVpn(context: Context) {
        val intent = Intent(context, SuperVpnService::class.java).apply {
            action = SuperVpnService.ACTION_RESUME
        }
        context.startService(intent)
    }
}
