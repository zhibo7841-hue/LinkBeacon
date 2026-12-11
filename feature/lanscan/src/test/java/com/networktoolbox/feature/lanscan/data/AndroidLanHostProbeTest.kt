package com.networktoolbox.feature.lanscan.data

import com.networktoolbox.core.network.tcp.TcpPortChecker
import com.networktoolbox.core.network.tcp.TcpProbeResult
import com.networktoolbox.feature.lanscan.domain.model.LanDiscoveryMethod
import com.networktoolbox.feature.lanscan.domain.model.LanReachabilityTrace
import com.networktoolbox.feature.lanscan.domain.model.LanReachabilityOutcome
import com.networktoolbox.feature.lanscan.domain.model.LanScanProbeConfig
import com.networktoolbox.feature.lanscan.domain.model.LanTcpOutcome
import java.util.concurrent.CopyOnWriteArrayList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AndroidLanHostProbeTest {
    @Test
    fun `reachability success skips tcp fallback`() = kotlinx.coroutines.test.runTest {
        val checkedPorts = CopyOnWriteArrayList<Int>()
        val probe = AndroidLanHostProbe(
            echo = { _, _ -> LanReachabilityTrace(LanReachabilityOutcome.SUCCESS, 12) },
            tcpPortChecker = FakeTcpPortChecker(checkedPorts),
        )

        val result = probe.probe("192.168.1.10", LanScanProbeConfig(targetOnLocalLink = true))

        assertEquals(listOf(LanDiscoveryMethod.REACHABILITY), result.evidence.map { it.method })
        assertEquals(0, checkedPorts.size)
        assertEquals(12L, result.latencyMs)
    }

    @Test
    fun `reachability failure falls back to tcp 445`() = kotlinx.coroutines.test.runTest {
        val checkedPorts = CopyOnWriteArrayList<Int>()
        val probe = AndroidLanHostProbe(
            echo = { _, _ -> LanReachabilityTrace(LanReachabilityOutcome.FAILURE) },
            tcpPortChecker = FakeTcpPortChecker(
                checkedPorts = checkedPorts,
                successful = { port -> port == 445 },
            ),
        )

        val result = probe.probe("192.168.1.10", LanScanProbeConfig(targetOnLocalLink = true))

        assertEquals(listOf(80, 443, 22, 445), checkedPorts)
        assertEquals(LanDiscoveryMethod.TCP, result.evidence.single().method)
        assertEquals(445, result.evidence.single().successfulPort)
        assertTrue(result.hasPositiveEvidence)
    }

    @Test
    fun `reachability failure can discover a printer on tcp 9100`() =
        kotlinx.coroutines.test.runTest {
            val checkedPorts = CopyOnWriteArrayList<Int>()
            val probe = AndroidLanHostProbe(
                echo = { _, _ -> LanReachabilityTrace(LanReachabilityOutcome.FAILURE) },
                tcpPortChecker = FakeTcpPortChecker(
                    checkedPorts = checkedPorts,
                    successful = { port -> port == 9_100 },
                ),
            )

            val result = probe.probe("192.168.1.20", LanScanProbeConfig(targetOnLocalLink = true))

            assertEquals(listOf(80, 443, 22, 445, 53, 9_100), checkedPorts)
            assertEquals(9_100, result.evidence.single().successfulPort)
        }

    @Test
    fun `tcp fallback stops after the first positive response`() = kotlinx.coroutines.test.runTest {
        val checkedPorts = CopyOnWriteArrayList<Int>()
        val probe = AndroidLanHostProbe(
            echo = { _, _ -> LanReachabilityTrace(LanReachabilityOutcome.FAILURE) },
            tcpPortChecker = FakeTcpPortChecker(
                checkedPorts = checkedPorts,
                successful = { port -> port == 22 },
            ),
        )

        probe.probe("192.168.1.11", LanScanProbeConfig(targetOnLocalLink = true))

        assertEquals(listOf(80, 443, 22), checkedPorts)
    }

    @Test
    fun `connection refused is not host discovery evidence`() =
        kotlinx.coroutines.test.runTest {
            val checkedPorts = CopyOnWriteArrayList<Int>()
            val probe = AndroidLanHostProbe(
                echo = { _, _ -> LanReachabilityTrace(LanReachabilityOutcome.FAILURE) },
                tcpPortChecker = FakeTcpPortChecker(
                    checkedPorts = checkedPorts,
                    response = { host, port, _ ->
                        TcpProbeResult(host, port, false, null, "Connection refused")
                    },
                ),
            )

            val result = probe.probe("192.168.1.12", LanScanProbeConfig(targetOnLocalLink = true))

            assertFalse(result.hasPositiveEvidence)
            assertEquals(listOf(80, 443, 22, 445, 53, 9_100), checkedPorts)
        }

    @Test
    fun `tcp open after reachability failure discovers host and stops remaining ports`() =
        kotlinx.coroutines.test.runTest {
            val checkedPorts = CopyOnWriteArrayList<Int>()
            val probe = AndroidLanHostProbe(
                echo = { _, _ -> LanReachabilityTrace(LanReachabilityOutcome.FAILURE) },
                tcpPortChecker = FakeTcpPortChecker(
                    checkedPorts = checkedPorts,
                    response = { host, port, _ ->
                        if (port == 443) {
                            TcpProbeResult(host, port, true, 7, null)
                        } else {
                            TcpProbeResult(host, port, false, null, "Connection refused")
                        }
                    },
                ),
            )

            val result = probe.probe("192.168.1.14", LanScanProbeConfig(targetOnLocalLink = true))

            assertEquals(listOf(80, 443), checkedPorts)
            assertTrue(result.hasPositiveEvidence)
            assertEquals(LanDiscoveryMethod.TCP, result.evidence.single().method)
            assertEquals(443, result.evidence.single().successfulPort)
            assertTrue(result.evidence.single().detail.orEmpty().contains("succeeded"))
        }

    @Test
    fun `refused timeout unreachable and generic failures are not discovery evidence`() =
        kotlinx.coroutines.test.runTest {
            val errors = listOf("Connection refused", "Timeout", "Unreachable", "Unknown error")
            errors.forEach { errorMessage ->
                val probe = AndroidLanHostProbe(
                    echo = { _, _ -> LanReachabilityTrace(LanReachabilityOutcome.FAILURE) },
                    tcpPortChecker = FakeTcpPortChecker(
                        checkedPorts = CopyOnWriteArrayList(),
                        response = { host, port, _ ->
                            TcpProbeResult(host, port, false, null, errorMessage)
                        },
                    ),
                )

                assertFalse(
                    "Failure '$errorMessage' must not discover a host.",
                    probe.probe("192.168.1.15", LanScanProbeConfig(targetOnLocalLink = true)).hasPositiveEvidence,
                )
            }
        }

    @Test
    fun `mixed refused timeout and open results use only the open port`() =
        kotlinx.coroutines.test.runTest {
            val checkedPorts = CopyOnWriteArrayList<Int>()
            val probe = AndroidLanHostProbe(
                echo = { _, _ -> LanReachabilityTrace(LanReachabilityOutcome.FAILURE) },
                tcpPortChecker = FakeTcpPortChecker(
                    checkedPorts = checkedPorts,
                    response = { host, port, _ ->
                        when (port) {
                            22 -> TcpProbeResult(host, port, true, 9, null)
                            443 -> TcpProbeResult(host, port, false, null, "Timeout")
                            else -> TcpProbeResult(host, port, false, null, "Connection refused")
                        }
                    },
                ),
            )

            val result = probe.probe("192.168.1.16", LanScanProbeConfig(targetOnLocalLink = true))

            assertEquals(listOf(80, 443, 22), checkedPorts)
            assertEquals(22, result.evidence.single().successfulPort)
        }

    @Test
    fun `host probe trace preserves reachability and tcp outcomes`() = kotlinx.coroutines.test.runTest {
        val probe = AndroidLanHostProbe(
            echo = { _, _ -> LanReachabilityTrace(LanReachabilityOutcome.FAILURE) },
            tcpPortChecker = FakeTcpPortChecker(
                checkedPorts = CopyOnWriteArrayList(),
                response = { host, port, _ ->
                    when (port) {
                        80 -> TcpProbeResult(host, port, false, null, "Connection refused")
                        443 -> TcpProbeResult(host, port, false, null, "Timeout")
                        22 -> TcpProbeResult(host, port, true, 9, null)
                        else -> TcpProbeResult(host, port, false, null, "Unknown error")
                    }
                },
            ),
        )

        val trace = probe.probeWithTrace("192.168.1.17", LanScanProbeConfig(targetOnLocalLink = true))

        assertEquals(LanReachabilityOutcome.FAILURE, trace.reachability.outcome)
        assertEquals(
            listOf(LanTcpOutcome.REFUSED, LanTcpOutcome.TIMEOUT, LanTcpOutcome.OPEN),
            trace.tcpProbes.map { it.outcome },
        )
        assertTrue(trace.discovered)
        assertEquals(LanDiscoveryMethod.TCP, trace.discoveryMethod)
        assertEquals(22, trace.successfulPort)
    }

    @Test
    fun `all fallback ports failing produces no discovered evidence`() =
        kotlinx.coroutines.test.runTest {
            val probe = AndroidLanHostProbe(
                echo = { _, _ -> LanReachabilityTrace(LanReachabilityOutcome.FAILURE) },
                tcpPortChecker = FakeTcpPortChecker(
                    checkedPorts = CopyOnWriteArrayList(),
                    successful = { false },
                ),
            )

            val result = probe.probe("192.168.1.13", LanScanProbeConfig(targetOnLocalLink = true))

            assertTrue(result.evidence.isEmpty())
        }

    @Test fun echoMustMatchTypeCodeSequenceAndPayload() {
        val request = ByteArray(16) { it.toByte() }.apply { this[0] = 8 }
        val reply = request.copyOf().apply { this[0] = 0; this[1] = 0 }
        assertTrue(matchesEchoReply(request, reply, reply.size))
        for (offset in listOf(0, 1, 6, 7, 8, 15)) {
            val changed = reply.copyOf().apply { this[offset] = (this[offset] + 1).toByte() }
            assertFalse(matchesEchoReply(request, changed, changed.size))
        }
        assertFalse(matchesEchoReply(request, reply, 7))
    }

    private class FakeTcpPortChecker(
        private val checkedPorts: MutableList<Int>,
        private val successful: (Int) -> Boolean = { false },
        private val refusedPort: Int? = null,
        private val response: ((String, Int, Int) -> TcpProbeResult)? = null,
    ) : TcpPortChecker {
        override suspend fun check(host: String, port: Int, timeoutMs: Int): TcpProbeResult {
            checkedPorts += port
            return response?.invoke(host, port, timeoutMs) ?: when {
                port == refusedPort -> TcpProbeResult(host, port, false, null, "Connection refused")
                successful(port) -> TcpProbeResult(host, port, true, 8, null)
                else -> TcpProbeResult(host, port, false, null, "Timeout")
            }
        }
    }

    @Test
    fun routedDnsInterceptionRemainsAnOpenTraceWithoutDiscoveringADevice() =
        kotlinx.coroutines.test.runTest {
            val probe = AndroidLanHostProbe(
                echo = { _, _ -> LanReachabilityTrace(LanReachabilityOutcome.TIMEOUT) },
                tcpPortChecker = FakeTcpPortChecker(mutableListOf(), successful = { it == 53 }),
            )
            val trace = probe.probeWithTrace("10.0.0.3", LanScanProbeConfig(targetOnLocalLink = false))
            assertEquals(LanTcpOutcome.OPEN, trace.tcpProbes.last().outcome)
            assertFalse(trace.discovered)
            assertTrue(probe.probe("10.0.0.3", LanScanProbeConfig()).evidence.isEmpty())
        }
}
