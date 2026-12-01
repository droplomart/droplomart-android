package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import java.util.UUID

/**
 * Local storage manager for device identification and persistence.
 * When the app is opened for the first time, a unique random device_id
 * is generated and persisted in local SharedPreferences.
 */
object DeviceStorage {
    private const val TAG = "DeviceStorage"
    private const val PREFS_NAME = "droplomart_prefs"
    private const val KEY_DEVICE_ID = "device_id"
    private const val KEY_PLACED_ORDERS = "device_placed_order_ids"

    @Volatile
    private var cachedDeviceId: String? = null

    /**
     * Retrieves the persisted device_id from local storage.
     * If the app is opened for the first time or no device_id exists yet,
     * generates a unique random UUID-based device_id and persists it.
     */
    fun getOrCreateDeviceId(context: Context): String {
        cachedDeviceId?.let { return it }

        synchronized(this) {
            cachedDeviceId?.let { return it }

            val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            var deviceId = prefs.getString(KEY_DEVICE_ID, null)

            if (deviceId.isNullOrBlank()) {
                deviceId = "dev_" + UUID.randomUUID().toString().replace("-", "")
                prefs.edit().putString(KEY_DEVICE_ID, deviceId).apply()
                Log.d(TAG, "Generated and persisted new unique device_id: $deviceId")
            } else {
                Log.d(TAG, "Retrieved persisted device_id: $deviceId")
            }

            cachedDeviceId = deviceId
            return deviceId
        }
    }

    fun getDeviceId(context: Context): String {
        return getOrCreateDeviceId(context)
    }

    /**
     * Records an order ID that was placed by this device.
     */
    fun recordPlacedOrder(context: Context, orderId: String) {
        if (orderId.isBlank()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentSet = prefs.getStringSet(KEY_PLACED_ORDERS, emptySet())?.toMutableSet() ?: mutableSetOf()
        currentSet.add(orderId)
        prefs.edit().putStringSet(KEY_PLACED_ORDERS, currentSet).apply()
        Log.d(TAG, "Recorded order $orderId for device")
    }

    /**
     * Returns the set of all order IDs placed by this specific device.
     */
    fun getPlacedOrderIds(context: Context): Set<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getStringSet(KEY_PLACED_ORDERS, emptySet()) ?: emptySet()
    }

    /**
     * Checks whether an order ID was placed on this device.
     */
    fun isOrderPlacedOnDevice(context: Context, orderId: String): Boolean {
        return getPlacedOrderIds(context).contains(orderId)
    }

    /**
     * Removes an order ID from the device's placed order set.
     */
    fun removePlacedOrder(context: Context, orderId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val currentSet = prefs.getStringSet(KEY_PLACED_ORDERS, emptySet())?.toMutableSet() ?: mutableSetOf()
        currentSet.remove(orderId)
        prefs.edit().putStringSet(KEY_PLACED_ORDERS, currentSet).apply()
    }
}
