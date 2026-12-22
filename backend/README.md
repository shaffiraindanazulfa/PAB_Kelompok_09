# Mie Ayam Masseh API

REST API untuk aplikasi Android Mie Ayam Masseh (PHP native + MySQL).

## Cara menjalankan di Laragon

1. Salin folder `mie_ayam_masseh_api` ke `C:\laragon\www\`.
2. Jalankan Laragon (Apache + MySQL).
3. Buka phpMyAdmin/HeidiSQL, lalu import
   `database/mie_ayam_masseh.sql`.
   **Import ini menghapus tabel lama beserta isinya.**
4. Cek di browser: `http://localhost/mie_ayam_masseh_api/api/auth/profile.php`
   harus membalas `"Token tidak ditemukan, silakan login"`.
5. Kalau dipakai dari HP/emulator, ganti `localhost` dengan IP laptop
   (lihat `ipconfig`), misal `http://192.168.1.5/mie_ayam_masseh_api/`.
   Emulator Android Studio bisa memakai `http://10.0.2.2/mie_ayam_masseh_api/`.

Pengaturan database ada di `config/database.php`.

## Akun demo

| Role | Email | Password |
|---|---|---|
| Admin | admin@mieayammasseh.com | admin123 |
| Customer | budi@gmail.com | customer123 |

## Struktur folder

```
config/database.php     koneksi database & lama token
helpers/bootstrap.php   dipanggil semua endpoint: header, cek method, token, upload
helpers/response.php    format respons JSON seragam
helpers/formatter.php   merapikan data sebelum dikirim (angka, URL gambar)
api/auth/               register, login, logout, profil
api/products/           menu & kategori
api/cart/               keranjang
api/orders/             checkout & riwayat pesanan
api/payments/           info & upload bukti bayar
api/admin/              kelola menu, kategori, pesanan, verifikasi bayar
uploads/                gambar menu, foto profil, bukti bayar
database/               file SQL
docs/                   daftar API & koleksi Postman
```

## Dokumentasi

- `docs/DAFTAR_API.md` – tabel endpoint, kode status, alur pesanan.
- `docs/Mie_Ayam_Masseh_API.postman_collection.json` – import ke Postman.
  Jalankan request **Login Admin** dan **Login Customer** dulu; token tersimpan otomatis.
  Ubah variabel `base_url` kalau alamat server berbeda.
