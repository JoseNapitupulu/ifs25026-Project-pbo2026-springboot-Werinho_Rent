# DengkeLog

Aplikasi web **Logbook Tangkapan Ikan Danau Toba dari Cerita Pemancing Berbasis AI** berbasis **Java 25 + Spring Boot 4.2.0 + Vaadin 25.3.4 + JDBC PostgreSQL** dengan **integrasi AI** (OpenAI-compatible). Proyek ini dibangun menerapkan **Clean Architecture**, **testing JaCoCo 100%**, **CI/CD Jenkins (8 stage)**, **SonarQube**, **Trivy**, dan **deploy Delcom**.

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
- [Cara Menjalankan](#cara-menjalankan)
- [Testing & Coverage (JaCoCo 100%)](#testing--coverage-jacoco-100)
- [CI/CD (Jenkins, Trivy, SonarQube, Deploy Delcom)](#cicd-jenkins-trivy-sonarqube-deploy-delcom)
- [Troubleshooting](#troubleshooting)

---

## Fitur

### Autentikasi dan Akun
- Registrasi akun baru, login (`/login`), dan logout.
- Validasi username unik dan panjang password **minimal 8 karakter** saat registrasi maupun ubah password.
- Password di-hash menggunakan **BCrypt (salted & adaptive)** via `spring-security-crypto` (`BCryptPasswordEncoder`).
- Sesi bertahan setelah refresh murni di sisi server (`HttpSession` / `DENGKELOGSESSION` dengan `HttpOnly` & `SameSite=Lax`, rotasi session ID saat login, dan `session.invalidate()` saat logout — tanpa cookie UID/UUID klien).
- Role **ADMIN** dan **USER**, dengan seed admin otomatis dari `ROOT_USERNAME` / `ROOT_PASSWORD`.
- Halaman **Profil** (`/profile`): ubah nama lengkap, ubah password, dan unggah foto profil.

### Logbook Tangkapan Ikan (`/`)
- CRUD catatan tangkapan ikan: **jenis ikan**, **berat (gram)**, **metode tangkap** (`PANCING`, `JARING`, `BUBU`), **lokasi di Danau Toba**, dan **foto tangkapan** (opsional).
- **Kartu Ringkasan**: total catatan tangkapan, total berat (gram/kg), rata-rata berat, tangkapan terberat, dan sebaran jumlah per metode tangkap.
- **Pencarian, Filter, dan Pengurutan**: cari berdasarkan jenis ikan/lokasi, filter metode tangkap, dan urutkan (default: **terbaru di atas**).
- **Kepemilikan data**: setiap pengguna hanya dapat mengelola catatan tangkapannya sendiri.
- **Konfirmasi hapus** sebelum menghapus catatan tangkapan.
- **Preview Foto**: klik thumbnail foto untuk membuka modal zoom (`ImagePreviewDialog`).

### Integrasi AI (Ekstraksi Cerita Pemancing)
- Tombol **Generate AI** pada dashboard logbook tangkapan.
- Pengguna menuliskan cerita memancing bebas (misalnya: *"Pagi ini di Dermaga Balige saya mancing dapat dua ekor mujair sekitar 300 gram dan satu ikan mas hampir sekilo"*).
- Proses pemanggilan AI berjalan **asynchronous** (`CompletableFuture` + `ui.access` + `@Push`) dengan indikator `ProgressBar`.
- AI mengembalikan JSON array terstruktur (`AiGeneratedTangkapan`), ditampilkan pada tabel **preview**, lalu pengguna menekan **Simpan Semua** untuk menyimpannya ke database.

### Fitur Admin
- **Daftar Pengguna (`/users`)**: melihat seluruh pengguna terdaftar beserta role dan foto profil.
- **Tangkapan Pengguna (`/user-catches`)**: memantau logbook tangkapan dan ringkasan milik pengguna lain secara *read-only*.

---

## Teknologi

| Komponen | Versi / Keterangan |
|---|---|
| Java | 25 |
| Spring Boot | 4.2.0 |
| Build Tool | Maven Wrapper (`mvnw` / `mvnw.cmd`, Maven 3.10.2) |
| UI Framework | Vaadin 25.3.4 (Lumo theme, `@Push`, `@PWA`) + Static HTML `/login` (`LoginController`) |
| Database Runtime | PostgreSQL (JDBC `JdbcTemplate`, tanpa ORM) |
| Database Test | H2 (in-memory) |
| Keamanan Password | BCrypt (`spring-security-crypto` — `BCryptPasswordEncoder`) |
| JSON | Jackson 3 (`tools.jackson`) |
| Integrasi AI | OpenAI-compatible HTTP API (JDK `HttpClient`) |
| Testing & Coverage | JUnit 5 + Mockito + JaCoCo 0.8.14 (**100%** INSTRUCTION, BRANCH, LINE, METHOD, CLASS) |
| CI/CD & Kualitas | Jenkins (8 stage), Trivy, SonarQube, Delcom Deployment |

---

## Arsitektur

Proyek menerapkan **Clean Architecture** dengan **Dependency Rule** (`framework`/`adapter` → `usecase` → `domain`):

```text
            +---------------------------+
            |        Framework          |   Vaadin Views, AuthSession,
            |  (UI, web, session)       |   LoginController, UploadController
            +-------------+-------------+
                          |
            +-------------v-------------+
            |         Adapter           |   JDBC & InMemory Repositories,
            | (repository, ai, storage, |   OpenAiTangkapanService,
            |  presenter)               |   FileStorage, TangkapanPresenter
            +-------------+-------------+
                          |
            +-------------v-------------+
            |         Use Case          |   AuthUseCase, UserUseCase,
            |     (business logic)      |   TangkapanUseCase, TangkapanAiUseCase
            +-------------+-------------+
                          |
            +-------------v-------------+
            |          Domain           |   Tangkapan, User, Role, MetodeTangkap,
            |   (model, ports, crypto)  |   Exceptions, IRepository<T, ID>,
            +---------------------------+   ITangkapanAiService, PasswordHasher
```

Prinsip yang diterapkan:
- **Generic Repository**: `IRepository<T, ID>` dipakai ulang oleh `IUserRepository` dan `ITangkapanRepository`.
- **Port & Adapter**: antarmuka di `domain/repository`, implementasi JDBC/InMemory & HTTP AI di `adapter`.
- **Structured Domain Exceptions**: `DomainException`, `EntityNotFoundException`, `ValidationException`.
- **Composition Root**: wiring seluruh `@Bean`, seed admin, dan mapping `/uploads/**` terpusat di `config/AppConfig`.

---

## Struktur Proyek

```text
ifs25026-Project-pbo2026-springboot-Werinho_Rent/
├── pom.xml
├── Jenkinsfile
├── sonar-project.properties
├── .env.example
├── .gitignore
├── .gitattributes
├── .githooks/pre-commit
├── .mvn/maven.config
├── mvnw / mvnw.cmd
└── src/
    ├── main/
    │   ├── java/org/delcom/dengkelog/
    │   │   ├── App.java                          # @SpringBootApplication, @Push, @PWA, DotEnv.load()
    │   │   ├── DotEnv.java                       # Memuat .env ke system properties
    │   │   ├── config/
    │   │   │   └── AppConfig.java                # Composition root (@Bean, seed admin, /uploads/**)
    │   │   ├── domain/
    │   │   │   ├── PasswordHasher.java           # BCryptPasswordEncoder (salted & adaptive)
    │   │   │   ├── entity/                       # Tangkapan, User, Role, MetodeTangkap, MetodeFilter,
    │   │   │   │                                 # SortOption, AiGeneratedTangkapan
    │   │   │   ├── exception/                    # DomainException, EntityNotFoundException, ValidationException
    │   │   │   └── repository/                   # IRepository, IUserRepository, ITangkapanRepository,
    │   │   │                                     # ITangkapanAiService
    │   │   ├── usecase/                          # AuthUseCase, UserUseCase, TangkapanUseCase,
    │   │   │                                     # TangkapanAiUseCase, TangkapanSummary
    │   │   ├── adapter/
    │   │   │   ├── ai/                           # OpenAiTangkapanService, InMemoryTangkapanAiService
    │   │   │   ├── presenter/                    # TangkapanPresenter
    │   │   │   ├── repository/                   # JdbcUserRepository, JdbcTangkapanRepository,
    │   │   │   │                                 # InMemoryRepository, InMemoryUserRepository,
    │   │   │   │                                 # InMemoryTangkapanRepository, SchemaInitializer
    │   │   │   └── storage/                      # FileStorage
    │   │   └── framework/
    │   │       ├── auth/                         # AuthSession
    │   │       ├── web/                          # LoginController (static HTML /login), UploadController
    │   │       └── view/                         # MainLayout, TangkapanView, RegisterView, ProfileView,
    │   │                                         # UsersView, UserCatchesView, PageCard, GridStyles,
    │   │                                         # ImageUploadField, ImagePreviewDialog,
    │   │                                         # LoadingIndicatorInitListener
    │   └── resources/
    │       ├── application.yaml
    │       └── META-INF/resources/
    │           ├── robots.txt
    │           ├── styles.css
    │           └── icons/icon.png
    └── test/
        └── java/org/delcom/dengkelog/
            ├── AppTest.java
            ├── AuthUseCaseTest.java
            ├── JdbcRepositoryTest.java
            ├── OpenAiTangkapanServiceTest.java
            ├── PasswordHasherTest.java
            ├── TangkapanAiUseCaseTest.java
            ├── TangkapanPresenterTest.java
            └── TangkapanUseCaseTest.java
```

---

## Model Domain

| Entitas / Enum | Field / Nilai Utama |
|---|---|
| `User` | `id`, `username`, `passwordHash` (BCrypt), `fullName`, `role` (`ADMIN`, `USER`), `photoPath` |
| `Tangkapan` | `id`, `userId`, `jenisIkan`, `beratGram`, `metode` (`MetodeTangkap`), `lokasi`, `photoPath`, `createdAt` |
| `MetodeTangkap` | `PANCING`, `JARING`, `BUBU` |
| `MetodeFilter` | `ALL`, `PANCING`, `JARING`, `BUBU` |
| `SortOption` | `NEWEST_FIRST` (default), `OLDEST_FIRST`, `HEAVIEST_FIRST`, `LIGHTEST_FIRST`, `NAME_ASC` |
| `AiGeneratedTangkapan` | `jenisIkan`, `beratGram`, `metode`, `lokasi` |
| `TangkapanSummary` | `totalTangkapan`, `totalBeratGram`, `rataRataBeratGram`, `terberat`, `jumlahPancing`, `jumlahJaring`, `jumlahBubu` |

---

## Skema Database

Dibuat otomatis secara idempoten melalui `SchemaInitializer` (JDBC murni dengan `PreparedStatement`, tanpa ORM):

```sql
CREATE TABLE IF NOT EXISTS users (
    id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    role VARCHAR(20) NOT NULL,
    photo_path VARCHAR(500)
);

CREATE TABLE IF NOT EXISTS tangkapan (
    id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    user_id INTEGER NOT NULL,
    jenis_ikan TEXT NOT NULL,
    berat_gram BIGINT NOT NULL,
    metode VARCHAR(20) NOT NULL,
    lokasi TEXT NOT NULL,
    photo_path VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_tangkapan_user FOREIGN KEY (user_id) REFERENCES users(id)
);
```

---

## Rute dan Hak Akses

| Rute | Akses | Keterangan |
|---|---|---|
| `/login` | Publik & Terautentikasi | Halaman login statis HTML5 (ID uji: `login-username`, `login-password`, `login-submit`) |
| `/register` | Publik | Pendaftaran akun baru |
| `/uploads/**`, `/icons/**`, `/robots.txt` | Publik statis | File gambar unggahan, ikon PWA, dan SEO |
| `/`, `/profile` | `USER` & `ADMIN` | Belum login diarahkan ke `/login` |
| `/users`, `/user-catches` | `ADMIN` | `USER` biasa diarahkan ke `/` |

---

## Integrasi AI

- **Port**: `ITangkapanAiService` di `domain/repository`.
- **Adapter**:
  - `OpenAiTangkapanService`: memanggil endpoint OpenAI-compatible (`/chat/completions`) dengan `SYSTEM_PROMPT` berformat JSON-only array `[{"jenisIkan", "beratGram", "metode", "lokasi"}]`, membersihkan markdown fence, mendukung fallback `reasoning_content`, dan memetakan alias metode tangkap.
  - `InMemoryTangkapanAiService`: stub in-memory untuk pengujian tanpa memanggil API eksternal.
- **Alur UI**: input cerita pemancing → eksekusi async (`CompletableFuture` + `ProgressBar`) → preview grid → klik **Simpan Semua**.

---

## Konfigurasi (.env)

Salin `.env.example` menjadi `.env` (jangan pernah commit `.env`):

```env
APP_PORT=8080

DB_CONNECTION=pgsql
DB_HOST=localhost
DB_PORT=5432
DB_DATABASE=pbo2026_tangkaptoba
DB_USERNAME=postgres
DB_PASSWORD=postgres

ROOT_USERNAME=admin
ROOT_PASSWORD=admin

UPLOAD_DIR=uploads

OPENAI_ENDPOINT=https://delcom.org/api/v1
OPENAI_KEY=key
OPENAI_MODEL=nama-model
```

---

## Keamanan Git

Aktifkan pre-commit hook untuk mencegah file sensitif (`.env`, kunci privat, kredensial) ikut ter-commit:

```powershell
git config core.hooksPath .githooks
```

---

## Cara Menjalankan

1. Pastikan PostgreSQL berjalan dan database sesuai `DB_DATABASE` di `.env` sudah dibuat.
2. Jalankan aplikasi secara lokal:

```powershell
.\mvnw.cmd spring-boot:run
```

3. Buka `http://localhost:8080/login` (default admin berasal dari `ROOT_USERNAME` dan `ROOT_PASSWORD`).

---

## Testing & Coverage (JaCoCo 100%)

Jalankan seluruh unit test, pengujian JDBC H2, pengujian HTTP mock AI, dan pengecekan JaCoCo 100% (`INSTRUCTION`, `BRANCH`, `LINE`, `METHOD`, `CLASS` — mengecualikan `**/framework/view/**` dan `**/framework/auth/**`):

```powershell
.\mvnw.cmd clean verify
```

Build produksi lengkap dengan Vaadin production bundle:

```powershell
.\mvnw.cmd -B clean verify -Pproduction
```

---

## CI/CD (Jenkins, Trivy, SonarQube, Deploy Delcom)

Pipeline di `Jenkinsfile` terdiri dari 8 stage:
1. **Checkout** (`alpine:3.21`)
2. **Build & Test** (`eclipse-temurin:25-jdk`, `./mvnw -B clean verify -Pproduction`, JaCoCo 100%)
3. **Trivy Security Scan** (`aquasec/trivy:0.76.1`, `--severity HIGH,CRITICAL --exit-code 1`)
4. **SonarQube Analysis** (`sonar-scanner` + `sonar-project.properties` + `target/site/jacoco/jacoco.xml`)
5. **Quality Gate** (`waitForQualityGate abortPipeline: true`)
6. **Package Application** (`latest-app.zip` + `app.jar`)
7. **Publish Application** (`archiveArtifacts` + publikasi `userContent`)
8. **Deploy Application** (`URL_REDEPLOY` + polling `URL_PROGRESS` ke Delcom)

---

## Troubleshooting

| Gejala | Solusi |
|---|---|
| `database ... does not exist` | Buat database PostgreSQL sesuai `DB_DATABASE` di `.env` |
| `connection refused` | Pastikan layanan PostgreSQL aktif dan `DB_HOST`/`DB_PORT` benar |
| `vaadin-dev-server not found` saat menjalankan JAR | Build JAR dengan profil `-Pproduction` |
| `jacoco:check` gagal | Tambahkan unit test hingga coverage 100% pada layer non-view/auth |
| `Generate AI` gagal | Periksa `OPENAI_ENDPOINT`, `OPENAI_KEY`, dan `OPENAI_MODEL` di `.env` |
