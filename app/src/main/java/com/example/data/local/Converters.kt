package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.DeliveryZone
import com.example.data.model.OrderItemSummary
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.SteadfastTrackingLog
import org.json.JSONArray
import org.json.JSONObject

class Converters {

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        if (value == null) return "[]"
        val jsonArray = JSONArray()
        value.forEach { jsonArray.put(it) }
        return jsonArray.toString()
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<String>()
        val jsonArray = JSONArray(value)
        for (i in 0 until jsonArray.length()) {
            list.add(jsonArray.getString(i))
        }
        return list
    }

    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String {
        if (value == null) return "{}"
        val obj = JSONObject()
        value.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String> {
        if (value.isNullOrEmpty()) return emptyMap()
        val map = mutableMapOf<String, String>()
        val obj = JSONObject(value)
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            map[key] = obj.getString(key)
        }
        return map
    }

    @TypeConverter
    fun fromOrderItems(items: List<OrderItemSummary>?): String {
        if (items == null) return "[]"
        val array = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
            obj.put("productId", item.productId)
            obj.put("productTitle", item.productTitle)
            obj.put("quantity", item.quantity)
            obj.put("unitPrice", item.unitPrice)
            obj.put("selectedVariant", item.selectedVariant)
            obj.put("imageUrl", item.imageUrl)
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toOrderItems(value: String?): List<OrderItemSummary> {
        if (value.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<OrderItemSummary>()
        val array = JSONArray(value)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                OrderItemSummary(
                    productId = obj.optLong("productId"),
                    productTitle = obj.optString("productTitle"),
                    quantity = obj.optInt("quantity", 1),
                    unitPrice = obj.optDouble("unitPrice", 0.0),
                    selectedVariant = obj.optString("selectedVariant", ""),
                    imageUrl = obj.optString("imageUrl", "")
                )
            )
        }
        return list
    }

    @TypeConverter
    fun fromTrackingLogs(logs: List<SteadfastTrackingLog>?): String {
        if (logs == null) return "[]"
        val array = JSONArray()
        logs.forEach { log ->
            val obj = JSONObject()
            obj.put("status", log.status)
            obj.put("description", log.description)
            obj.put("timestamp", log.timestamp)
            obj.put("hubLocation", log.hubLocation)
            obj.put("isCompleted", log.isCompleted)
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toTrackingLogs(value: String?): List<SteadfastTrackingLog> {
        if (value.isNullOrEmpty()) return emptyList()
        val list = mutableListOf<SteadfastTrackingLog>()
        val array = JSONArray(value)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                SteadfastTrackingLog(
                    status = obj.optString("status"),
                    description = obj.optString("description"),
                    timestamp = obj.optString("timestamp"),
                    hubLocation = obj.optString("hubLocation"),
                    isCompleted = obj.optBoolean("isCompleted", false)
                )
            )
        }
        return list
    }

    @TypeConverter
    fun fromOrderStatus(status: OrderStatus): String = status.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus = try {
        OrderStatus.valueOf(value)
    } catch (e: Exception) {
        OrderStatus.PENDING
    }

    @TypeConverter
    fun fromPaymentMethod(method: PaymentMethod): String = method.name

    @TypeConverter
    fun toPaymentMethod(value: String): PaymentMethod = try {
        PaymentMethod.valueOf(value)
    } catch (e: Exception) {
        PaymentMethod.CASH_ON_DELIVERY
    }

    @TypeConverter
    fun fromDeliveryZone(zone: DeliveryZone): String = zone.name

    @TypeConverter
    fun toDeliveryZone(value: String): DeliveryZone = try {
        DeliveryZone.valueOf(value)
    } catch (e: Exception) {
        DeliveryZone.INSIDE_DHAKA
    }
}
