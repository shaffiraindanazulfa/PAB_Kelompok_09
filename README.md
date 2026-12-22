# Mie Ayam Masseh – Tugas Besar PAB Kelompok 09

Aplikasi Android (Kotlin, MVVM) untuk pemesanan dan pembayaran di warung Mie Ayam Masseh,
dengan REST API PHP + MySQL.

```
app/       aplikasi Android (buka folder utama ini di Android Studio)
backend/   REST API, file SQL, dokumentasi Postman
docs/      panduan kode
```

## Menjalankan

1. **Backend**: ikuti `backend/README.md` (salin ke `C:\laragon\www\mie_ayam_masseh_api`, import SQL).
2. **Alamat server**: buka `app/src/main/java/com/mamas/ayammasseh/utils/Constants.kt`.
   - Emulator: `http://10.0.2.2:8080/mie_ayam_masseh_api/`
   - HP asli: `http://<IP laptop>:8080/mie_ayam_masseh_api/`. HP dan laptop harus di WiFi yang sama.
3. Buka project di Android Studio, tunggu Gradle sync, lalu Run.

## Akun demo

| Role | Email | Password |
|---|---|---|
| Admin | admin@mieayammasseh.com | admin123 |
| Customer | budi@gmail.com | customer123 |

## Library

AndroidX (AppCompat, Lifecycle ViewModel/LiveData, RecyclerView, SwipeRefreshLayout),
Material Components, Kotlin Coroutines, Retrofit, Gson, OkHttp, Glide.
