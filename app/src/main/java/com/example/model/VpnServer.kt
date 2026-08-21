package com.example.model

enum class ServerCategory(val title: String) {
    RECOMMENDED("Recommended"),
    ALL("All Locations"),
    STREAMING("Streaming & OTT"),
    GAMING("Gaming & Low Ping"),
    P2P("P2P & Torrenting"),
    DOUBLE_VPN("Double Hop VPN")
}

enum class VpnProtocol(val displayName: String, val shortDesc: String, val port: Int) {
    WIREGUARD("WireGuard", "Ultra-fast modern cryptographic protocol", 51820),
    OPENVPN_UDP("OpenVPN (UDP)", "Maximum throughput with military-grade AES-256", 1194),
    OPENVPN_TCP("OpenVPN (TCP)", "Reliable firewall bypass over port 443", 443),
    IKEV2("IKEv2 / IPsec", "Optimized for mobile handshakes & Wi-Fi roaming", 500),
    SHADOWSOCKS("Shadowsocks Obfs", "Obfuscated proxy bypass for restricted networks", 8388)
}

data class VpnServer(
    val id: String,
    val name: String,
    val country: String,
    val city: String,
    val flagEmoji: String,
    val ipAddress: String,
    val pingMs: Int,
    val loadPercentage: Int,
    val category: ServerCategory = ServerCategory.ALL,
    val supportedProtocols: List<VpnProtocol> = listOf(VpnProtocol.WIREGUARD, VpnProtocol.OPENVPN_UDP),
    val isFavorite: Boolean = false,
    val isPremium: Boolean = false,
    val downloadSpeedCapacityMbps: Int = 1000,
    val virtualLocation: Boolean = false
)
