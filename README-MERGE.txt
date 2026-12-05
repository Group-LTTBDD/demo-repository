RentLink-V3-Merged = RentLink-V3-TV2 + photo2

Gộp thêm:
- feature/post/EditRentalListingScreen.kt : form đăng/chỉnh sửa bài (từ photo2, đã đổi package)
- feature/post/PostListingScreen.kt       : tab "Đăng đồ" dùng form trên, lưu Firestore
- feature/post/ListingRepository.kt       : ghi collection "listings"
- navigation/AppNavHost.kt                : tab POST thay PendingScreen bằng PostListingScreen
- firestore.rules                         : dán vào Firebase Console > Firestore > Rules > Publish
- build.gradle.kts (gốc) + gradle.properties : khôi phục ép Kotlin 2.4.0 và in-process compiler

Chưa build Android trong môi trường này; cần Sync + Run trên Android Studio.

=== SQLite (SQLiteOpenHelper) ===
local/AppDb.kt                          : rentlink.db, 3 bảng (search_history, listing_drafts, product_cache), DB_VERSION=2
local/SearchHistoryRepository.kt        : lịch sử tìm kiếm theo tài khoản (tối đa 20 từ, hiện 5 gần nhất)
feature/post/DraftRepository.kt         : bản nháp bài đăng (tự lưu khi gõ, khôi phục khi mở lại, xoá sau khi đăng)
data/repository/ProductCacheRepository.kt : bản sao sản phẩm gần nhất
data/repository/ProductRepository.kt    : có mạng -> lưu cache; mất mạng -> đọc cache + cờ offlineSavedAt
MainActivity.kt                         : AppDb.init + theo dõi mạng (tự tải lại khi mạng quay lại)
SearchScreen.kt / AppNavHost.kt / PostListingScreen.kt / Home+SearchViewModel : nối giao diện
AndroidManifest.xml                     : thêm INTERNET, ACCESS_NETWORK_STATE

=== Yêu thích (SQLite) ===
local/AppDb.kt              : DB_VERSION=3, thêm bảng favorites (nâng cấp từ bản 2 không mất dữ liệu)
local/FavoriteRepository.kt : isFavorite / toggle / remove / count / getAll (theo từng tài khoản)
ProductDetailScreen.kt      : trái tim cạnh tên sản phẩm, lưu vào SQLite
feature/favorites/FavoritesScreen.kt : danh sách yêu thích (route "favorites")
profilescreen.kt            : giao diện Hồ sơ theo thiết kế, mục "Yêu thích" mở danh sách
navigation/AppNavHost.kt    : nối route favorites

=== Quên mật khẩu ===
forgotpasswordscreen.kt : nhập email -> gửi liên kết đặt lại mật khẩu của Firebase (không dùng mã OTP email)
