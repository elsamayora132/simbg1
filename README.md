# SIMBG MBG1: Backend Bahan Baku, Resep, dan Menu Siklus

Backend Spring Boot untuk modul Bahan Baku, Resep, dan Menu Siklus pada Sistem Informasi Program Makan Bergizi Gratis (SIMBG). Modul ini mengelola bahan baku beserta nilai gizi dan harganya, resep yang dihitung otomatis kandungan gizi dan biayanya, penjadwalan resep menjadi menu siklus per kelompok sasaran, alur persetujuan menu, sekolah tujuan menu, statistik biaya, serta endpoint internal untuk SIMBG3 dan SIMBG4.

Dibuat untuk Tugas Individu dan dikembangkan pada Tugas Kelompok APAP (CSIM603026), Fasilkom UI, NPM 2406353250. Frontend ada di repositori terpisah.

## Daftar Isi

1. [Teknologi](#teknologi)
2. [Prasyarat](#prasyarat)
3. [Cara Menjalankan](#cara-menjalankan)
4. [Autentikasi dan Hak Akses](#autentikasi-dan-hak-akses)
5. [Arsitektur](#arsitektur)
6. [Model Data](#model-data)
7. [Alur Status](#alur-status)
8. [Aturan Bisnis](#aturan-bisnis)
9. [Dokumentasi API](#dokumentasi-api)
10. [Pengujian](#pengujian)
11. [Deployment (CI/CD)](#deployment-cicd)
12. [Pemecahan Masalah](#pemecahan-masalah)

## Teknologi

| Bagian | Pilihan |
| --- | --- |
| Bahasa dan build | Java 25, Gradle (Groovy) |
| Kerangka kerja | Spring Boot 4.1.1, Spring Web MVC, Spring Data JPA, Bean Validation |
| Database | PostgreSQL 16 (Docker), H2 hanya untuk tes |
| Keamanan | Spring Security OAuth2 Resource Server, JWT HS256 dari service Profile |
| Pendukung | Lombok, Jackson, RestClient (pemanggilan antar modul) |
| Kualitas | JUnit 5, MockMvc, JaCoCo (gerbang coverage lewat `jacocoTestCoverageVerification`) |

## Prasyarat

- JDK 25
- Docker dan Docker Compose
- Port 15432 (database) dan 8081 (aplikasi) harus bebas
- Service Profile sudah berjalan (penerbit token JWT)
- SIMBG2, SIMBG3, dan SIMBG4 bersifat opsional untuk fitur inti. Tanpa mereka, bahan baku, resep, dan menu tanpa sekolah tetap berjalan. Fitur sekolah tujuan butuh SIMBG2 dan SIMBG3, dan informasi stok butuh SIMBG4.

## Cara Menjalankan

1. Hidupkan database dari folder proyek:

   ```
   docker compose up -d
   ```

   Tunggu sampai `docker ps` menunjukkan `simbg-postgres` berstatus `healthy`.

2. Buat berkas `.env` di folder proyek lalu isi nilainya. Untuk database dari `docker-compose.yaml`:

   ```
   DB_URL=jdbc:postgresql://localhost:15432/simbg1_db
   DB_USERNAME=simbg
   DB_PASSWORD=isi_password_database
   JWT_SECRET=isi_secret_yang_sama_dengan_profile
   API_KEY=isi_kunci_bersama_kelompok
   MBG1_BASE_URL=http://localhost:8081
   MBG2_BASE_URL=http://localhost:8082
   MBG3_BASE_URL=http://localhost:8083
   MBG4_BASE_URL=http://localhost:8084
   MBG5_BASE_URL=http://localhost:8085
   ```

   Variabel yang dibaca aplikasi:

   | Variabel | Isi | Bawaan |
   | --- | --- | --- |
   | `SERVER_PORT` | Port aplikasi | `8081` |
   | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Koneksi PostgreSQL | `jdbc:postgresql://localhost:15432/simbg1_db`, `simbg`, `simbg` |
   | `JWT_SECRET` | Secret JWT yang sama persis dengan Profile (HS256, minimal 32 byte) | wajib diisi |
   | `API_KEY` | Kunci untuk endpoint internal dan pemanggilan antar modul (header `X-API-KEY`) | wajib diisi |
   | `MBG2_BASE_URL` | URL SIMBG2 (data sekolah dan rekap penerima) | wajib diisi |
   | `MBG3_BASE_URL` | URL SIMBG3 (pemetaan sekolah ke dapur) | wajib diisi |
   | `MBG4_BASE_URL` | URL SIMBG4 (stok layak). Tanpa `/api` di ujung, karena path `/api/internal/...` sudah ditambahkan aplikasi | wajib diisi |
   | `MBG1_BASE_URL`, `MBG5_BASE_URL` | Hanya dibaca konfigurasi, tidak dipanggil aplikasi. Tetap harus terdefinisi | wajib diisi |
   | `SPRING_JPA_HIBERNATE_DDL_AUTO` | Pengaturan Hibernate untuk skema tabel | `update` |
   | `SPRING_JPA_SHOW_SQL` | Menampilkan SQL di log | `true` |
   | `APP_DEMO_SEED_ENABLED` | `true` memuat data demo bersama kelompok (`src/main/resources/demo/simbg1.json`) saat aplikasi start. Aman diulang, ID yang sudah ada dilewati | `true` |
   | `APP_DEMO_SEED_GESER_HARI` | Menggeser tanggal operasional data demo sebanyak N hari. Pakai angka yang sama di semua modul | `0` |

3. Jalankan aplikasi:

   ```
   ./gradlew bootRun
   ```

   Di Windows: `gradlew.bat bootRun`. Setelah muncul `Started Simbg2406353250BeApplication`, API tersedia di `http://localhost:8081`.

4. Membuat jar:

   ```
   ./gradlew bootJar
   ```

   Hasilnya ada di `build/libs/`. Aplikasi membaca `.env` dari folder tempat perintah dijalankan, jadi letakkan `.env` di folder yang sama saat menjalankan `java -jar`.

Saat pertama kali hidup, tabel dibuat otomatis oleh Hibernate. Data awal dimasukkan oleh dua seeder, dan keduanya hanya mengisi data yang belum ada:

- `DataSeeder` mengisi 5 kelompok sasaran (`KLS01` sampai `KLS05`), 14 bahan baku (2 di antaranya Nonaktif), 10 resep, dan 60 menu siklus dalam berbagai status saat tabelnya masih kosong.
- `DemoDataSeeder` memuat data demo bersama kelompok dari `demo/simbg1.json`, yaitu menu `MNS0901` sampai `MNS0916` dengan sekolah `SKL0901` dan `SKL0902` serta dapur `DPR0901` dan `DPR0902`. Akun, sekolah, dan dapur yang dirujuk harus sudah ada di Profile, SIMBG2, dan SIMBG3.

## Autentikasi dan Hak Akses

Backend ini tidak membuat token sendiri. Pengguna masuk lewat service Profile, lalu setiap request ke MBG1 membawa token itu:

```
Authorization: Bearer <token>
```

Token harus bertanda tangan HS256 dengan `JWT_SECRET` yang sama dengan Profile, belum kedaluwarsa, dan memuat klaim `sub` (id akun), `role`, serta `dapurId` untuk peran dapur. Tanpa token yang sah, respons berupa `401` dengan pesan `Unauthorized. silakan login terlebih dahulu`. Token sah tetapi peran tidak berhak menghasilkan `403` dengan pesan `Akses ditolak untuk peran Anda`.

Hak akses per peran:

| Endpoint | ADMIN | AHLI_GIZI | KEPALA_SPPG | PETUGAS_SPPG | KOORDINATOR_BGN |
| --- | :-: | :-: | :-: | :-: | :-: |
| Beranda dan kelompok sasaran | ya | ya | ya | ya | ya |
| Daftar bahan baku | ya | ya | ya | ya | ya |
| Detail bahan baku | ya | ya | tidak | ya | tidak |
| Tambah, ubah, nonaktifkan bahan baku | ya | tidak | tidak | ya | tidak |
| Lihat resep | ya | ya | ya | tidak | tidak |
| Tambah, ubah, ubah bahan, nonaktifkan resep | ya | ya | tidak | tidak | tidak |
| Lihat menu siklus (daftar dan detail) | ya | ya | ya | ya | tidak |
| Tambah menu dan ajukan ke Review | ya | ya | tidak | tidak | tidak |
| Review menu (setujui atau tolak) | ya | tidak | ya | tidak | tidak |
| Atur sekolah tujuan | ya | tidak | ya | tidak | tidak |
| Batalkan menu | ya | ya | ya | tidak | tidak |
| Daftar sekolah untuk form menu | ya | ya | ya | tidak | tidak |
| Rekap penerima sekolah | ya | ya | tidak | tidak | tidak |
| Statistik menu | ya | tidak | ya | tidak | ya |

Selain peran, data dibatasi per dapur. ADMIN dan KOORDINATOR_BGN melihat semua dapur, sedangkan AHLI_GIZI, KEPALA_SPPG, dan PETUGAS_SPPG hanya melihat data dapur yang tercantum pada klaim `dapurId` di token mereka. ADMIN wajib menyertakan `dapurId` di body saat membuat bahan baku, resep, atau menu, sedangkan peran lain memakai `dapurId` dari token.

Nilai `dibuatOleh` dan `disetujuiOleh` selalu diambil dari klaim `sub` pada token, bukan dari isi request.

Endpoint `/api/internal/**` dipakai backend SIMBG3 dan SIMBG4, dilindungi header `X-API-KEY`, dan tidak memakai JWT. Frontend tidak boleh memanggilnya.

## Arsitektur

Aplikasi memakai arsitektur berlapis (layered) dengan tanggung jawab yang terpisah.

```mermaid
flowchart TD
    Klien["Klien (Frontend Vue / Postman)"]
    subgraph Aplikasi["Spring Boot"]
        Security["Security<br/>validasi JWT, peran, API key"]
        Controller["Controller<br/>terima request, validasi bentuk, bungkus BaseResponse"]
        Service["Service<br/>aturan bisnis, kalkulasi, alur status"]
        Repository["Repository<br/>Spring Data JPA"]
        Model["Model<br/>entity JPA"]
        Handler["GlobalExceptionHandler<br/>galat menjadi BaseResponse"]
        Scheduler["Scheduler<br/>menu kedaluwarsa"]
        Seeder["Seeder<br/>data awal dan data demo"]
        Client["Client<br/>SIMBG2, SIMBG3, SIMBG4"]
        Klien --> Security
        Security --> Controller
        Controller --> Service
        Service --> Repository
        Service --> Client
        Repository --> Model
        Scheduler --> Repository
        Seeder --> Repository
        Controller -.-> Handler
    end
    Repository -->|JDBC| DB[("PostgreSQL")]
    Client -->|RestClient| Mbg2["SIMBG2"]
    Client -->|RestClient| Mbg3["SIMBG3"]
    Client -->|RestClient| Mbg4["SIMBG4"]
```

Struktur paket di `src/main/java/apap/ti/_6/simbg_2406353250_be`:

| Paket | Isi |
| --- | --- |
| `controllers` | Endpoint REST, tanpa logika bisnis |
| `clients` | Pemanggil service lain (SIMBG2, SIMBG3, SIMBG4), timeout koneksi 2 detik dan baca 3 detik |
| `security` | Konfigurasi keamanan, filter API key, dan pelaku saat ini beserta cakupan dapurnya |
| `services` | Antarmuka dan implementasi aturan bisnis per fitur |
| `repo` | Spring Data JPA |
| `models` | Entity JPA dan kelas dasar `BaseEntity` (`createdAt`, `updatedAt`) |
| `dto` | Request dan response |
| `exceptions` | Galat bisnis dan `GlobalExceptionHandler` |
| `config` | Scheduler kedaluwarsa menu |
| `seeder` | Pemuat data demo bersama kelompok |
| `utils` | Pembuat ID berurutan dan data awal |

Keputusan desain:

- Semua respons dibungkus `BaseResponse` (`status`, `message`, `timestamp`, `data`). Galat ditangani di satu tempat sehingga bentuk dan pesannya konsisten, dan `data` bernilai `null` saat gagal.
- Controller tidak berisi aturan bisnis. Semua validasi aturan ada di service agar bisa diuji tanpa HTTP.
- ID berupa string berprefiks dan nomor urut: `BHN0001`, `RSP0001`, `RSB0001`, `MNS0001`. Kelompok sasaran memakai `KLS01` sampai `KLS05`.
- Penghapusan bersifat soft delete lewat kolom `deletedAt` dan status `Nonaktif` atau `Dibatalkan`. Datanya tetap ada agar endpoint internal bisa memberi tahu SIMBG4 bahwa sebuah bahan sudah tidak aktif.
- Kandungan gizi dan biaya resep dihitung saat resep dibuat atau bahannya diubah, lalu disimpan sebagai snapshot di baris resep.
- Data milik service lain tidak disalin. `dapurId`, `sekolahId`, `dibuatOleh`, dan `disetujuiOleh` hanya disimpan sebagai ID. Nama sekolah diambil dari SIMBG2 setiap kali respons dibuat.
- Pemanggilan ke service lain tidak boleh menjatuhkan fitur utama. Jika SIMBG4 tidak tersedia, detail menu tetap tampil tanpa informasi stok. Jika SIMBG2 atau SIMBG3 tidak tersedia, fitur yang butuh datanya mengembalikan 503 yang jelas.
- Status menu yang sudah lewat tanggal pelaksanaannya diperbarui oleh scheduler harian, bukan saat data dibaca.

## Model Data

```mermaid
erDiagram
    KELOMPOK_SASARAN ||--o{ RESEP : "menjadi target"
    KELOMPOK_SASARAN ||--o{ MENU_SIKLUS : "dijadwalkan untuk"
    RESEP ||--o{ RESEP_BAHAN : "memiliki"
    BAHAN_BAKU ||--o{ RESEP_BAHAN : "dipakai pada"
    RESEP ||--o{ MENU_SIKLUS : "dijadwalkan sebagai"

    KELOMPOK_SASARAN {
        string id PK
        string kode UK
        string nama
        double targetKaloriMin
        double targetKaloriMax
        double targetProteinMin
        double targetLemakMax
        double targetKarbohidratMin
        double targetKarbohidratMax
    }
    BAHAN_BAKU {
        string id PK
        string nama UK
        string kategori
        string satuan
        double hargaPerSatuan
        double kaloriPerSatuan
        double proteinPerSatuan
        double lemakPerSatuan
        double karbohidratPerSatuan
        string status
        string dapurId
        string dibuatOleh
        datetime deletedAt
    }
    RESEP {
        string id PK
        string kelompokSasaranId FK
        string namaMenu
        string waktuMakan
        string deskripsi
        int targetPorsi
        double kaloriPerPorsi
        double proteinPerPorsi
        double lemakPerPorsi
        double karbohidratPerPorsi
        double biayaPerPorsi
        string status
        string dapurId
        string dibuatOleh
        datetime deletedAt
    }
    RESEP_BAHAN {
        string id PK
        string resepId FK
        string bahanId FK
        double jumlah
    }
    MENU_SIKLUS {
        string id PK
        string kelompokSasaranId FK
        string resepId FK
        date tanggal
        int targetPenerima
        string status
        string dapurId
        string sekolahId
        string dibuatOleh
        string disetujuiOleh
        datetime deletedAt
    }
```

`sekolahId` pada menu bersifat opsional (boleh `null`) dan merujuk ke sekolah milik SIMBG2. Semua tabel memiliki `createdAt` dan `updatedAt`.

## Alur Status

Status resep tidak diatur manual, melainkan dihitung setiap kali resep dibuat atau bahannya diubah:

```mermaid
flowchart TD
    Hitung["Hitung gizi dan biaya per porsi"] --> Biaya{"Biaya per porsi<br/>melebihi Rp 13.000?"}
    Biaya -->|ya| TL["Tidak Layak"]
    Biaya -->|tidak| Gizi{"Kalori, protein, lemak, dan karbohidrat<br/>semuanya sesuai target kelompok?"}
    Gizi -->|ya| L["Layak"]
    Gizi -->|tidak| PR["Perlu Revisi"]
```

Resep yang dinonaktifkan berstatus Nonaktif dan bersifat final.

Status menu siklus:

```mermaid
stateDiagram-v2
    [*] --> Draft: tambah menu
    Draft --> Review: ajukan
    Review --> Disetujui: review (Setujui)
    Review --> Ditolak: review (Tolak)
    Draft --> Dibatalkan: batalkan
    Review --> Dibatalkan: batalkan
    Draft --> Kedaluwarsa: lewat tanggal pelaksanaan
    Review --> Kedaluwarsa: lewat tanggal pelaksanaan
    Disetujui --> [*]
    Ditolak --> [*]
    Dibatalkan --> [*]
    Kedaluwarsa --> [*]
```

Menu Disetujui, Ditolak, Dibatalkan, dan Kedaluwarsa bersifat final. Menu Disetujui tidak dapat dibatalkan, dan resep yang dipakainya terkunci dari perubahan.

Status bahan baku hanya `Tersedia` dan `Nonaktif`. Nonaktif bersifat final.

## Aturan Bisnis

Bahan baku

- `nama` wajib unik tanpa membedakan huruf besar dan kecil. Kategori harus salah satu dari `Karbohidrat`, `Protein Hewani`, `Protein Nabati`, `Sayur`, `Buah`, `Lainnya`. Satuan harus `GRAM`, `MILILITER`, `BUTIR`, atau `BUNGKUS`.
- `hargaPerSatuan` harus lebih dari 0. Nilai gizi tidak boleh negatif dan minimal salah satunya lebih dari 0.
- Bahan tidak dapat diubah atau dinonaktifkan selama masih dipakai pada resep aktif, dan bahan Nonaktif tidak dapat diubah lagi.
- Bahan yang baru dibuat berstatus `Tersedia`.

Resep

- `waktuMakan` harus `Sarapan` atau `Makan Siang`. `targetPorsi` antara 1 sampai 1000. Deskripsi dan nama menu wajib diisi, dan nama menu unik per kelompok sasaran.
- Daftar bahan tidak boleh kosong. Satu bahan tidak boleh muncul dua kali, bahan harus aktif dan satu dapur dengan resep, dan jumlah harus lebih dari 0.
- Gizi per porsi adalah jumlah (jumlah bahan dikali gizi per satuan) dibagi `targetPorsi`. Biaya per porsi dihitung dengan cara yang sama dari harga per satuan.
- Status dihitung dari pagu biaya Rp 13.000 per porsi dan target gizi kelompok sasaran (lihat bagian Alur Status).
- Resep yang dipakai menu Disetujui tidak dapat diubah atau dinonaktifkan. Resep Nonaktif tidak dapat diubah lagi. Respons detail memuat penanda `dipakaiMenuDisetujui` untuk frontend.

Menu siklus

- Hanya resep berstatus Layak yang boleh dijadwalkan, dan resep harus milik kelompok sasaran serta dapur yang dipilih.
- `tanggal` tidak boleh di masa lalu dan `targetPenerima` antara 1 sampai 1000.
- Satu kelompok sasaran hanya boleh punya satu menu pada satu tanggal (menu berstatus Dibatalkan tidak dihitung).
- Resep yang sama tidak boleh dijadwalkan lagi dalam 5 hari kalender sebelum tanggal yang dipilih.
- Ajukan hanya dari Draft. Review hanya dari Review dengan keputusan `Setujui` atau `Tolak`. Batalkan hanya dari Draft atau Review dan bersifat soft delete.
- Setiap hari pukul 00:00 WIB, scheduler mengubah menu Draft dan Review yang tanggal pelaksanaannya sudah lewat menjadi `Kedaluwarsa`.
- `disetujuiOleh` diisi dengan `sub` pada token saat menu disetujui.

Sekolah tujuan

- `sekolahId` opsional dan berformat `SKL` diikuti empat digit. Tanpa sekolah, menu tetap bisa diajukan dan disetujui.
- Jika diisi, sekolah diperiksa ke SIMBG2: tidak ditemukan menghasilkan 404 dan berstatus Nonaktif menghasilkan 409. Lalu pemetaan sekolah ke dapur menu diperiksa ke SIMBG3 dan hasil yang tidak dipetakan menghasilkan 409.
- Sekolah tujuan hanya dapat diubah pada menu berstatus Draft atau Review (409 jika tidak).
- Daftar dan detail menu menampilkan `namaSekolah` dari SIMBG2. Nilainya `"-"` jika menu tanpa sekolah atau sekolah tidak ditemukan. Jika SIMBG2 tidak tersedia saat nama dibutuhkan, hasilnya 503.
- Daftar menu memanggil `GET /api/internal/sekolah` di SIMBG2 satu kali per request, dan hanya jika ada menu yang punya `sekolahId`.

Stok layak

- Pada detail menu, setiap bahan resep memuat `stokLayak` dan `kondisiStok` (`AMAN` atau `STOK_RENDAH`) dari SIMBG4 untuk AHLI_GIZI, KEPALA_SPPG, dan PETUGAS_SPPG. ADMIN dan KOORDINATOR_BGN tidak memanggil SIMBG4 dan tidak melihat informasi stok.
- Jika SIMBG4 tidak tersedia, detail menu tetap berhasil tanpa informasi stok.

Statistik

- `period` bernilai `bulanan` atau `kuartalan` dan `year` berupa tahun yang valid. Nilai kosong atau tidak valid menghasilkan 400.
- Yang dihitung hanya menu Disetujui. Rata-rata biaya per porsi bernilai `null` jika tidak ada menu pada periode itu.

## Dokumentasi API

Basis URL lokal: `http://localhost:8081`. Semua endpoint selain `/api/internal/**` memerlukan token (lihat bagian Autentikasi). Semua respons memakai bentuk yang sama:

```json
{
  "status": 200,
  "message": "Success",
  "timestamp": "2026-11-29T10:00:00.000+07:00",
  "data": {}
}
```

Kode status: `200` berhasil, `400` input atau aturan bisnis tidak terpenuhi, `401` belum login, token tidak sah, atau API key salah, `403` peran tidak berhak atau data di luar cakupan dapur, `404` data tidak ditemukan, `409` sekolah Nonaktif, tidak dipetakan, atau status menu tidak mengizinkan, `503` service lain yang dibutuhkan (SIMBG2, SIMBG3) tidak tersedia. Respons gagal selalu berisi `data: null` dan `message` yang menjelaskan penyebabnya:

```json
{
  "status": 400,
  "message": "Hanya menu berstatus Draft yang dapat diajukan",
  "timestamp": "2026-11-29T10:00:00.000+07:00",
  "data": null
}
```

### Ringkasan endpoint

| Method | Endpoint | Kegunaan |
| --- | --- | --- |
| GET | `/` | Ringkasan beranda |
| GET | `/api/kelompok`, `/api/kelompok/{id}` | Kelompok sasaran |
| GET | `/api/bahan-baku` | Daftar bahan baku |
| GET | `/api/bahan-baku/{id}` | Detail bahan baku |
| POST | `/api/bahan-baku/create` | Tambah bahan baku |
| PUT | `/api/bahan-baku/update` | Ubah bahan baku (id di body) |
| DELETE | `/api/bahan-baku/{id}/delete` | Nonaktifkan bahan baku |
| GET | `/api/resep` | Daftar resep |
| GET | `/api/resep/{id}` | Detail resep beserta bahan dan penanda `dipakaiMenuDisetujui` |
| POST | `/api/resep/create` | Tambah resep |
| PUT | `/api/resep/update` | Ubah informasi dasar resep (id di body) |
| PUT | `/api/resep/update-bahan` | Ganti daftar bahan resep (id di body) |
| DELETE | `/api/resep/{id}/delete` | Nonaktifkan resep |
| GET | `/api/menu` | Daftar menu siklus (tanpa yang Dibatalkan) |
| GET | `/api/menu/{id}` | Detail menu beserta bahan dan stok layak |
| POST | `/api/menu/create` | Tambah menu siklus (status awal Draft) |
| PUT | `/api/menu/ajukan` | Ajukan ke Review (id di body) |
| PUT | `/api/menu/review` | Setujui atau tolak (id dan keputusan di body) |
| DELETE | `/api/menu/{id}/delete` | Batalkan menu |
| PUT | `/api/menu/{id}/sekolah-tujuan` | Atur atau ganti sekolah tujuan |
| GET | `/api/menu/sekolah?dapurId=` | Sekolah Aktif yang dipetakan ke dapur, untuk pilihan di form |
| GET | `/api/menu/sekolah/{sekolahId}/rekap-penerima` | Rekap penerima aktif sekolah, mengisi Target Penerima otomatis |
| GET | `/api/menu/statistik?period=&year=` | Statistik menu Disetujui per bulan atau kuartal |
| GET | `/api/internal/bahan-baku?updatedSince=` | Bahan baku untuk SIMBG4 (X-API-KEY) |
| GET | `/api/internal/menu-siklus/{id}` | Nama menu untuk modul lain (X-API-KEY) |
| GET | `/api/internal/menu-siklus?sekolahId=&tanggal=&status=` | Menu per sekolah, tanggal, dan status untuk SIMBG3 dan SIMBG4 (X-API-KEY) |
| GET | `/api/internal/menu-siklus/{id}/kebutuhan-bahan` | Kebutuhan bahan menu untuk SIMBG4 (X-API-KEY) |

Nilai yang dipakai: status bahan (`Tersedia`, `Nonaktif`), status resep (`Layak`, `Perlu Revisi`, `Tidak Layak`, `Nonaktif`), status menu (`Draft`, `Review`, `Disetujui`, `Ditolak`, `Dibatalkan`, `Kedaluwarsa`), waktu makan (`Sarapan`, `Makan Siang`), keputusan review (`Setujui`, `Tolak`), dan `period` (`bulanan`, `kuartalan`).

### Contoh request

Tambah bahan baku, `POST /api/bahan-baku/create`:

```json
{
  "nama": "Beras Merah",
  "kategori": "Karbohidrat",
  "satuan": "GRAM",
  "hargaPerSatuan": 18,
  "kaloriPerSatuan": 3.5,
  "proteinPerSatuan": 0.08,
  "lemakPerSatuan": 0.02,
  "karbohidratPerSatuan": 0.77
}
```

Tambah resep, `POST /api/resep/create`. Jumlah bahan adalah jumlah untuk seluruh `targetPorsi`:

```json
{
  "kelompokSasaranId": "KLS01",
  "namaMenu": "Nasi Tim Ayam Wortel",
  "waktuMakan": "Sarapan",
  "deskripsi": "Nasi tim bergizi kaya protein",
  "targetPorsi": 100,
  "items": [
    { "bahanId": "BHN0001", "jumlah": 10000 },
    { "bahanId": "BHN0004", "jumlah": 5000 },
    { "bahanId": "BHN0010", "jumlah": 3000 }
  ]
}
```

Ubah resep dan bahannya, `PUT /api/resep/update` dan `PUT /api/resep/update-bahan`:

```json
{ "id": "RSP0001", "namaMenu": "Nasi Tim Ayam Wortel", "waktuMakan": "Sarapan", "deskripsi": "Versi baru", "targetPorsi": 120 }
```

```json
{ "id": "RSP0001", "items": [ { "bahanId": "BHN0001", "jumlah": 12000 }, { "bahanId": "BHN0005", "jumlah": 100 } ] }
```

Tambah menu siklus, `POST /api/menu/create`. `sekolahId` boleh dihilangkan:

```json
{
  "kelompokSasaranId": "KLS01",
  "resepId": "RSP0001",
  "tanggal": "2026-12-20",
  "targetPenerima": 100,
  "sekolahId": "SKL0901"
}
```

Ajukan dan review, `PUT /api/menu/ajukan` dan `PUT /api/menu/review`:

```json
{ "id": "MNS0061" }
```

```json
{ "id": "MNS0061", "keputusan": "Setujui" }
```

Atur sekolah tujuan, `PUT /api/menu/MNS0061/sekolah-tujuan`:

```json
{ "sekolahId": "SKL0902" }
```

Statistik: `GET /api/menu/statistik?period=bulanan&year=2026`. Setiap elemen `data` berisi `label`, `jumlahMenu`, `rataRataBiayaPerPorsi` (`null` jika tidak ada menu Disetujui), dan `totalBiayaPerPorsi`.

Endpoint internal, semuanya dengan header `X-API-KEY`:

```
GET /api/internal/menu-siklus?sekolahId=SKL0901&tanggal=2026-11-25&status=Disetujui
```

Respons berisi daftar menu dengan `id`, `resepId`, `namaMenu`, `tanggal`, `sekolahId`, `targetPenerima`, dan `status`. Hasil `data: []` dengan status 200 berarti tidak ada menu yang cocok, bukan galat. Ketiga parameter wajib diisi. Header `X-API-KEY` yang tidak ada atau salah menghasilkan 401.

`GET /api/internal/bahan-baku` tanpa `updatedSince` hanya mengembalikan bahan aktif. Dengan `updatedSince` (format ISO-8601, misalnya `2026-11-25T00:00:00Z`), yang dikembalikan adalah semua bahan yang berubah setelah waktu itu, termasuk yang Nonaktif, supaya SIMBG4 bisa menyinkronkan status.

Daftar lengkap kasus sukses dan gagal setiap endpoint ada di koleksi Postman (lihat bagian pengujian).

## Pengujian

Tes unit dan integrasi (193 tes dalam 25 kelas, memakai H2 dan klien palsu sehingga tidak butuh Docker, Profile, atau SIMBG lain). Perintah di bawah juga menjalankan gerbang coverage JaCoCo:

```
./gradlew test jacocoTestCoverageVerification
```

Koleksi Postman ada di folder `postman/`: 72 request yang mencakup login tiap peran, beranda, bahan baku, resep, menu siklus (tiga alur lengkap), endpoint internal, dan pemeriksaan service lain. Banyak request adalah tes negatif yang diberi tanda `-> 4xx` pada namanya, dan setiap request punya assertion status.

1. Jalankan backend dan pastikan service Profile bisa dijangkau.
2. Import `postman/SIMBG1_AWS.postman_collection.json` dan `postman/SIMBG_AWS.postman_environment.json` ke Postman, lalu pilih environment `SIMBG - AWS`. Isi `username_...` dan `password_...` untuk tiap peran serta `api_key`. Alamat service ada di variabel environment dan koleksi, dan perlu disesuaikan jika menjalankan secara lokal.
3. Jalankan folder `0. Auth (Profile)` lebih dulu. Token tiap peran tersimpan otomatis dan dipakai oleh request lain sesuai peran yang berhak.
4. Klik Run pada koleksi, atau lewat terminal:

   ```
   npx newman run postman/SIMBG1_AWS.postman_collection.json -e postman/SIMBG_AWS.postman_environment.json
   ```

Koleksi membuat data baru dengan penanda acak dan tanggal acak di masa depan, sehingga bisa dijalankan berulang kali. Konsekuensinya, alur menu yang disetujui meninggalkan data di database karena menu Disetujui tidak dapat dibatalkan. Request yang butuh service lain, yaitu daftar sekolah, rekap penerima, pengaturan sekolah tujuan, dan stok layak, hanya berhasil jika SIMBG2, SIMBG3, dan SIMBG4 sedang berjalan dan datanya tersedia. Tes internal yang mengharapkan menu non-kosong butuh data demo (`DemoDataSeeder`) atau menu yang punya `sekolahId`.

## Deployment (CI/CD)

Pipeline `.gitlab-ci.yml` punya dua tahap: `build` dan `deploy`. Tahap `build` membuat image Docker dengan Buildah dari `Dockerfile` (dua tahap: kompilasi dengan JDK 25 lalu jalan dengan JRE 25, pengguna bukan root) dan mendorongnya ke Docker Hub dengan tag singkatan commit. Tahap `deploy` hanya jalan di branch `main`: server dihubungi lewat SSH, container lama dihapus, image baru ditarik, lalu container dijalankan dengan semua variabel dari GitLab. Di akhir, pipeline menunggu beberapa detik dan mencetak 30 baris log aplikasi sehingga kegagalan start langsung terlihat. Tes tidak dijalankan di pipeline (`bootJar -x test`), jadi jalankan `./gradlew test` sebelum push.

Database tidak dibuat oleh pipeline. Di server, PostgreSQL dijalankan sekali dengan Docker Compose di jaringan Docker yang sama dengan backend, dan datanya disimpan di volume:

```
mkdir -p ~/simbg && cd ~/simbg      # simpan docker-compose.yaml dan .env (DB_NAME, DB_USERNAME, DB_PASSWORD)
docker compose up -d
```

Variabel di GitLab (Settings > CI/CD > Variables):

| Variabel | Isi |
| --- | --- |
| `DOCKERHUB_USERNAME`, `DOCKERHUB_PASSWORD` | Akun dan access token Docker Hub |
| `BE_CONTAINER_NAME` | Nama container sekaligus nama repositori image, huruf kecil, contoh `simbg-mbg1-be` |
| `SSH_HOST`, `SSH_PORT`, `SSH_USER` | Alamat server, port SSH (22), dan user (`ubuntu`) |
| `SSH_PRIVATE_KEY` | Tipe File, isi lengkap private key `.pem`, diakhiri baris kosong |
| `DOCKER_NETWORK` | Jaringan Docker yang sama dengan database, contoh `apap-network` |
| `BE_PORT` | Port backend di server, contoh `8081` |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Koneksi PostgreSQL, contoh `jdbc:postgresql://simbg-postgres:5432/simbg1_db` |
| `JWT_SECRET` | Secret JWT yang sama dengan Profile (HS256, minimal 32 byte) |
| `API_KEY` | Kunci internal yang sama dengan yang dipakai modul lain |
| `MBG1_BASE_URL` sampai `MBG5_BASE_URL` | URL tiap SIMBG yang sudah di-deploy. `MBG4_BASE_URL` tanpa `/api` |

Jadikan `DOCKERHUB_PASSWORD`, `DB_PASSWORD`, `JWT_SECRET`, dan `API_KEY` masked, dan jangan tandai variabel sebagai protected kecuali branch yang dipakai juga protected.

Alamat service yang sedang berjalan di AWS:

| Service | Alamat |
| --- | --- |
| SIMBG1 | `http://52.87.56.189:8081` |
| SIMBG2 | `http://54.198.37.238:8082` |
| SIMBG3 | `http://52.206.144.46:8083` |
| SIMBG4 | `http://44.210.155.137` (API di `/api`) |
| SIMBG5 | `http://100.60.216.213:8085` atau `https://simbg5.trueardian.com` |
| Frontend | `http://100.60.216.213:5173` |
| Profile | `http://18.205.125.141/api` |

Port `BE_PORT` perlu dibuka di security group server agar modul lain bisa memanggil, dan port 22 untuk SSH dari pipeline. Port database tidak perlu dibuka karena backend mengaksesnya lewat jaringan Docker.

## Pemecahan Masalah

- `Conflict. The container name "/simbg-postgres" is already in use`: ada container lama dengan nama itu dari folder atau proyek compose lain. Hapus dengan `docker rm -f simbg-postgres`. Cek volume dengan `docker inspect simbg-postgres` sebelum menghapus volumenya.
- `password authentication failed for user "simbg"`: biasanya ada PostgreSQL lain di komputer yang memakai port yang sama (15432). Hentikan service tersebut, atau ubah port host di `docker-compose.yaml` dan `DB_URL`.
- Aplikasi gagal start karena `DB_URL` atau `JWT_SECRET` tidak terbaca: pastikan `.env` ada di folder tempat aplikasi dijalankan, dan semua variabel yang wajib sudah terisi.
- Semua request menghasilkan 401: pastikan `JWT_SECRET` sama persis dengan milik Profile, token belum kedaluwarsa, dan isi header berupa token JWT utuh (tiga bagian yang dipisah titik), bukan teks lain.
- Endpoint internal menghasilkan 401: header `X-API-KEY` tidak ada atau berbeda dengan `API_KEY` di aplikasi.
- Daftar sekolah di form gagal dengan 503 `Layanan pemetaan sekolah tidak tersedia`: SIMBG3 tidak terjangkau atau error. Periksa `MBG3_BASE_URL` di container dengan `docker exec <container> env`, lalu panggil `GET /api/internal/pemetaan-sekolah?dapurId=...` di SIMBG3 dengan `X-API-KEY`. Kode 401 berarti API key berbeda, sedangkan 500 berarti bug di SIMBG3. Menu tanpa sekolah tetap bisa dibuat.
- Daftar atau detail menu menghasilkan 503: ada menu dengan `sekolahId` sementara SIMBG2 tidak tersedia. Periksa `MBG2_BASE_URL` dan kesehatan SIMBG2. Menu tanpa sekolah tidak memanggil SIMBG2.
- Nama sekolah tampil `-` padahal `sekolahId` terisi: ID itu tidak ada di SIMBG2. Gunakan ID yang ada di data SIMBG2 (misalnya `SKL0901` dan `SKL0902`).
- Informasi stok tidak muncul di detail menu: SIMBG4 tidak terjangkau atau `MBG4_BASE_URL` memakai `/api` di ujung sehingga menjadi `/api/api/...`. Detail menu tetap berhasil tanpa stok.
- Browser memblokir request dengan galat CORS: asal yang diizinkan saat ini hanya `http://localhost:5173` (di `SecurityConfig`). Frontend di alamat lain, termasuk yang sudah di-deploy, perlu didaftarkan di sana.
- Data seeder tidak muncul setelah mengubah kode seeder: seeder hanya mengisi tabel yang masih kosong. Kosongkan database dengan `docker compose down -v`, jalankan `docker compose up -d`, lalu restart aplikasi. Semua data hilang, jadi lakukan hanya di database uji.
- `There is insufficient memory for the Java Runtime Environment` di Windows: memori virtual penuh. Tutup aplikasi berat atau Docker yang tidak dipakai, batasi heap dengan `$env:JAVA_TOOL_OPTIONS="-Xms64m -Xmx384m -XX:+UseSerialGC"`, atau perbesar paging file.