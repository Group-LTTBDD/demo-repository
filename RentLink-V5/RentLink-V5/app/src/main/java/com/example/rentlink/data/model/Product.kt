package com.example.rentlink.data.model

// Model lưu thông tin sản phẩm cho thuê
data class Product(

    val id: Int,

    // Tên sản phẩm
    val name: String,

    // Giá sản phẩm từ API hiện tại
    val price: Double,

    // Điểm đánh giá
    val rating: Double,

    // Danh mục sản phẩm
    val category: String,

    // Đường dẫn hình ảnh
    val image: String,

    // Giá thuê thực tế sau khi tích hợp Firebase
    val pricePerDay: Int? = null,

    // Địa chỉ sản phẩm
    val location: String = "",

    // Khu vực cho thuê
    val district: String = "",

    // Mã người cho thuê
    val ownerId: String = "",

    // Tên người cho thuê
    val ownerName: String = "",

    // Trạng thái có thể cho thuê
    val available: Boolean? = null,

    // ID tài liệu trên Firestore
    val documentId: String = "",
    val description: String = "",
    val depositVnd: Long? = null,
    val availableFrom: Long? = null,
    val availableUntil: Long? = null
)