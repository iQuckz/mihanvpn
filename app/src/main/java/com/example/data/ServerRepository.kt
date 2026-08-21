package com.example.data

import com.example.model.ServerCategory
import com.example.model.VpnProtocol
import com.example.model.VpnServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

class ServerRepository {

    private val _servers = MutableStateFlow<List<VpnServer>>(defaultServerList)
    val servers: StateFlow<List<VpnServer>> = _servers.asStateFlow()

    private val _selectedServer = MutableStateFlow<VpnServer>(defaultServerList[0])
    val selectedServer: StateFlow<VpnServer> = _selectedServer.asStateFlow()

    fun selectServer(server: VpnServer) {
        _selectedServer.value = server
    }

    fun toggleFavorite(serverId: String) {
        _servers.update { list ->
            list.map {
                if (it.id == serverId) it.copy(isFavorite = !it.isFavorite) else it
            }
        }
        if (_selectedServer.value.id == serverId) {
            _selectedServer.update { it.copy(isFavorite = !it.isFavorite) }
        }
    }

    suspend fun refreshLivePings() {
        val currentList = _servers.value
        val updated = currentList.map { server ->
            val realPing = measureSocketPing(server.ipAddress)
            val loadDelta = (-1..1).random()
            val newLoad = (server.loadPercentage + loadDelta).coerceIn(12, 95)
            server.copy(
                pingMs = if (realPing > 0) realPing else (server.pingMs + (-2..2).random()).coerceIn(10, 250),
                loadPercentage = newLoad
            )
        }
        _servers.value = updated
        val currentSel = _selectedServer.value
        val matchInUpdated = updated.find { it.id == currentSel.id }
        if (matchInUpdated != null) {
            _selectedServer.value = matchInUpdated
        }
    }

    private suspend fun measureSocketPing(ip: String): Int {
        return withContext(Dispatchers.IO) {
            try {
                val start = System.currentTimeMillis()
                val socket = Socket()
                socket.connect(InetSocketAddress(ip, 443), 800)
                val latency = (System.currentTimeMillis() - start).toInt()
                socket.close()
                latency.coerceIn(8, 300)
            } catch (e: Exception) {
                -1
            }
        }
    }

    fun getFastestServer(): VpnServer {
        return _servers.value.minByOrNull { it.pingMs } ?: defaultServerList[0]
    }

