package com.example.model

enum class DnsProvider(val displayName: String, val primaryDns: String, val secondaryDns: String, val description: String) {
    CLOUDFLARE("Cloudflare Private (1.1.1.1)", "1.1.1.1", "1.0.0.1", "Fastest global DNS resolver with privacy first"),
    GOOGLE("Google Public DNS (8.8.8.8)", "8.8.8.8", "8.8.4.4", "Reliable, high-availability DNS infrastructure"),
    ADGUARD("AdGuard Ad-Blocking DNS", "94.140.14.14", "94.140.15.15", "Filters ads, trackers, and malicious phishing domains"),
    QUAD9("Quad9 Threat Blocking", "9.9.9.9", "149.112.112.112", "Blocks malware, spyware, and botnets"),
    CUSTOM("Custom Encrypted DNS", "1.1.1.1", "8.8.8.8", "User-defined DNS server addresses")
}

data class VpnConfig(
    val killSwitchEnabled: Boolean = true,
    val splitTunnelingEnabled: Boolean = false,
    val bypassedPackages: Set<String> = emptySet(),
    val dnsProvider: DnsProvider = DnsProvider.CLOUDFLARE,
    val customDns1: String = "1.1.1.1",
    val customDns2: String = "1.0.0.1",
    val autoConnectOnWifi: Boolean = true,
    val blockMalwareAndAds: Boolean = true,
    val allowLanTraffic: Boolean = true,
    val mtuSize: Int = 1500,
    val selectedProtocol: VpnProtocol = VpnProtocol.WIREGUARD
)

data class ConnectionLog(
    val id: Long = System.currentTimeMillis(),
    val timestamp: String,
    val tag: String,
    val message: String,
    val level: LogLevel = LogLevel.INFO
)

enum class LogLevel {
    INFO, SUCCESS, WARNING, ERROR
}

data class InstalledApp(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean = false,
    val isBypassed: Boolean = false
)
