package com.networktoolbox.feature.lanscan.data

import com.networktoolbox.core.network.tcp.TcpPortChecker
import com.networktoolbox.core.network.tcp.TcpProbeResult
import com.networktoolbox.feature.lanscan.domain.LanHostProbe
import com.networktoolbox.feature.lanscan.domain.LanHostProbeTraceProvider
import com.networktoolbox.feature.lanscan.domain.model.LanDeviceEvidence
import com.networktoolbox.feature.lanscan.domain.model.LanDiscoveryMethod
import com.networktoolbox.feature.lanscan.domain.model.LanHostProbeTrace
import com.networktoolbox.feature.lanscan.domain.model.LanHostProbeResult
import com.networktoolbox.feature.lanscan.domain.model.LanReachabilityOutcome
import com.networktoolbox.feature.lanscan.domain.model.LanReachabilityTrace
import com.networktoolbox.feature.lanscan.domain.model.LanScanProbeConfig
import com.networktoolbox.feature.lanscan.domain.model.LanTcpOutcome
import com.networktoolbox.feature.lanscan.domain.model.LanTcpProbeTrace
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/**
 * Collects echo replies and TCP evidence for one IPv4 LAN host.
 *
 * A failed reachability attempt is deliberately not treated as an offline
 * result. The limited TCP fallback can still provide positive evidence.
 */
class AndroidLanHostProbe(
    private val tcpPortChecker: TcpPortChecker,
    private val echo: suspend (String, Int) -> LanReachabilityTrace = ::probeLanEcho,
) : LanHostProbe, LanHostProbeTraceProvider {
    override suspend fun probe(
        ipAddress: String,
        config: LanScanProbeConfig,
    ): LanHostProbeResult = probeWithTrace(ipAddress, config).toProbeResult()

    override suspend fun probeWithTrace(
        ipAddress: String,
        config: LanScanProbeConfig,
    ): LanHostProbeTrace {
        currentCoroutineContext().ensureActive()
        val reachabilityTrace = echo(ipAddress, config.reachabilityTimeoutMs)
        if (reachabilityTrace.outcome == LanReachabilityOutcome.SUCCESS) {
            return LanHostProbeTrace(
                ipAddress = ipAddress,
                reachability = reachabilityTrace,
                discovered = true,
                discoveryMethod = LanDiscoveryMethod.REACHABILITY,
            )
        }

        val tcpProbes = mutableListOf<LanTcpProbeTrace>()
        for (port in config.tcpFallbackPorts) {
            currentCoroutineContext().ensureActive()
            val tcpResult = tcpPortChecker.check(
                host = ipAddress,
                port = port,
                timeoutMs = config.tcpTimeoutMs,
            )
            val tcpTrace = tcpResult.toLanTrace()
            tcpProbes += tcpTrace
            if (tcpResult.success) {
                // A routed TCP handshake can terminate at a transparent proxy (observed on DNS).
                // Preserve the OPEN observation in the trace without asserting a remote device.
                if (!config.targetOnLocalLink) break
                return LanHostProbeTrace(
                    ipAddress = ipAddress,
                    reachability = reachabilityTrace,
                    tcpProbes = tcpProbes,
                    discovered = true,
                    discoveryMethod = LanDiscoveryMethod.TCP,
                    successfulPort = port,
                )
            }
        }
        return LanHostProbeTrace(
            ipAddress = ipAddress,
            reachability = reachabilityTrace,
            tcpProbes = tcpProbes,
            discovered = false,
        )
    }
}

private fun LanHostProbeTrace.toProbeResult(): LanHostProbeResult {
    val evidence = when (discoveryMethod) {
        LanDiscoveryMethod.REACHABILITY -> listOf(
            LanDeviceEvidence(
                method = LanDiscoveryMethod.REACHABILITY,
                latencyMs = reachability.latencyMs,
            ),
        )

        LanDiscoveryMethod.TCP -> listOf(
            LanDeviceEvidence(
                method = LanDiscoveryMethod.TCP,
                latencyMs = tcpProbes.lastOrNull { it.outcome == LanTcpOutcome.OPEN }?.latencyMs,
                successfulPort = successfulPort,
                detail = "TCP connection succeeded.",
            ),
        )

        null,
        LanDiscoveryMethod.LOCAL_CONTEXT,
        LanDiscoveryMethod.GATEWAY_CONTEXT,
        -> emptyList()
    }
    return LanHostProbeResult(
        ipAddress = ipAddress,
        evidence = evidence,
        unconfirmedTcp = tcpProbes.lastOrNull { !discovered && it.outcome == LanTcpOutcome.OPEN },
    )
}

private fun TcpProbeResult.toLanTrace(): LanTcpProbeTrace = LanTcpProbeTrace(
    port = port,
    outcome = when {
        success -> LanTcpOutcome.OPEN
        errorMessage.containsIgnoreCase("refused") -> LanTcpOutcome.REFUSED
        errorMessage.containsIgnoreCase("timeout") -> LanTcpOutcome.TIMEOUT
        errorMessage.containsIgnoreCase("unreachable") -> LanTcpOutcome.UNREACHABLE
        else -> LanTcpOutcome.FAILURE
    },
    latencyMs = latencyMs,
    errorMessage = errorMessage?.takeIf(String::isNotBlank),
)

private fun String?.containsIgnoreCase(value: String): Boolean =
    this?.contains(value, ignoreCase = true) == true
