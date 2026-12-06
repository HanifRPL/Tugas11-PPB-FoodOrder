# FoodOrder (Android, Kotlin + Jetpack Compose + Material 3)

## Cara menjalankan
1. Buka folder ini di **Android Studio (Koala / 2024.1+ atau lebih baru)**, JDK 17.
2. Tunggu Gradle sync selesai.
3. **Tambahkan foto makanan** ke `app/src/main/res/drawable/` dengan nama persis:

| File | Makanan |
|------|---------|
| image1.jpg | Nasi Goreng Spesial (juga dipakai di Welcome Screen) |
| image2.jpg | Ayam Geprek |
| image3.jpg | Mie Goreng |
| image4.jpg | Chicken Katsu |
| image5.jpg | Beef Burger |
| image6.jpg | Spaghetti |
| image7.jpg | Es Teh |
| image8.jpg | Matcha Latte |

   Selama foto belum ada, aplikasi tetap jalan dan menampilkan placeholder ikon.
4. Run ke emulator/perangkat (minSdk 26).

## Arsitektur (MVVM)
- `data/local` : Room (Entity, DAO, AppDatabase, DummyData)
- `data/repository` : Repository
- `data/session` : SessionManager (login, Remember Me, tema)
- `domain` : model/aturan bisnis (Pricing, PaymentMethod, dll.)
- `ui/*` : Screen (Compose) + ViewModel per fitur, `ui/components` reusable, `ui/navigation`
- DI manual lewat `AppContainer` dan `AppViewModelProvider` (Hilt opsional, tidak dipakai)

## Catatan
- Pembayaran hanya simulasi lokal. COD ditolak jika total > Rp300.000 (untuk menguji layar Order Failed).
- Password disimpan sebagai hash SHA-256 (simulasi lokal).
- Forgot Password: verifikasi email di DB lokal lalu set password baru (tidak ada email dikirim).
