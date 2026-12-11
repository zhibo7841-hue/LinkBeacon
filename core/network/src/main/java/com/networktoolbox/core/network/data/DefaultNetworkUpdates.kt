package com.networktoolbox.core.network.data

/** One instance per default-network subscription. Only a complete pair from the current network is published. */
internal class DefaultNetworkUpdates<N : Any, C : Any, L : Any>(
    private val connected: (C, L) -> Unit,
    private val disconnected: () -> Unit,
) {
    private var network: N? = null
    private var capabilities: C? = null
    private var links: L? = null
    private var receivedCallback = false

    // The initial offline check is made outside the callback, after registration.
    @Synchronized fun initiallyOffline() {
        if (!receivedCallback) disconnected()
    }

    @Synchronized fun available(next: N) {
        receivedCallback = true
        if (next == network) return
        network = next
        capabilities = null
        links = null
    }

    @Synchronized fun capabilitiesChanged(owner: N, value: C) {
        if (owner != network) return
        capabilities = value
        links?.let { connected(value, it) }
    }

    @Synchronized fun linksChanged(owner: N, value: L) {
        if (owner != network) return
        links = value
        capabilities?.let { connected(it, value) }
    }

    @Synchronized fun lost(owner: N) {
        receivedCallback = true
        if (network != null && owner != network) return
        network = null
        capabilities = null
        links = null
        disconnected()
    }
}
