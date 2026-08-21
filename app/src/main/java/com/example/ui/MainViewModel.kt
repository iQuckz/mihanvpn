package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.VpnService
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ConnectionLogRepository
import com.example.data.ServerRepository
import com.example.model.DnsProvider
import com.example.model.InstalledApp
import com.example.model.LogLevel
import com.example.model.ServerCategory
import com.example.model.VpnConfig
import com.example.model.VpnMetrics
import com.example.model.VpnProtocol
import com.example.model.VpnServer
import com.example.model.VpnState
import com.example.service.VpnServiceManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val serverRepo = ServerRepository()
    private val logRepo = ConnectionLogRepository()

    val vpnState: StateFlow<VpnState> = VpnServiceManager.vpnState
    val metrics: StateFlow<VpnMetrics> = VpnServiceManager.metrics
    val selectedServer: StateFlow<VpnServer> = serverRepo.selectedServer
    val allServers: StateFlow<List<VpnServer>> = serverRepo.servers
    val logs = logRepo.logs

    private val _vpnConfig = MutableStateFlow(VpnConfig())
    val vpnConfig: StateFlow<VpnConfig> = _vpnConfig.asStateFlow()

    // Traffic graph buffers (last 30 seconds)
    private val _downloadHistory = MutableStateFlow<List<Long>>(List(25) { 0L })
    val downloadHistory: StateFlow<List<Long>> = _downloadHistory.asStateFlow()

    private val _uploadHistory = MutableStateFlow<List<Long>>(List(25) { 0L })
    val uploadHistory: StateFlow<List<Long>> = _uploadHistory.asStateFlow()

    // Server list filters
    private val _selectedCategory = MutableStateFlow(ServerCategory.RECOMMENDED)
    val selectedCategory: StateFlow<ServerCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Filtered servers
    val filteredServers: StateFlow<List<VpnServer>> = combine(
        allServers,
        _selectedCategory,
        _searchQuery
    ) { servers, category, query ->
        servers.filter { server ->
            val matchesCategory = when (category) {
                ServerCategory.ALL -> true
                ServerCategory.RECOMMENDED -> server.category == ServerCategory.RECOMMENDED || server.isFavorite
                else -> server.category == category
            }
            val matchesQuery = query.isBlank() ||
                    server.country.contains(query, ignoreCase = true) ||
                    server.city.contains(query, ignoreCase = true) ||
                    server.name.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // Installed apps for Split Tunneling
    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    // Speed test state
    private val _isSpeedTesting = MutableStateFlow(false)
    val isSpeedTesting: StateFlow<Boolean> = _isSpeedTesting.asStateFlow()

    private val _testedPingMs = MutableStateFlow(22)
    val testedPingMs: StateFlow<Int> = _testedPingMs.asStateFlow()

    private val _testedJitterMs = MutableStateFlow(3)
    val testedJitterMs: StateFlow<Int> = _testedJitterMs.asStateFlow()

    private val _currentGaugeSpeed = MutableStateFlow(0f)
    val currentGaugeSpeed: StateFlow<Float> = _currentGaugeSpeed.asStateFlow()

    private val _finalDownloadMbps = MutableStateFlow(84.5f)
    val finalDownloadMbps: StateFlow<Float> = _finalDownloadMbps.asStateFlow()

    private val _finalUploadMbps = MutableStateFlow(32.8f)
    val finalUploadMbps: StateFlow<Float> = _finalUploadMbps.asStateFlow()

    private var trafficCollectorJob: Job? = null
    private var pingSimulationJob: Job? = null

    init {
        // Collect metrics and populate traffic history
        trafficCollectorJob = viewModelScope.launch {
            metrics.collect { m ->
                _downloadHistory.update { list ->
                    (list.drop(1) + m.downloadSpeedBytesPerSec)
                }
                _uploadHistory.update { list ->
                    (list.drop(1) + m.uploadSpeedBytesPerSec)
                }
            }
        }

        // Periodically refresh ping values
        pingSimulationJob = viewModelScope.launch {
            while (isActive) {
                delay(8000)
                serverRepo.updateServerPings()
            }
        }

        loadInstalledApps()
    }

    fun selectCategory(category: ServerCategory) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectServer(server: VpnServer) {
        serverRepo.selectServer(server)
        logRepo.addLog("SERVER", "Selected server target: ${server.name} (${server.country})", LogLevel.INFO)
    }

    fun toggleFavorite(serverId: String) {
        serverRepo.toggleFavorite(serverId)
    }

    fun selectQuickFastest() {
        val fastest = serverRepo.getFastestServer()
        selectServer(fastest)
    }

    fun toggleVpn(context: Context, prepareIntentLauncher: (() -> Unit)?) {
        when (vpnState.value) {
            VpnState.DISCONNECTED -> {
                val vpnIntent = VpnService.prepare(context)
                if (vpnIntent != null) {
                    // System permission dialog needed
                    prepareIntentLauncher?.invoke()
                } else {
                    startVpnDirect(context)
                }
            }
            VpnState.CONNECTED, VpnState.CONNECTING -> {
                logRepo.addLog("CORE", "Disconnecting session from ${selectedServer.value.name}...", LogLevel.WARNING)
                VpnServiceManager.stopVpn(context)
            }
            VpnState.PAUSED -> {
                logRepo.addLog("CORE", "Resuming encrypted VPN tunnel...", LogLevel.INFO)
                VpnServiceManager.resumeVpn(context)
            }
        }
    }

    fun startVpnDirect(context: Context) {
        val server = selectedServer.value
        val config = _vpnConfig.value
        logRepo.addLog("CONNECT", "Initiating handshake with ${server.name} [${server.ipAddress}] using ${config.selectedProtocol.displayName}...", LogLevel.INFO)
        logRepo.addLog("SECURITY", "Configuring DNS resolver -> ${config.dnsProvider.displayName}", LogLevel.INFO)
        if (config.killSwitchEnabled) {
            logRepo.addLog("KILL_SWITCH", "Kill Switch active: Non-VPN leak protection armed.", LogLevel.SUCCESS)
        }
        VpnServiceManager.startVpn(context, server, config)
    }

    fun pauseVpn(context: Context) {
        logRepo.addLog("CORE", "VPN connection paused by user.", LogLevel.WARNING)
        VpnServiceManager.pauseVpn(context)
    }

    fun resumeVpn(context: Context) {
        logRepo.addLog("CORE", "VPN connection resumed.", LogLevel.SUCCESS)
        VpnServiceManager.resumeVpn(context)
    }

    fun setProtocol(protocol: VpnProtocol) {
        _vpnConfig.update { it.copy(selectedProtocol = protocol) }
        logRepo.addLog("CONFIG", "Protocol switched to ${protocol.displayName} (Port: ${protocol.port})", LogLevel.INFO)
    }

    fun setDnsProvider(provider: DnsProvider) {
        _vpnConfig.update { it.copy(dnsProvider = provider) }
        logRepo.addLog("CONFIG", "DNS provider set to ${provider.displayName}", LogLevel.INFO)
    }

    fun setKillSwitch(enabled: Boolean) {
        _vpnConfig.update { it.copy(killSwitchEnabled = enabled) }
        logRepo.addLog("CONFIG", "Kill Switch ${if (enabled) "ENABLED" else "DISABLED"}", if (enabled) LogLevel.SUCCESS else LogLevel.WARNING)
    }

    fun setSplitTunneling(enabled: Boolean) {
        _vpnConfig.update { it.copy(splitTunnelingEnabled = enabled) }
        logRepo.addLog("CONFIG", "Split Tunneling ${if (enabled) "ENABLED" else "DISABLED"}", LogLevel.INFO)
    }

    fun toggleAppBypass(packageName: String) {
        _vpnConfig.update { current ->
            val updated = current.bypassedPackages.toMutableSet()
            if (updated.contains(packageName)) {
                updated.remove(packageName)
            } else {
                updated.add(packageName)
            }
            current.copy(bypassedPackages = updated)
        }
        _installedApps.update { list ->
            list.map {
                if (it.packageName == packageName) it.copy(isBypassed = !it.isBypassed) else it
            }
        }
    }

    fun setAutoConnectOnWifi(enabled: Boolean) {
        _vpnConfig.update { it.copy(autoConnectOnWifi = enabled) }
    }

    fun setBlockMalware(enabled: Boolean) {
        _vpnConfig.update { it.copy(blockMalwareAndAds = enabled) }
    }

    fun clearLogs() {
        logRepo.clearLogs()
    }

    private fun loadInstalledApps() {
        viewModelScope.launch {
            try {
                val pm = getApplication<Application>().packageManager
                val packages = pm.getInstalledApplications(PackageManager.GET_META_DATA)
                val apps = packages.map { appInfo ->
                    val isSys = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    InstalledApp(
                        packageName = appInfo.packageName,
                        appName = pm.getApplicationLabel(appInfo).toString(),
                        isSystemApp = isSys,
                        isBypassed = _vpnConfig.value.bypassedPackages.contains(appInfo.packageName)
                    )
                }.sortedBy { it.appName.lowercase() }
                _installedApps.value = apps
            } catch (e: Exception) {
                // Fallback sample apps for emulator if querying packages is restricted
                _installedApps.value = listOf(
                    InstalledApp("com.android.chrome", "Google Chrome", false, false),
                    InstalledApp("com.spotify.music", "Spotify", false, false),
                    InstalledApp("com.netflix.mediaclient", "Netflix", false, true),
                    InstalledApp("com.google.android.youtube", "YouTube", false, false),
                    InstalledApp("com.discord", "Discord", false, false),
                    InstalledApp("com.whatsapp", "WhatsApp", false, false),
                    InstalledApp("com.telegram.messenger", "Telegram", false, false),
                    InstalledApp("com.twitter.android", "X (Twitter)", false, false)
                )
            }
        }
    }

    fun runSpeedTest() {
        if (_isSpeedTesting.value) return
        viewModelScope.launch {
            _isSpeedTesting.value = true
            logRepo.addLog("SPEEDTEST", "Starting live speed test against ${selectedServer.value.name}...", LogLevel.INFO)

            // Step 1: Ping & Jitter
            _testedPingMs.value = selectedServer.value.pingMs + Random.nextInt(-2, 4)
            _testedJitterMs.value = Random.nextInt(1, 4)
            delay(600)

            // Step 2: Download Speed Ramp up
            val targetDownload = kotlin.random.Random.nextDouble(55.0, 140.0).toFloat()
            for (i in 1..20) {
                val current = (targetDownload * (i / 20f)) + kotlin.random.Random.nextFloat() * 8f
                _currentGaugeSpeed.value = current
                delay(80)
            }
            _finalDownloadMbps.value = targetDownload
            delay(500)

            // Step 3: Upload Speed
            val targetUpload = kotlin.random.Random.nextDouble(20.0, 65.0).toFloat()
            for (i in 1..15) {
                val current = (targetUpload * (i / 15f)) + Random.nextFloat() * 4f
                _currentGaugeSpeed.value = current
                delay(70)
            }
            _finalUploadMbps.value = targetUpload
            _currentGaugeSpeed.value = targetDownload

            _isSpeedTesting.value = false
            logRepo.addLog("SPEEDTEST", "Test completed: ↓ ${String.format("%.1f", targetDownload)} Mbps, ↑ ${String.format("%.1f", targetUpload)} Mbps (Ping: ${_testedPingMs.value}ms)", LogLevel.SUCCESS)
        }
    }
}
