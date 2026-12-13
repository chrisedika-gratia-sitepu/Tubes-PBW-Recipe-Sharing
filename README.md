# Recipe Sharing

Aplikasi web berbagi resep masakan berbasis **Spring Boot + Thymeleaf + PostgreSQL**.
Pengguna dapat mendaftar, login, menulis resep (dengan banyak kategori dan foto),
mencari resep, melihat detail resep, serta mengelola resep miliknya sendiri.
Admin memiliki halaman khusus untuk mengelola pengguna dan kategori.

---

## Fitur Utama

### Pengguna umum
- Registrasi akun dengan validasi (username unik, password & konfirmasi password).
- Login/logout berbasis session dengan password ter-hash BCrypt.
- Beranda berisi resep terbaru, filter kategori, pencarian, dan carousel gambar.
- Halaman "Lihat Semua Resep" dengan filter kategori, pencarian, dan paginasi server-side (6 resep per halaman).
- Halaman detail resep.
- Dashboard pengguna untuk CRUD resep milik sendiri:
  - tambah resep dengan multi-kategori dan upload foto,
  - edit dan hapus resep,
  - pencarian resep milik sendiri.
- Halaman statis "Tentang Kami".

### Admin
- Manajemen pengguna: cari, urutkan (A-Z / Z-A), paginasi 6 baris per halaman, dan hapus pengguna.
- Manajemen kategori: tambah, hapus, cari, urutkan, paginasi, dan statistik "Kategori Terpopuler".
- Seluruh proses pencarian, pengurutan, dan paginasi admin dilakukan di **controller (server-side)**, bukan JavaScript.

---

## Struktur Folder

```text
Tubes-PBW-Recipe-Sharing/
├── build.gradle.kts              # Konfigurasi build Gradle, dependency, dan versi Java
├── settings.gradle.kts           # Nama root project Gradle
├── gradlew / gradlew.bat         # Gradle Wrapper (Linux/macOS & Windows)
├── gradle/                       # File wrapper Gradle
├── README.md                     # Dokumentasi proyek (file ini)
├── uploads/                      # Hasil upload foto resep saat aplikasi berjalan (gitignored)
│   └── recipes/
├── storage/                      # Aset gambar tambahan; tidak dirujuk langsung oleh kode aplikasi
│   └── recipes/
├── bin/, build/, .gradle/        # Output build/IDE/cache (generated, tidak perlu diedit)
└── src/
    ├── main/
    │   ├── java/tubes_recipe_sharing/
    │   │   ├── TubesApplication.java
    │   │   ├── LoginController.java
    │   │   ├── Admin/
    │   │   ├── config/
    │   │   ├── Home/
    │   │   ├── Recipe/
    │   │   └── User/
    │   └── resources/
    │       ├── application.properties
    │       ├── Tabel_Query.sql
    │       ├── Data_dummy.sql
    │       ├── templates/
    │       └── static/
    └── test/java/tubes_recipe_sharing/
        └── TubesApplicationTests.java
```

---

## Penjelasan Package Java

### `tubes_recipe_sharing` (root)

| File | Fungsi |
|---|---|
| `TubesApplication.java` | Entry point aplikasi Spring Boot (`main` method). |
| `LoginController.java` | Menangani `GET /login` dan `POST /login`, menyimpan user ke session, logout, serta redirect berdasarkan role (admin/user). |

### `config/`

| File | Fungsi |
|---|---|
| `SecurityConfig.java` | Mendefinisikan bean `PasswordEncoder` (BCrypt) untuk hashing & pencocokan password. |
| `WebConfig.java` | Mengatur resource handler `/uploads/**` agar foto hasil upload dilayani dari folder fisik `uploads/` dan gambar contoh dari `classpath:/static/uploads/`. |

### `User/`

| File | Fungsi |
|---|---|
| `User.java` | Model pengguna + anotasi validasi (`@NotBlank`, `@Size`) dan field role. |
| `UserRepository.java` | Interface operasi user (`save`, `findByUsername`). |
| `JdbcUserRepository.java` | Implementasi repository memakai `JdbcTemplate` (INSERT user, SELECT by username case-insensitive). |
| `UserService.java` | Logika bisnis registrasi & login: cek duplikat username, cocokkan konfirmasi password, hash BCrypt, verifikasi password. |
| `UserController.java` | Menangani `GET /register` dan `POST /register` beserta validasi form. |

### `Recipe/`

