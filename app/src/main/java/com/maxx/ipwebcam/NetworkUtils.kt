package com.maxx.ipwebcam

import android.content.Context
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import java.net.Inet4Address
import java.net.NetworkInterface

object NetworkUtils {

    /**
     * Returns the tablet's local Wi-Fi IP address.
     * Example:
     * 192.168.1.50
     */
    fun getLocalIp(context: Context): String {

        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()

            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()

                val addresses = networkInterface.inetAddresses

                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()

                    if (!address.isLoopbackAddress &&
                        address is Inet4Address
                    ) {
                        return address.hostAddress ?: "Unknown"
                    }
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return "Unknown"
    }


    /**
     * Checks whether Wi-Fi is currently connected.
     */
    fun isWifiConnected(context: Context): Boolean {

        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE)
                    as ConnectivityManager

        val network = connectivityManager.activeNetwork
            ?: return false

        val capabilities =
            connectivityManager.getNetworkCapabilities(network)
                ?: return false

        return capabilities.hasTransport(
            NetworkCapabilities.TRANSPORT_WIFI
        )
    }


    /**
     * Returns the current Wi-Fi network name if available.
     */
    @Suppress("DEPRECATION")
    fun getWifiName(context: Context): String {

        val wifiManager =
            context.applicationContext
                .getSystemService(Context.WIFI_SERVICE)
                    as WifiManager

        return wifiManager.connectionInfo.ssid
            ?: "Unknown"
    }
}