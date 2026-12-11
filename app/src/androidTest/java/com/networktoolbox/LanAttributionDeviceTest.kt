package com.networktoolbox

import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import com.networktoolbox.core.network.data.*
import com.networktoolbox.feature.lanscan.data.AndroidLanHostProbe
import com.networktoolbox.feature.lanscan.domain.*
import com.networktoolbox.feature.lanscan.domain.model.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Explicit operator-supplied ranges only. Exercise discovery without enrichment or persistence. */
class LanAttributionDeviceTest {
    @Test fun operatorRange() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        val start = args.getString("lanStart")
        val end = args.getString("lanEnd")
        assumeTrue(start != null && end != null)
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.networktoolbox.wifiqa", context.packageName)
        val repository = AndroidNetworkRepository(context)
        val network = repository.observeNetworkContext().first()
        val range = (LanCustomRangeCalculator().calculate(start!!, end!!) as LanCustomRangeResult.Valid).range
        val probe = AndroidLanHostProbe(AndroidTcpPortChecker())
        val engine = DefaultLanDiscoveryEngine(probe)
        val session = engine.scan(LanScanRequest(network, requestedRange = range),
            currentNetworkContext = { repository.observeNetworkContext().first() })
        assertEquals(LanScanStatus.COMPLETED, session.status)
        assertEquals(range.hostCount, session.scannedHosts)
        Log.i("LanAttributionQA", "range=$start..$end devices=${session.discoveredDevices.size} unconfirmed=${session.unconfirmedTcp.size} stats=${session.statistics}")
        if (range.hostCount == 1) Log.i("LanAttributionQA", "unconfirmedResponses=${session.unconfirmedTcp}")
        for (device in session.discoveredDevices) {
            Log.i("LanAttributionQA", "device=${device.ipAddress} evidence=${device.discoveryEvidence.map { it.method to it.successfulPort }}")
        }
    }
}
