# Werinho Rent

Aplikasi web **rental kendaraan** (sepeda, motor, mobil) berbasis **Spring Boot + Vaadin + JDBC PostgreSQL** dengan **integrasi AI** (OpenAI-compatible). Proyek ini dikerjakan mengikuti standar **Clean Architecture** dari modul praktikum Pemrograman Berbasis Objek (PBO).

Aplikasi memisahkan **katalog kendaraan** (`Vehicle`, master data) dari **transaksi penyewaan** (`Rental`), sehingga satu kendaraan dapat memiliki banyak riwayat rental tanpa duplikasi data.

---

## Daftar Isi

- [Fitur](#fitur)
- [Teknologi](#teknologi)
- [Arsitektur](#arsitektur)
- [Struktur Proyek](#struktur-proyek)
- [Model Domain](#model-domain)
- [Skema Database](#skema-database)
- [Rute dan Hak Akses](#rute-dan-hak-akses)
- [Integrasi AI](#integrasi-ai)
- [Konfigurasi (.env)](#konfigurasi-env)
- [Keamanan Git](#keamanan-git)
- [Prasyarat](#prasyarat)
- [Cara Menjalankan](#cara-menjalankan)
- [Menjalankan Test](#menjalankan-test)
- [Build Produksi](#build-produksi)
- [Troubleshooting](#troubleshooting)
- [Roadmap](#roadmap)

---

## Fitur

### Autentikasi dan Akun
- Registrasi, login, logout.
- Sesi bertahan setelah refresh (Vaadin session + HTTP session + cookie).
- Password di-hash **SHA-256** (hex).
- Role **ADMIN** dan **USER**.
- Admin di-seed otomatis dari `ROOT_USERNAME` / `ROOT_PASSWORD`.
- Profil: ubah nama lengkap, ubah password, unggah foto profil.

### Katalog Kendaraan (master data)
- Tipe kendaraan: **Sepeda (`BICYCLE`)**, **Motor (`MOTORCYCLE`)**, **Mobil (`CAR`)**.
- Data: nama, tipe, brand, nomor plat, harga sewa per hari, foto, status ketersediaan.
- **ADMIN**: tambah, ubah, hapus, dan ubah status ketersediaan kendaraan.
- **USER**: melihat katalog, mencari, memfilter tipe, mengurutkan, dan menyewa.
- Pencarian berdasarkan nama/brand/plat, filter tipe, serta opsi urutan.

### Transaksi Rental
- Penyewaan kendaraan dengan tanggal mulai, tanggal selesai, durasi, dan bukti opsional.
- Total harga dihitung otomatis: `harga per hari x durasi (hari inklusif)`.
- Kendaraan otomatis menjadi **tidak tersedia** saat disewa dan kembali **tersedia** saat selesai/dibatalkan.
- Status rental: **Aktif (`ACTIVE`)**, **Selesai (`COMPLETED`)**, **Dibatalkan (`CANCELLED`)**.
- Cek kepemilikan: user hanya dapat mengubah transaksinya sendiri; admin dapat mengelola semua.
- Dashboard ringkasan: total transaksi, aktif, selesai, dan total pemasukan.
- Pencarian, filter status, dan pengurutan (default: terbaru di atas).

### Integrasi AI
- Tombol **Generate AI** pada dashboard rental.
- AI menerima prompt teks bebas + konteks katalog kendaraan yang tersedia.
- Menghasilkan daftar rekomendasi (`AiGeneratedRental`) dengan preview.
- Hasil rekomendasi dapat disimpan menjadi transaksi `Rental`.
- Proses AI berjalan **asynchronous** dengan `ProgressBar` (Vaadin `@Push`).
- Error dari server AI ditampilkan dengan pesan asli.

### Pengalaman Pengguna
- Layout aplikasi dengan sidebar navigasi dan menu avatar (Profil/Keluar).
- Guard rute: halaman terproteksi dialihkan ke login; rute admin ditolak untuk user biasa.
- Preview gambar/foto dengan modal zoom (`ImagePreviewDialog`).
- Loading indicator global yang responsif.
- Styling kustom (`styles.css`): hover pointer, badge status, header/footer modal, kartu ringkasan.
- PWA (nama dan ikon aplikasi).

---

## Teknologi

| Komponen | Versi / Keterangan |
|---|---|
| Java | 25 |
| Spring Boot | 4.2.0 |
| Build tool | Maven (Maven Wrapper 3.10.2) |
| UI Framework | Vaadin 25.3.4 (Lumo theme, Push) |
| Database | PostgreSQL (JDBC, `JdbcTemplate`) |
| DB (test) | H2 |
| JSON | Jackson 3 (`tools.jackson`) |
| Password hash | SHA-256 (JDK `MessageDigest`) |
| AI | HTTP OpenAI-compatible (JDK `HttpClient`) |
| Coverage | JaCoCo 0.8.14 |
| Test | JUnit 5 (Spring Boot Test) |

---

## Arsitektur

Proyek menerapkan **Clean Architecture** dengan **Dependency Rule**: dependensi selalu mengarah ke dalam (`framework`/`adapter` -> `usecase` -> `domain`). Lapisan `domain` dan `usecase` tidak mengimpor Vaadin maupun Spring UI.

```
            +---------------------------+
            |        Framework          |   Vaadin Views, AuthSession
            |  (UI, session, routing)   |
            +-------------+-------------+
                          |
            +-------------v-------------+
            |         Adapter           |   JDBC, InMemory, AI HTTP,
            | (repository, ai, storage, |   FileStorage, Presenter
            |  presenter)               |
            +-------------+-------------+
                          |
            +-------------v-------------+
            |         Use Case          |   Auth, Vehicle, Rental,
            |     (business logic)      |   RentalAi, User
            +-------------+-------------+
                          |
            +-------------v-------------+
            |          Domain           |   Entity, Enum, Exception,
            |   (model & ports)         |   Repository/AI interfaces,
            +---------------------------+   PasswordHasher
```

Prinsip yang diterapkan:
- **Generic abstraction**: `IRepository<T, ID>`.
- **Port & Adapter**: interface di `domain/repository`, implementasi JDBC/InMemory di `adapter/repository`.
- **Structured domain exceptions**: `DomainException`, `EntityNotFoundException`, `ValidationException`.
- **Use case tanpa I/O UI**: tidak ada komponen Vaadin di `usecase`.
- **Presenter terpisah**: format uang/tanggal bukan tanggung jawab entity.
- **Composition root**: wiring bean terpusat di `config/AppConfig`.

---

## Struktur Proyek

```
Werinho_Rent/
├─ pom.xml
├─ Jenkinsfile
├─ .env                  # konfigurasi lokal (tidak di-commit)
├─ .env.example          # contoh konfigurasi (di-commit)
├─ .gitignore
├─ mvnw / mvnw.cmd
└─ src/
   ├─ main/
   │  ├─ java/org/delcom/werinho_rent/
   │  │  ├─ App.java                    # @SpringBootApplication, @Push, @PWA, DotEnv.load()
   │  │  ├─ DotEnv.java                 # memuat .env ke system properties
   │  │  ├─ config/
   │  │  │  └─ AppConfig.java           # composition root (bean, seed admin, /uploads/**)
   │  │  ├─ domain/
   │  │  │  ├─ PasswordHasher.java      # SHA-256
   │  │  │  ├─ entity/                  # Vehicle, Rental, User, Role, enum, filter, dll.
   │  │  │  ├─ exception/               # DomainException, EntityNotFoundException, ValidationException
   │  │  │  └─ repository/              # IRepository, IVehicleRepository, IRentalRepository,
   │  │  │                              # IUserRepository, IRentalAiService
   │  │  ├─ usecase/
   │  │  │  ├─ AuthUseCase.java
   │  │  │  ├─ VehicleUseCase.java
   │  │  │  ├─ RentalUseCase.java
   │  │  │  ├─ RentalAiUseCase.java
   │  │  │  ├─ UserUseCase.java
   │  │  │  └─ RentalSummary.java
   │  │  ├─ adapter/
   │  │  │  ├─ ai/                      # OpenAiRentalService, InMemoryRentalAiService
   │  │  │  ├─ presenter/               # RentalPresenter (format Rp, tanggal)
   │  │  │  ├─ repository/              # SchemaInitializer, Jdbc*, InMemory*
   │  │  │  └─ storage/                 # FileStorage
   │  │  └─ framework/
   │  │     ├─ auth/                    # AuthSession
   │  │     └─ view/                    # Login, Register, MainLayout, Rental, Vehicle,
   │  │                                 # Profile, Users, UserRentals, PageCard,
   │  │                                 # GridStyles, ImagePreviewDialog, ImageUploadField,
   │  │                                 # LoadingIndicatorInitListener
   │  └─ resources/
   │     ├─ application.yaml
   │     └─ META-INF/resources/
   │        ├─ styles.css
   │        └─ icons/icon.png
   └─ test/java/org/delcom/werinho_rent/  # unit test + H2 + stub AI + smoke test
```

> Folder `src/main/frontend/generated/` adalah hasil generate Vaadin dan tidak perlu diedit manual (sudah di-ignore).

---

## Model Domain

### `Vehicle` (master katalog)

| Field | Tipe | Keterangan |
|---|---|---|
| `id` | `int` | Primary key |
| `name` | `String` | Nama kendaraan |
| `type` | `VehicleType` | `BICYCLE` / `MOTORCYCLE` / `CAR` |
| `brand` | `String` | Brand (opsional) |
| `plateNumber` | `String` | Nomor plat (opsional, mis. sepeda tidak punya) |
| `pricePerDay` | `long` | Harga sewa per hari (Rp) |
| `photoPath` | `String` | Nama file foto di `UPLOAD_DIR` |
| `available` | `boolean` | Status ketersediaan |
| `createdAt` | `Instant` | Waktu dibuat |

### `Rental` (transaksi)

| Field | Tipe | Keterangan |
|---|---|---|
| `id` | `int` | Primary key |
| `userId` | `int` | Penyewa (FK `users`) |
| `username` | `String` | Hasil join untuk tampilan |
| `vehicleId` | `int` | Kendaraan (FK `vehicles`) |
| `vehicleName` | `String` | Hasil join untuk tampilan |
| `vehicleType` | `VehicleType` | Hasil join untuk tampilan |
| `startDate` | `LocalDate` | Tanggal mulai |
| `endDate` | `LocalDate` | Tanggal selesai |
| `durationDays` | `int` | Durasi (inklusif) |
| `totalPrice` | `long` | Total harga |
| `status` | `RentalStatus` | `ACTIVE` / `COMPLETED` / `CANCELLED` |
| `proofPath` | `String` | Bukti transaksi (opsional) |
| `createdAt` | `Instant` | Waktu dibuat |

### `User`

| Field | Tipe |
|---|---|
| `id` | `int` |
| `username` | `String` (unik) |
| `passwordHash` | `String` (SHA-256) |
| `fullName` | `String` |
| `role` | `Role` (`ADMIN` / `USER`) |
| `photoPath` | `String` (opsional) |

### Enum dan Value Object
- `VehicleType`: `BICYCLE`, `MOTORCYCLE`, `CAR` (+ `label()`).
- `RentalStatus`: `ACTIVE`, `COMPLETED`, `CANCELLED` (+ `label()`).
- `SortOption`: `NEWEST_FIRST` (default), `OLDEST_FIRST`, `PRICE_HIGH`, `PRICE_LOW`.
- `VehicleSortOption`: `NEWEST_FIRST`, `NAME_ASC`, `PRICE_LOW`, `PRICE_HIGH`.
- `RentalStatusFilter`: `ALL`, `ACTIVE`, `COMPLETED`, `CANCELLED` (+ `matches`).
- `VehicleTypeFilter`: `ALL`, `BICYCLE`, `MOTORCYCLE`, `CAR` (+ `matches`).
- `AiGeneratedRental`: record rekomendasi AI sebelum disimpan.

---

## Skema Database

Database: **`werinho_rent`**. Tabel dibuat otomatis oleh `SchemaInitializer` (`CREATE TABLE IF NOT EXISTS`) saat aplikasi start.

```sql
CREATE TABLE IF NOT EXISTS users (
    id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    role VARCHAR(20) NOT NULL,
    photo_path VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS vehicles (
    id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    type VARCHAR(20) NOT NULL,
    brand VARCHAR(200),
    plate_number VARCHAR(50),
    price_per_day BIGINT NOT NULL,
    photo_path VARCHAR(500),
    available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS rentals (
    id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id INTEGER NOT NULL,
    vehicle_id INTEGER NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    duration_days INTEGER NOT NULL,
    total_price BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    proof_path VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_rentals_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_rentals_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles(id)
);
```

Relasi: `users 1 - N rentals N - 1 vehicles` (satu kendaraan dapat muncul di banyak transaksi).

---

## Rute dan Hak Akses

| Kategori | Route | View | Akses | Perilaku |
|---|---|---|---|---|
| Public | `/login` | `LoginView` | Anonim | Jika sudah login, dialihkan ke `/`. |
| Public | `/register` | `RegisterView` | Anonim | Jika sudah login, dialihkan ke `/`. |
| Public | `/uploads/**` | `WebMvcConfigurer` | Statis | Foto profil & bukti transaksi. |
| Public | `/icons/**`, `styles.css` | Aset frontend | Statis | Ikon & styling. |
| Protected | `/` | `RentalView` | USER & ADMIN | Dashboard + kartu ringkasan + Generate AI. |
| Protected | `/vehicles` | `VehicleView` | ADMIN penuh; USER baca/sewa | CRUD & ketersediaan hanya ADMIN. |
| Protected | `/profile` | `ProfileView` | USER & ADMIN | Ubah nama, password, foto. |
| Protected (Admin) | `/users` | `UsersView` | ADMIN | Daftar pengguna (read-only). |
| Protected (Admin) | `/user-rentals` | `UserRentalsView` | ADMIN | Transaksi user lain (read-only). |

Mekanisme guard:
- `MainLayout implements BeforeEnterObserver` -> cek `AuthSession.currentUser`, jika kosong `forwardTo(LoginView)`.
- `UsersView` dan `UserRentalsView` -> cek role; jika bukan ADMIN `forwardTo(RentalView)`.
- Cookie sesi: `WERINHOSESSION` (server) dan `werinho_uid` (identitas user). Flag logout mencegah sesi dipulihkan.

---

## Integrasi AI

### Alur
1. User menekan **Generate AI** di `RentalView`.
2. `RentalAiUseCase.generate(prompt)` menyusun konteks: daftar kendaraan **tersedia** + permintaan user.
3. `IRentalAiService` (adapter `OpenAiRentalService`) memanggil endpoint OpenAI-compatible.
4. Model diminta membalas **JSON array** dengan format:
   ```json
   [
     {
       "vehicleName": "Motor Bebek",
       "vehicleType": "MOTORCYCLE",
       "startDate": "2026-05-07",
       "durationDays": 3,
       "estimatedTotalPrice": 225000,
       "notes": "Satu unit motor untuk 2 orang, durasi 3 hari."
     }
   ]
   ```
5. `RentalView` menampilkan preview. User menekan **Tambahkan ke Rental**.
6. `RentalAiUseCase.saveGenerated(...)` mencocokkan `vehicleName` dengan katalog, lalu membuat `Rental` via `RentalUseCase`.

### Konfigurasi AI
Isi di `.env`:

```env
OPENAI_ENDPOINT=https://delcom.org/api/v1
OPENAI_KEY=token_anda
OPENAI_MODEL=deepseek-v4-flash
```

- `OPENAI_ENDPOINT`: base URL; aplikasi menambahkan `/chat/completions`.
- `OPENAI_KEY`: token dengan akses ke Delcom API LLM.
- `OPENAI_MODEL`: model yang tersedia untuk token tersebut.

### Catatan penting
- AI hanya merekomendasikan kendaraan yang **ada di katalog** dan **tersedia**. Tambahkan kendaraan terlebih dahulu sebelum mencoba Generate AI.
- Jika server membalas `401` dengan `"Token ini tidak memiliki akses ke Delcom API LLM"`, token valid secara format namun belum diberi akses. Gunakan token yang diberikan dosen/penyedia.
- Perubahan `.env` dimuat ulang saat restart (termasuk devtools restart), karena `DotEnv` menimpa system property kecuali variabel environment OS sudah diset.

### Uji cepat token (opsional)
```powershell
'{ "model":"deepseek-v4-flash", "messages":[{"role":"user","content":"ping"}] }' | Set-Content body.json
curl.exe -s -w "`nHTTP %{http_code}`n" -X POST "https://delcom.org/api/v1/chat/completions" `
  -H "Authorization: Bearer TOKEN_ANDA" -H "Content-Type: application/json" --data-binary "@body.json"
```
Respons `HTTP 200` menandakan token dan model valid.

---

## Konfigurasi (.env)

Buat file `.env` di root proyek (contoh tersedia di `.env.example`):

```env
APP_PORT=8080

DB_CONNECTION=pgsql
DB_HOST=localhost
DB_PORT=5432
DB_DATABASE=werinho_rent
DB_USERNAME=postgres
DB_PASSWORD=postgres

ROOT_USERNAME=admin
ROOT_PASSWORD=admin

UPLOAD_DIR=uploads

OPENAI_ENDPOINT=https://delcom.org/api/v1
OPENAI_KEY=token_anda
OPENAI_MODEL=deepseek-v4-flash
```

| Variabel | Default | Keterangan |
|---|---|---|
| `APP_PORT` | `8080` | Port server. |
| `DB_HOST` / `DB_PORT` | `localhost` / `5432` | Host & port PostgreSQL. |
| `DB_DATABASE` | `werinho_rent` | Nama database. |
| `DB_USERNAME` / `DB_PASSWORD` | `postgres` / `postgres` | Kredensial DB. |
| `ROOT_USERNAME` / `ROOT_PASSWORD` | `admin` / `admin` | Akun admin yang di-seed. |
| `UPLOAD_DIR` | `uploads` | Folder penyimpanan file unggahan. |
| `OPENAI_ENDPOINT` | `https://delcom.org/api/v1` | Base URL AI. |
| `OPENAI_KEY` | - | Token AI. |
| `OPENAI_MODEL` | - | Nama model AI. |

> `.env` **tidak** di-commit (lihat `.gitignore`); `.env.example` tetap di-commit.

---

## Keamanan Git

Repo ini dilindungi agar data sensitif tidak ikut ter-commit/ter-push.

**Selalu diabaikan (tidak pernah di-commit):**
- `.env` (semua varian, kecuali `.env.example`)
- `uploads/` (foto & bukti transaksi pengguna)
- kunci privat/sertifikat: `*.key`, `*.pem`, `*.p12`, `*.jks`, `id_rsa`, dll.
- dump database: `*.dump`, `*.sql.gz`, `*.sqlite`, `*.db`
- folder `secrets/`, `credentials/`, `application-local.*`, `application-secret.*`

**Pre-commit hook** (`.githooks/pre-commit`) menolak commit jika:
- ada file sensitif yang di-stage, atau
- konten yang ditambahkan mengandung pola rahasia (mis. `llm_...`, `sk-...`, `AKIA...`, `ghp_...`, private key).

Aktifkan hook setelah clone:

```powershell
.\scripts\setup-git.ps1
# atau manual:
git config core.hooksPath .githooks
```

Hook bersifat lokal per-clone; jalankan `setup-git.ps1` sekali per mesin.
Bila false positive: `git commit --no-verify` (gunakan dengan hati-hati).

**Jika rahasia sudah terlanjur ter-commit:**
1. Segera **rotasi/ganti** token/password tersebut (anggap sudah bocor).
2. Hapus dari index: `git rm --cached .env`
3. Bersihkan riwayat dengan `git filter-repo` atau BFG Repo-Cleaner, lalu force-push.
4. Pastikan `.env` tetap ada di lokal (tidak ikut terhapus).

> `.env.example` aman di-commit karena hanya berisi placeholder, bukan nilai rahasia.

## Prasyarat

- **JDK 25** (proyek menargetkan Java 25; JDK yang lebih baru dengan `--release 25` juga dapat dipakai).
- **PostgreSQL** berjalan di `localhost:5432`.
- Koneksi internet untuk mengunduh dependency Maven dan memanggil AI.
- Tidak perlu memasang Maven (gunakan Maven Wrapper `./mvnw`).

---

## Cara Menjalankan

### 1. Siapkan database

```powershell
# PowerShell
$env:PGPASSWORD="postgres"
& "C:\Program Files\PostgreSQL\17\bin\psql.exe" -U postgres -h localhost -c "CREATE DATABASE werinho_rent;"
```

Atau lewat pgAdmin/DBeaver. Tabel dibuat otomatis saat aplikasi start.

### 2. Siapkan konfigurasi

Salin `.env.example` menjadi `.env`, lalu sesuaikan kredensial DB dan token AI.

### 3. Jalankan (development)

```powershell
.\mvnw.cmd spring-boot:run
```

Buka browser: **http://localhost:8080**

Login admin awal: `ROOT_USERNAME` / `ROOT_PASSWORD` (default `admin` / `admin`).

### 4. Alur pemakaian singkat

1. Login sebagai admin.
2. Buka **Katalog Kendaraan** -> **Tambah Kendaraan** (tambahkan sepeda/motor/mobil beserta harga per hari).
3. Buka **Transaksi Rental** -> **Generate AI**, isi prompt, proses, lalu simpan; atau
4. Login sebagai user (`/register`), buka katalog, pilih kendaraan, lalu **Sewa**.
5. Transaksi dapat diselesaikan/dibatalkan dari dashboard. Admin dapat melihat semua transaksi dan daftar pengguna.

---

## Menjalankan Test

```powershell
.\mvnw.cmd clean verify
```

Cakupan test:
- Unit test domain/usecase (`PasswordHasher`, `Auth`, `Vehicle`, `Rental`, `RentalAi`, presenter).
- Test JDBC menggunakan **H2** (`JdbcRepositoryTest`).
- Test adapter AI menggunakan **stub HTTP lokal** (`OpenAiRentalServiceTest`), tanpa memanggil server AI nyata.
- Smoke test wiring composition root (`AppTest`).

Laporan coverage JaCoCo: `target/site/jacoco/index.html` (folder `framework/view` dan `framework/auth` dikecualikan).

---

## Build Produksi

```powershell
.\mvnw.cmd clean package -Pproduction
java -jar target\Werinho_Rent-0.0.1-SNAPSHOT.jar
```

> Untuk menjalankan JAR, wajib menggunakan profil `production` Vaadin. Tanpa `-Pproduction`, `java -jar` dapat gagal dengan error `vaadin-dev-server not found`.

---

## Troubleshooting

| Gejala | Penyebab umum | Solusi |
|---|---|---|
| `FATAL: database "werinho_rent" does not exist` | Database belum dibuat | Buat database sebelum run. |
| Gagal konek DB saat start | `DB_*` di `.env` salah / PostgreSQL mati | Periksa `.env` dan service PostgreSQL. |
| AI membalas `401` | Token tidak punya akses / masih placeholder | Gunakan token valid; lihat pesan asli server di aplikasi. |
| AI membalas `422 "Kolom messages wajib diisi"` | Body JSON rusak (mis. BOM saat uji manual) | Kirim JSON valid tanpa BOM. |
| `vaadin-dev-server not found` saat `java -jar` | Build tanpa profil `production` | `.\mvnw.cmd clean package -Pproduction`. |
| Perubahan `.env` tidak terbaca | JVM lama masih menyimpan nilai lama | Restart aplikasi sepenuhnya. |
| Upload tidak tampil | Folder `uploads/` belum ada / path salah | `FileStorage` membuat folder otomatis; periksa `UPLOAD_DIR`. |

---

## Roadmap

- **Marketplace / host**: user dapat mendaftarkan kendaraan miliknya sendiri dengan persetujuan admin sebelum tampil di katalog.
- Notifikasi/riwayat pembayaran dan integrasi payment gateway.
- Kalender ketersediaan per tanggal (mencegah bentrok jadwal).
- Laporan pendapatan dan ekspor data.
- Peran tambahan (mis. operator) dan audit log.

---

## Catatan Akademik

Proyek ini merupakan adaptasi studi kasus modul **PBO 2026 (Pertemuan 6): Integrasi AI Spring Boot + Vaadin + OpenAI**, dengan domain **rental kendaraan**. Pola lintas produk (auth, JDBC, `FileStorage`, `MainLayout`, profil, role, AI) mengikuti proyek referensi latihan Todo List, sedangkan entity, repository, use case, presenter, skema, dan UI disesuaikan ke domain rental.

- Referensi pola latihan: `https://github.com/auxtern/abdullah-ubaid-p6-pbo2026-springboot-todolist`
- Prinsip wajib: Dependency Rule, generic abstraction, structured domain exceptions, use case tanpa I/O UI, presenter terpisah, port & adapter, composition root, auth & role, persistensi PostgreSQL, dan file upload.