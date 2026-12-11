package com.networktoolbox.feature.lanscan.data

import android.system.ErrnoException
import android.system.Os
import android.system.OsConstants
import android.system.StructTimeval
import com.networktoolbox.feature.lanscan.domain.model.LanReachabilityOutcome
import com.networktoolbox.feature.lanscan.domain.model.LanReachabilityTrace
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.ThreadLocalRandom
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible

/** A connected IPv4 ping socket accepts replies from the requested peer. The kernel
 * assigns the identifier and checksum. A matching sequence and payload correlate the reply. */
internal suspend fun probeLanEcho(target: String, timeoutMs: Int): LanReachabilityTrace =
    runInterruptible(Dispatchers.IO) {
        val started = System.nanoTime()
        try {
            val address = InetAddress.getByName(target)
            val fd = Os.socket(OsConstants.AF_INET, OsConstants.SOCK_DGRAM, OsConstants.IPPROTO_ICMP)
            try {
                Os.setsockoptTimeval(fd, OsConstants.SOL_SOCKET, OsConstants.SO_RCVTIMEO,
                    StructTimeval.fromMillis(timeoutMs.toLong()))
                Os.connect(fd, address, 0)
                val request = ByteArray(16)
                ThreadLocalRandom.current().nextBytes(request)
                request.fill(0, 0, 6)
                request[0] = 8 // ICMP Echo Request
                Os.write(fd, request, 0, request.size)
                val response = ByteArray(64)
                val peer = InetSocketAddress(0)
                val length = Os.recvfrom(fd, response, 0, response.size, 0, peer)
                if (peer.address == address && matchesEchoReply(request, response, length)) {
                    LanReachabilityTrace(LanReachabilityOutcome.SUCCESS, (System.nanoTime() - started) / 1_000_000)
                } else {
                    LanReachabilityTrace(LanReachabilityOutcome.FAILURE)
                }
            } finally {
                Os.close(fd)
            }
        } catch (error: ErrnoException) {
            val outcome = if (error.errno == OsConstants.EAGAIN || error.errno == OsConstants.ETIMEDOUT)
                LanReachabilityOutcome.TIMEOUT else LanReachabilityOutcome.FAILURE
            LanReachabilityTrace(outcome)
        } catch (_: IOException) {
            LanReachabilityTrace(LanReachabilityOutcome.FAILURE)
        } catch (_: SecurityException) {
            LanReachabilityTrace(LanReachabilityOutcome.FAILURE)
        }
    }

internal fun matchesEchoReply(request: ByteArray, reply: ByteArray, size: Int): Boolean =
    size == request.size && size >= 8 && reply.size >= size &&
        reply[0] == 0.toByte() && reply[1] == 0.toByte() &&
        (6 until size).all { reply[it] == request[it] }
