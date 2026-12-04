package com.example.rentlink.feature.post

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

// Lưu bài đăng cho thuê vào Firestore: collection "listings".
object ListingRepository {
    private val db get() = FirebaseFirestore.getInstance()

    fun create(ownerId: String, l: RentalListing, onDone: (Boolean) -> Unit) {
        val data = hashMapOf(
            "ownerId" to ownerId,
            "name" to l.name.trim(),
            "category" to l.category,
            "description" to l.description.trim(),
            "condition" to l.condition.trim(),
            "tested" to l.tested,
            "accessories" to l.accessories.trim(),
            "dailyPrice" to (l.dailyPrice.toLongOrNull() ?: 0L),
            "deposit" to (l.deposit.toLongOrNull() ?: 0L),
            "area" to l.area.trim(),
            "meetingPoint" to l.meetingPoint.trim(),
            "deliveryMethod" to l.deliveryMethod.trim(),
            "availableFrom" to l.availableFrom,
            "availableUntil" to l.availableUntil,
            "pickupHours" to l.pickupHours.trim(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("listings").add(data).addOnCompleteListener { task ->
            if (!task.isSuccessful) Log.e("ListingRepo", "create failed", task.exception)
            onDone(task.isSuccessful)
        }
    }
}