| File | Fungsi |
|---|---|
| `Recipe.java` | Model resep (Lombok) + field hasil JOIN (kategori, penulis) dan helper `getPhotoUrl()` untuk path gambar yang aman. |
| `Category.java` | Model kategori sederhana (`id`, `name`) untuk dropdown/checkbox. |
| `JdbcRecipeRepository.java` | Seluruh query resep & kategori: CRUD resep, relasi multi-kategori, pencarian, filter kategori, detail publik, serta query paginasi halaman "Lihat Semua". |
| `DashboardController.java` | CRUD resep milik user yang login: tampil dashboard, tambah, edit, update, hapus, upload foto, dan validasi input. |

### `Home/`

| File | Fungsi |
|---|---|
| `HomeController.java` | Beranda (`GET /`), detail resep (`GET /recipes/{id}`), dan halaman Tentang Kami (`GET /tentang-kita`). |
| `LihatSemuaController.java` | Halaman `GET /recipes`: filter kategori, pencarian, dan paginasi 6 resep per halaman. |

### `Admin/`

| File | Fungsi |
|---|---|
| `AdminController.java` | Halaman admin pengguna & kategori: pencarian, pengurutan, paginasi 6 baris, tambah/hapus kategori, hapus pengguna, serta proteksi akses role admin. |
| `AdminUserRepository.java` | Query daftar pengguna (role `user`) beserta jumlah resep, dan hapus pengguna. |
| `AdminCategoryRepository.java` | Query daftar kategori + jumlah resep, kategori terpopuler, cek duplikat, simpan, dan hapus kategori. |
| `UserSummary.java` | Record ringkas data pengguna untuk tabel admin (`id`, `username`, `fullName`, `recipeCount`). |
| `CategorySummary.java` | Record ringkas data kategori untuk tabel admin (`id`, `name`, `recipeCount`). |

---

## Penjelasan `resources`

### File SQL & konfigurasi

| File | Fungsi |
|---|---|
| `application.properties` | Konfigurasi datasource PostgreSQL, Thymeleaf, cache resource, DevTools, dan batas ukuran upload. |
| `Tabel_Query.sql` | Schema database: ekstensi (`citext`, `pg_trgm`), tabel `users`, `categories`, `recipes`, `recipe_categories`, index, dan trigger `updated_at`. |
| `Data_dummy.sql` | Data contoh: akun admin/user, 10 kategori, 15 resep, dan relasi resep-kategori. |

### `templates/` (Thymeleaf)

| Template | Halaman |
|---|---|
| `homepage.html` | Beranda: carousel, filter kategori, pencarian, resep terbaru. |
| `login.html` | Form login. |
| `register.html` | Form registrasi. |
| `dashboard.html` | Dashboard pengguna + form tambah/edit resep dan daftar resep milik user. |
| `lihat-semua.html` | Daftar semua resep dengan filter, pencarian, dan paginasi. |
| `recipe-detail.html` | Detail satu resep. |
| `tentangkita.html` | Halaman statis Tentang Kami. |
| `admin/dashboard-pengguna.html` | Tabel manajemen pengguna (cari, urutkan, paginasi, hapus). |
| `admin/dashboard-kategori.html` | Manajemen kategori + statistik kategori terpopuler. |

### `static/`

| Folder/File | Keterangan |
|---|---|
| `static/css/*.css` | Style per halaman: `homepage.css`, `login.css`, `register.css`, `dashboard.css`, `lihat-semua.css`, `recipe-detail.css`, `tentangkita.css`. |
| `static/css/admin/*.css` | Style halaman admin: `dashboard-pengguna.css`, `dashboard-kategori.css`. |
| `static/js/homepage.js` | Carousel/slideshow beranda. |
| `static/js/login.js` | Validasi form login di sisi klien. |
| `static/js/register.js` | Validasi form registrasi di sisi klien. |
| `static/js/dashboard.js` | Validasi checkbox multi-kategori pada form resep. |
| `static/js/tentangkita.js` | File kosong/placeholder. |
| `static/images/` | Gambar statis: hero beranda, ilustrasi, dan `contoh-makan.jpeg` sebagai foto default resep. |
| `static/uploads/recipes/` | Gambar resep contoh yang ikut di dalam aplikasi dan dilayani lewat `/uploads/recipes/...`. |

> Catatan: halaman admin **tidak memakai file JavaScript** untuk pencarian, pengurutan, maupun paginasi. Semua diproses di `AdminController`.

---
