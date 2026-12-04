RentLink-V3-Merged = RentLink-V3-TV2 + photo2

Gộp thêm:
- feature/post/EditRentalListingScreen.kt : form đăng/chỉnh sửa bài (từ photo2, đã đổi package)
- feature/post/PostListingScreen.kt       : tab "Đăng đồ" dùng form trên, lưu Firestore
- feature/post/ListingRepository.kt       : ghi collection "listings"
- navigation/AppNavHost.kt                : tab POST thay PendingScreen bằng PostListingScreen
- firestore.rules                         : dán vào Firebase Console > Firestore > Rules > Publish
- build.gradle.kts (gốc) + gradle.properties : khôi phục ép Kotlin 2.4.0 và in-process compiler

Chưa build Android trong môi trường này; cần Sync + Run trên Android Studio.
