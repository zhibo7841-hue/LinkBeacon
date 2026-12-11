package com.networktoolbox

import android.net.ConnectivityManager
import android.net.DnsResolver
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Bundle
import androidx.test.platform.app.InstrumentationRegistry
import com.networktoolbox.core.network.data.*
import com.networktoolbox.core.network.model.ConnectionType
import com.networktoolbox.feature.lanscan.data.*
import com.networktoolbox.feature.lanscan.domain.*
import com.networktoolbox.feature.lanscan.domain.model.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Operator-selected sample. Reports current observations only; never writes devices or History. */
class LanNameComparisonDeviceTest {
    private fun record(value: String) {
        InstrumentationRegistry.getInstrumentation().sendStatus(2, Bundle().apply { putString("stream", "SAMPLE $value\n") })
    }

    @Test fun observedNamesOnSelectedWifi() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        assumeTrue(args.getString("compareNames") == "true")
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.networktoolbox.wifiqa", ctx.packageName)
        val ips = requireNotNull(args.getString("sampleIps")).split(',')
        require(ips.size in 1..3 && ips.all { LanCustomRangeCalculator().calculate(it, it) is LanCustomRangeResult.Valid })
        val cm = ctx.getSystemService(ConnectivityManager::class.java)
        val net = requireNotNull(cm.activeNetwork)
        val facts = AndroidNetworkRepository(ctx).observeNetworkContext().first()
        check(facts.connectionType == ConnectionType.WIFI && facts.vpnActive == false)
        val lease = requireNotNull(AndroidNetworkLeaseProvider(ctx).acquire(facts) {})
        try {
            val generation = System.currentTimeMillis()
            val devices = ips.flatMap { ip ->
                val range = (LanCustomRangeCalculator().calculate(ip, ip) as LanCustomRangeResult.Valid).range
                DefaultLanDiscoveryEngine(AndroidLanHostProbe(AndroidTcpPortChecker())).scan(
                    LanScanRequest(facts, requestedRange = range), { check(lease.revalidate()); facts },
                ).discoveredDevices
            }
            record("local=${facts.ipv4Address} dns=${facts.dnsServers} private=${facts.privateDnsActive} discovered=${devices.map { it.ipAddress }}")
            val shared = listOf(launch {
                DefaultMdnsEnricher(AndroidMdnsDiscovery(ctx)).enrich(devices, facts, generation) {
                    record("mdns ${it.ipAddress} ${it.mdnsDisplayNameCandidate}")
                }
            }, launch {
                DefaultUpnpEnricher(AndroidSsdpDiscovery(ctx), AndroidUpnpDescriptionFetcher(ctx)).enrich(devices, facts, generation) {
                    record("upnp ${it.ipAddress} ${it.upnpDisplayNameCandidate}")
                }
            })
            val host = AndroidLanHostEnricher(ctx).open(facts, generation, lease, this, { lease.valid },
                { ip -> devices.find { it.ipAddress == ip } }) { ip, result ->
                record("host $ip nbstat=${result.nbstatName} sshHint=${result.sshSoftware}")
            }
            try {
                devices.forEach(host::offer)
                host.discoveryCompleted()
                for (ip in ips) {
                    check(lease.revalidate())
                    val name = ip.split('.').reversed().joinToString(".") + ".in-addr.arpa"
                    record("canonical $ip ${AndroidReverseDnsResolver().resolve(ip)}")
                    // Keep full response bytes for offline PTR decoding, including RCODE and TTL.
                    val query = ptrQuestion(name)
                    val answer = withTimeoutOrNull(3500) { platformPtr(net, query) }
                    record("systemPTR $ip ${answer ?: "timeout"}")
                    val servers = facts.dnsServers + listOfNotNull(args.getString("approvedDns"))
                    for (server in servers.distinct()) {
                        val links = requireNotNull(cm.getLinkProperties(net))
                        if (!lease.revalidate() || cm.activeNetwork != net || links.isPrivateDnsActive ||
                            cm.getNetworkCapabilities(net)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) != false ||
                            android.provider.Settings.Global.getString(ctx.contentResolver, "private_dns_mode") == "hostname") {
                            record("directPTR skipped policy"); break
                        }
                        val result = withContext(Dispatchers.IO) {
                            try {
                                DatagramSocket().use { socket ->
                                    net.bindSocket(socket)
                                    socket.connect(InetAddress.getByName(server), 53)
                                    socket.soTimeout = 1200
                                    socket.send(DatagramPacket(query, query.size))
                                    val packet = DatagramPacket(ByteArray(4096), 4096)
                                    socket.receive(packet)
                                    check(packet.data[0] == query[0] && packet.data[1] == query[1])
                                    packet.data.copyOf(packet.length).hex()
                                }
                            } catch (e: java.io.IOException) { e.javaClass.simpleName }
                        }
                        record("directPTR $ip $server $result")
                    }
                }
                shared.joinAll()
                record("hostStats ${host.statistics}")
                assertTrue(lease.revalidate())
            } finally { host.close() }
        } finally { lease.close() }
    }

    private suspend fun platformPtr(network: Network, query: ByteArray): String = suspendCancellableCoroutine { cont ->
        val cancel = android.os.CancellationSignal()
        cont.invokeOnCancellation { cancel.cancel() }
        DnsResolver.getInstance().rawQuery(network, query,
            DnsResolver.FLAG_NO_CACHE_LOOKUP or DnsResolver.FLAG_NO_CACHE_STORE, Executor { it.run() }, cancel,
            object : DnsResolver.Callback<ByteArray> {
                override fun onAnswer(answer: ByteArray, rcode: Int) { cont.resume(answer.hex()) }
                override fun onError(error: DnsResolver.DnsException) { cont.resume("error=${error.code}") }
            })
    }

    private fun ptrQuestion(name: String): ByteArray {
        val id = java.util.concurrent.ThreadLocalRandom.current().nextInt()
        val out = java.io.ByteArrayOutputStream()
        java.io.DataOutputStream(out).use { wire ->
            listOf(id, 0x0100, 1, 0, 0, 0).forEach(wire::writeShort)
            name.split('.').forEach { wire.writeByte(it.length); wire.writeBytes(it) }
            wire.writeByte(0); wire.writeShort(12); wire.writeShort(1)
        }
        return out.toByteArray()
    }

    private fun ByteArray.hex() = joinToString("") { "%02x".format(it) }
}
