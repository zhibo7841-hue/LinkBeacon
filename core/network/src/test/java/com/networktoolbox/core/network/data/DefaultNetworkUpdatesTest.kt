package com.networktoolbox.core.network.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DefaultNetworkUpdatesTest {
    private val states = mutableListOf<String>()
    private val events = DefaultNetworkUpdates<Int, String, String>(
        { caps, links -> states += "$caps/$links" }, { states += "offline" },
    )

    @Test fun replacementNeverUsesOldLinksOrLateOldLoss() {
        events.available(1)
        events.capabilitiesChanged(1, "wifiA")
        events.linksChanged(1, "A")
        events.available(2)
        events.linksChanged(1, "stale")
        events.capabilitiesChanged(2, "wifiB")
        events.lost(1)
        events.linksChanged(2, "B")
        events.capabilitiesChanged(1, "stale")
        events.linksChanged(2, "B-new")
        assertEquals(listOf("wifiA/A", "wifiB/B", "wifiB/B-new"), states)
    }

    @Test fun initialOfflineAndReconnectAreObservableWithoutAProcessRestart() {
        events.initiallyOffline()
        events.available(1)
        events.linksChanged(1, "IPv6-only")
        events.capabilitiesChanged(1, "cellular")
        events.lost(1)
        events.linksChanged(1, "stale")
        events.available(2)
        events.capabilitiesChanged(2, "VPN")
        events.linksChanged(2, "tunnel")
        assertEquals(listOf("offline", "cellular/IPv6-only", "offline", "VPN/tunnel"), states)
    }

    @Test fun initialOfflineReadCannotOvertakeCallbacks() {
        events.available(7)
        events.capabilitiesChanged(7, "wifi")
        events.initiallyOffline()
        events.linksChanged(7, "up")
        events.initiallyOffline()
        assertEquals(listOf("wifi/up"), states)
    }
}
