package com.example.rentlink

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

data class UserProfile(
    val name: String = "",
    val email: String = "",
    val phone: String = ""
)

object UserRepository {
    private val db get() = FirebaseFirestore.getInstance()

    fun saveProfile(uid: String, profile: UserProfile, onDone: (Boolean) -> Unit) {
        val data = hashMapOf(
            "name" to profile.name,
            "email" to profile.email,
            "phone" to profile.phone,
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("users").document(uid).set(data)
            .addOnCompleteListener { onDone(it.isSuccessful) }
    }

    fun loadProfile(uid: String, onSuccess: (UserProfile?) -> Unit, onError: () -> Unit) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                onSuccess(
                    if (doc.exists()) UserProfile(
                        name = doc.getString("name").orEmpty(),
                        email = doc.getString("email").orEmpty(),
                        phone = doc.getString("phone").orEmpty()
                    ) else null
                )
            }
            .addOnFailureListener { onError() }
    }
}