    companion object {
        val defaultServerList = listOf(
            VpnServer(
                id = "us-nyc-01",
                name = "United States #01 (Fastest)",
                country = "United States",
                city = "New York",
                flagEmoji = "🇺🇸",
                ipAddress = "142.250.190.46",
                pingMs = 18,
                loadPercentage = 34,
                category = ServerCategory.RECOMMENDED,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.OPENVPN_UDP, VpnProtocol.IKEV2),
                isFavorite = true,
                downloadSpeedCapacityMbps = 2500
            ),
            VpnServer(
                id = "us-sfo-02",
                name = "Silicon Valley #02",
                country = "United States",
                city = "San Francisco",
                flagEmoji = "🇺🇸",
                ipAddress = "104.244.42.1",
                pingMs = 24,
                loadPercentage = 48,
                category = ServerCategory.STREAMING,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.OPENVPN_UDP),
                isFavorite = false,
                downloadSpeedCapacityMbps = 2000
            ),
            VpnServer(
                id = "uk-lon-01",
                name = "United Kingdom #04 (10 Gbps)",
                country = "United Kingdom",
                city = "London",
                flagEmoji = "🇬🇧",
                ipAddress = "185.199.108.153",
                pingMs = 32,
                loadPercentage = 52,
                category = ServerCategory.RECOMMENDED,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.OPENVPN_TCP),
                isFavorite = true,
                downloadSpeedCapacityMbps = 10000
            ),
            VpnServer(
                id = "de-fra-01",
                name = "Germany Frankfurt Hub",
                country = "Germany",
                city = "Frankfurt",
                flagEmoji = "🇩🇪",
                ipAddress = "138.201.200.12",
                pingMs = 29,
                loadPercentage = 41,
                category = ServerCategory.P2P,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.OPENVPN_UDP, VpnProtocol.SHADOWSOCKS),
                isFavorite = false,
                downloadSpeedCapacityMbps = 5000
            ),
            VpnServer(
                id = "jp-tyo-01",
                name = "Tokyo Ultra Low Latency",
                country = "Japan",
                city = "Tokyo",
                flagEmoji = "🇯🇵",
                ipAddress = "133.242.18.5",
                pingMs = 45,
                loadPercentage = 63,
                category = ServerCategory.GAMING,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.IKEV2),
                isFavorite = false,
                downloadSpeedCapacityMbps = 2500
            ),
            VpnServer(
                id = "sg-sin-01",
                name = "Singapore Cloud Gateway",
                country = "Singapore",
                city = "Singapore",
                flagEmoji = "🇸🇬",
                ipAddress = "128.199.204.1",
                pingMs = 52,
                loadPercentage = 38,
                category = ServerCategory.STREAMING,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.SHADOWSOCKS),
                isFavorite = false,
                downloadSpeedCapacityMbps = 5000
            ),
            VpnServer(
                id = "nl-ams-01",
                name = "Netherlands Privacy Node",
                country = "Netherlands",
                city = "Amsterdam",
                flagEmoji = "🇳🇱",
                ipAddress = "194.109.6.92",
                pingMs = 31,
                loadPercentage = 27,
                category = ServerCategory.P2P,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.OPENVPN_UDP),
                isFavorite = true,
                downloadSpeedCapacityMbps = 10000
            ),
            VpnServer(
                id = "ch-zur-01",
                name = "Switzerland SafeHaven",
                country = "Switzerland",
                city = "Zurich",
                flagEmoji = "🇨🇭",
                ipAddress = "193.134.25.1",
                pingMs = 35,
                loadPercentage = 22,
                category = ServerCategory.DOUBLE_VPN,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.OPENVPN_TCP),
                isFavorite = false,
                downloadSpeedCapacityMbps = 5000
            ),
            VpnServer(
                id = "ca-tor-01",
                name = "Canada East",
                country = "Canada",
                city = "Toronto",
                flagEmoji = "🇨🇦",
                ipAddress = "142.44.215.1",
                pingMs = 28,
                loadPercentage = 36,
                category = ServerCategory.STREAMING,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.OPENVPN_UDP),
                isFavorite = false,
                downloadSpeedCapacityMbps = 2500
            ),
            VpnServer(
                id = "se-sto-01",
                name = "Sweden Glacier Node",
                country = "Sweden",
                city = "Stockholm",
                flagEmoji = "🇸🇪",
                ipAddress = "192.36.125.18",
                pingMs = 39,
                loadPercentage = 30,
                category = ServerCategory.P2P,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.OPENVPN_UDP),
                isFavorite = false,
                downloadSpeedCapacityMbps = 5000
            ),
            VpnServer(
                id = "au-syd-01",
                name = "Australia Sydney Gaming",
                country = "Australia",
                city = "Sydney",
                flagEmoji = "🇦🇺",
                ipAddress = "139.130.4.5",
                pingMs = 78,
                loadPercentage = 44,
                category = ServerCategory.GAMING,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.IKEV2),
                isFavorite = false,
                downloadSpeedCapacityMbps = 2500
            ),
            VpnServer(
                id = "is-rey-01",
                name = "Iceland High-Freedom Vault",
                country = "Iceland",
                city = "Reykjavik",
                flagEmoji = "🇮🇸",
                ipAddress = "193.107.86.2",
                pingMs = 58,
                loadPercentage = 19,
                category = ServerCategory.DOUBLE_VPN,
                supportedProtocols = listOf(VpnProtocol.WIREGUARD, VpnProtocol.OPENVPN_UDP),
                isFavorite = false,
                downloadSpeedCapacityMbps = 5000
            )
        )
    }
}
