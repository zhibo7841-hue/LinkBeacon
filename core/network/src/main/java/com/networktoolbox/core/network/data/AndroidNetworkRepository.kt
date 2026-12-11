package com.networktoolbox.core.network.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import com.networktoolbox.core.network.model.NetworkContext
import com.networktoolbox.core.network.repository.NetworkRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf

class AndroidNetworkRepository(context: Context) : NetworkRepository {
    private val contextReader = AndroidNetworkContextReader(context)
    private val connectivityManager = contextReader.connectivityManager

    override fun observeNetworkContext(): Flow<NetworkContext> {
        val manager = connectivityManager ?: return flowOf(NetworkContext.unknown())

        return callbackFlow {
            val updates = DefaultNetworkUpdates<Network, NetworkCapabilities, LinkProperties>(
                connected = { capabilities, links -> trySend(contextReader.fromCallback(capabilities, links)) },
                disconnected = { trySend(NetworkContext.noActiveNetwork()) },
            )

            // Existing location grant may expose SSID through the shared current-network
            // source. This does not request permission or start a nearby scan.
            val callback = object : ConnectivityManager.NetworkCallback(
                ConnectivityManager.NetworkCallback.FLAG_INCLUDE_LOCATION_INFO,
            ) {
                override fun onAvailable(network: Network) {
                    updates.available(network)
                }

                override fun onCapabilitiesChanged(
                    network: Network,
                    networkCapabilities: NetworkCapabilities,
                ) {
                    updates.capabilitiesChanged(network, networkCapabilities)
                }

                override fun onLinkPropertiesChanged(
                    network: Network,
                    linkProperties: LinkProperties,
                ) {
                    updates.linksChanged(network, linkProperties)
                }

                override fun onLost(network: Network) {
                    updates.lost(network)
                }
            }

            try {
                manager.registerDefaultNetworkCallback(callback)
                if (manager.activeNetwork == null) updates.initiallyOffline()
            } catch (_: SecurityException) {
                trySend(NetworkContext.unknown())
                close()
            } catch (_: RuntimeException) {
                trySend(NetworkContext.unknown())
                close()
            }

            awaitClose {
                runCatching { manager.unregisterNetworkCallback(callback) }
            }
        }.distinctUntilChanged()
    }

}
