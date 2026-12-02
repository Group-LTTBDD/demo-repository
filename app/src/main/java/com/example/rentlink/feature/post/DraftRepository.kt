package com.example.rentlink.feature.post

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.rentlink.local.AppDb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.json.JSONObject

// Bản nháp bài đăng: mỗi tài khoản 1 bản, lưu dạng JSON trong bảng listing_drafts.
// Chỉ lưu phần chữ; ảnh chưa đăng không được lưu trong nháp.
class DraftRepository(context: Context) {
    private val helper = AppDb.get(context)

    // Có nội dung thì lưu; form còn trống thì xoá nháp
    suspend fun saveOrClear(uid: String, l: RentalListing) = withContext(Dispatchers.IO) {
        if (!l.hasContent()) {
            deleteSync(uid)
        } else {
            val json = JSONObject().apply {
                put("name", l.name)
                put("category", l.category)
                put("description", l.description)
                put("condition", l.condition)
                put("tested", l.tested)
                put("accessories", l.accessories)
                put("dailyPrice", l.dailyPrice)
                put("deposit", l.deposit)
                put("area", l.area)
                put("meetingPoint", l.meetingPoint)
                put("deliveryMethod", l.deliveryMethod)
                put("availableFrom", l.availableFrom)
                put("availableUntil", l.availableUntil)
                put("pickupHours", l.pickupHours)
                put("confirmed", l.confirmed)
            }.toString()
            val v = ContentValues().apply {
                put("user_id", uid)
                put("json", json)
                put("updated_at", System.currentTimeMillis())
            }
            helper.writableDatabase.insertWithOnConflict(
                "listing_drafts", null, v, SQLiteDatabase.CONFLICT_REPLACE
            )
        }
        Unit
    }

    suspend fun load(uid: String): RentalListing? = withContext(Dispatchers.IO) {
        helper.readableDatabase.query(
            "listing_drafts", arrayOf("json"), "user_id = ?", arrayOf(uid),
            null, null, null
        ).use { c ->
            if (!c.moveToFirst()) {
                null
            } else {
                runCatching {
                    val o = JSONObject(c.getString(0))
                    RentalListing(
                        name = o.optString("name"),
                        category = o.optString("category"),
                        description = o.optString("description"),
                        condition = o.optString("condition"),
                        tested = o.optBoolean("tested", true),
                        accessories = o.optString("accessories"),
                        dailyPrice = o.optString("dailyPrice"),
                        deposit = o.optString("deposit"),
                        area = o.optString("area"),
                        meetingPoint = o.optString("meetingPoint"),
                        deliveryMethod = o.optString("deliveryMethod"),
                        availableFrom = o.optString("availableFrom"),
                        availableUntil = o.optString("availableUntil"),
                        pickupHours = o.optString("pickupHours"),
                        confirmed = o.optBoolean("confirmed", false)
                    )
                }.getOrNull()
            }
        }
    }

    // Không bị huỷ giữa chừng khi màn hình đóng ngay sau khi đăng bài
    suspend fun clear(uid: String) = withContext(Dispatchers.IO + NonCancellable) {
        deleteSync(uid)
    }

    private fun deleteSync(uid: String) {
        helper.writableDatabase.delete("listing_drafts", "user_id = ?", arrayOf(uid))
    }
}

private fun RentalListing.hasContent(): Boolean = listOf(
    name, description, condition, accessories, dailyPrice,
    deposit, area, meetingPoint, deliveryMethod, pickupHours
).any { it.isNotBlank() }
