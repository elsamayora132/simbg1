# Quality Assurance SIMBG1 (MBG1)

Ringkasan bukti pengujian. Isi bagian bertanda `TODO` setelah tes dijalankan.

## 1. Unit Testing (TDD)

Pengujian unit dilakukan menggunakan pendekatan **Test-Driven Development (TDD)** untuk memastikan setiap bagian backend berjalan sesuai dengan fungsionalitas yang diharapkan.

Pengukuran test coverage menggunakan **JaCoCo (Java Code Coverage)** untuk mengetahui persentase kode yang telah dieksekusi selama proses pengujian.

### Command yang Digunakan

Jalankan perintah berikut pada direktori backend:

```bash
.\gradlew.bat test jacocoTestReport
```

Perintah tersebut menjalankan seluruh unit test sekaligus menghasilkan laporan code coverage menggunakan JaCoCo.

### Hasil Unit Testing

Berdasarkan hasil pengujian menggunakan JaCoCo, diperoleh hasil sebagai berikut:

| Metrik | Coverage |
|---|---:|
| Instruction Coverage | **97%** |
| Branch Coverage | **82%** |

Hasil tersebut menunjukkan bahwa 97% instruksi kode telah tercakup dalam pengujian, sedangkan 82% percabangan logika telah diuji.

### JaCoCo Coverage Report

Laporan hasil pengujian dapat dilihat melalui file:

```text
build/reports/jacoco/test/html/index.html
```

![Unit Testing](dokumentasi/unittesing.png)


## 2. Load testing (JMeter)

**Alat:** Apache JMeter 5.6.3, plan `simbg1-load-stress.jmx`, dijalankan lewat `jalankan-tes.ps1`.
**Target:** SIMBG1 di server deployment (`52.87.56.189:8081`), dijalankan dari laptop penguji lewat internet.
**Cakupan:** 12 endpoint GET lokal dan internal (Beranda, bahan baku, resep, kelompok sasaran, statistik, dan 3 endpoint internal) dengan token ADMIN dan API key. Endpoint lintas layanan (SIMBG2/3/4) dikecualikan agar tidak membebani server tim lain. Endpoint tulis (POST/PUT/DELETE) tidak diuji agar data tidak berubah.
**Skenario:** 20 user, ramp-up 10 detik, durasi 60 detik, jeda 1 detik antar request.

| Metrik | Hasil |
|---|---|
| Total request | 856 |
| Error | 0 (0,00%) |
| Rata-rata | 285,67 ms |
| Median | 252 ms |
| 90th / 95th / 99th pct | 497,6 / 512 / 575,86 ms |
| Maks | 869 ms |
| Throughput | 14,48 request/detik |

**Kesimpulan:** Semua request berhasil (error 0%). p95 sekitar 0,5 detik. Waktu minimum sekitar 240 ms pada semua run adalah waktu perjalanan jaringan dari penguji ke server, sehingga angka ini lebih tinggi daripada latensi sisi server di Grafana.

**Endpoint paling lambat:** `GET /api/resep`, rata-rata 519 ms (endpoint lain sekitar 250 sampai 315 ms). Pola ini sama di semua level beban sehingga bukan efek beban. Dugaan penyebab: respons paling besar dan perhitungan `dipakaiMenuDisetujui` per resep (satu query per resep) pada `ResepServiceImpl.mapToResponse`. Belum diukur lebih lanjut.

**Bukti:** ![Statistik load test 20 user](dokumentasi/jmeter-load20-statistics.png)

## 3. Stress testing (JMeter)

**Skenario:** jumlah user dinaikkan bertahap (30, 50, 100, 150), masing-masing 60 detik dengan ramp-up 10 detik, plan dan target yang sama dengan load test.

| User | Request | Error % | Rata-rata (ms) | p95 (ms) | p99 (ms) | Maks (ms) | Throughput (/detik) |
|------|---------|---------|----------------|----------|----------|-----------|---------------------|
| 20 (load) | 856 | 0 | 285,67 | 512 | 575,86 | 869 | 14,48 |
| 50   | 2.126 | 0 | 287,18 | 516 | 567,73 | 1.503 | 35,79 |
| 100  | 4.251 | 0 | 289,36 | 521 | 581,44 | 1.181 | 71,53 |
| 150  | 6.365 | 0 | 291,11 | 523 | 614 | 1.506 | 107,00 |


**Hasil:** Sampai 150 user tidak ditemukan batas kemampuan. Error tetap 0% di semua level. Rata-rata latensi hampir sama pada semua beban (285,67 ms pada 20 user menjadi 291,11 ms pada 150 user), dan p95 hanya naik dari 512 ke 523 ms. Throughput naik kira-kira sebanding dengan jumlah user (14,48, 35,79, 71,53, lalu 107,00 request/detik pada 20, 50, 100, dan 150 user), yang menandakan server belum jenuh. Latensi maksimum tertinggi (1.506 ms) terjadi pada awal run saat user baru masuk bertahap, dan turun setelahnya.

**Batasan:** Pengujian dilakukan dari satu laptop lewat internet, sehingga jaringan dan sumber daya penguji ikut mempengaruhi angka. Batas sebenarnya server belum tercapai pada beban yang dicoba.

**Bukti:**

![Statistik stress test 50 user](dokumentasi/jmeter-stress50-statistics.png)

![Statistik stress test 100 user](dokumentasi/jmeter-stress100-statistics.png)

![Statistik stress test 150 user](dokumentasi/jmeter-stress150-statistics.png)

## 4. Security testing (OWASP ZAP)

**Alat:** OWASP ZAP 2.17.1 (Automation Framework, dijalankan lewat Docker).
**Waktu:** 3 Desember 2026.
**Target:** SIMBG1 (MBG1) di server deployment, `http://52.87.56.189:8081`.
**File:** `zap-simbg1.yaml` (konfigurasi), `jalankan-zap.ps1` (menjalankan), `zap-simbg1.html` (laporan).

**Metode:**
1. Requestor: mengakses 8 endpoint GET dengan token JWT role ADMIN agar ZAP mengenal endpoint yang dilindungi.
   Endpoint: `/`, `/api/bahan-baku`, `/api/bahan-baku/{id}`, `/api/resep`, `/api/resep/{id}`, `/api/kelompok`, `/api/kelompok/{id}`, `/api/menu/statistik`.
2. Passive scan: menganalisis respons (header keamanan, kebocoran informasi, dan sejenisnya).
3. Active scan: mengirim payload serangan (injeksi, XSS, dan sejenisnya) ke endpoint tersebut, maksimal 6 menit.

**Hasil:**

| Tingkat risiko | Jumlah temuan |
|---|---|
| High | 0 |
| Medium | 0 |
| Low | 0 |
| Informational | 0 |

Statistik tambahan dari laporan: 8 endpoint terpindai (100% GET, 100% berformat JSON), respons 2xx 57% dan 4xx 42% (penolakan atas request tidak valid dari active scan).

Statistik "Percentage of slow responses: 100%" adalah informasi bawaan ZAP (ambang 256 ms) dan terpengaruh latensi jaringan dari mesin penguji ke server AWS. Itu bukan temuan keamanan, dan performa diukur terpisah lewat load test (bagian 2 dan 3).

**Kesimpulan:** Pada cakupan yang diuji, ZAP tidak menemukan kerentanan.

**Keterbatasan:**
- Cakupan hanya endpoint baca (GET). Endpoint tulis (POST/PUT/DELETE) dan endpoint internal (`/api/internal/**`) tidak diuji agar data di server deployment tidak berubah.
- Scan memakai satu role (ADMIN), sehingga pembatasan akses antar-role tidak diuji oleh ZAP.
- "0 temuan" berlaku untuk aturan yang dijalankan ZAP pada scan ini dan bukan jaminan bebas kerentanan.

**Tindak lanjut:** Tidak ada temuan yang perlu diperbaiki.

**Bukti:** `zap-simbg1.html` 
![Ringkasan hasil scan OWASP ZAP](dokumentasi/securitytest1.png)
![Ringkasan hasil scan OWASP ZAP](dokumentasi/securitytest2.png)

## 5. Profiling (Java Flight Recorder)

**Perintah yang digunakan:**

```bash
java "-XX:StartFlightRecording=duration=180s,filename=qa\profil.jfr,settings=profile" -jar build\libs\simbg-2406353250-be-0.0.1-SNAPSHOT.jar
```

Perekaman dilakukan ketika backend berjalan dan menerima beban pengujian. Hasil profiling dianalisis menggunakan Java Flight Recorder untuk mengetahui aktivitas eksekusi, alokasi memori, dan Garbage Collection.

**Hasil Profiling:**

1. **Execution Samples (CPU)**

   Rekaman menghasilkan 3.065 sampel eksekusi. Pada bagian rekaman ketika aktivitas request berlangsung, ditemukan aktivitas pada Hibernate, Jackson, Spring, PostgreSQL, serta kode aplikasi. Beberapa method yang sering muncul dalam sampel antara lain `java.lang.Class.cast()`, `java.lang.StringBuilder.append()`, dan `tools.jackson.databind.ser.BeanPropertyWriter.get()`. Aktivitas Hibernate juga terlihat pada proses pengolahan hasil query database.

2. **Allocation by Site (Memori)**

   Hasil analisis alokasi memori menunjukkan beberapa aktivitas dengan tekanan alokasi terbesar:
   - `Arrays.copyOfRange()`: 21,00%.
   - `Unsafe.allocateUninitializedArray()`: 9,60%.
   - `Arrays.copyOf()`: 7,28%.
   - `StringLatin1.newString()`: 6,08%.
   - `EntryMap.<init>()`: 3,08%.

   Hasil tersebut menunjukkan bahwa aktivitas penyalinan array dan pembentukan objek menjadi sumber alokasi memori yang cukup dominan.

3. **Garbage Collection (GC)**

   Selama pengamatan tercatat 48 aktivitas Garbage Collection, terdiri dari 40 Young Garbage Collection dan 8 Old Garbage Collection. Durasi GC berada pada rentang sekitar 2,60–37,10 ms. Proses ini menunjukkan bahwa JVM melakukan pembersihan objek secara berkala untuk mengelola penggunaan memori.

**Kesimpulan:**

Hasil profiling menunjukkan bahwa aktivitas pemrosesan database melalui Hibernate, serialisasi data, serta pengelolaan objek Java menjadi bagian yang perlu diperhatikan dalam performa backend. Alokasi memori didominasi oleh operasi penyalinan array, sedangkan Garbage Collection berlangsung secara berkala dengan durasi relatif singkat. Hasil ini dapat digunakan sebagai dasar evaluasi dan optimalisasi performa backend SIMBG 1.

## 6. Monitoring (Prometheus + Grafana)

**Platform:** Prometheus (pengumpul metrik) dan Grafana (dashboard), dijalankan kelompok pada server monitoring terpisah.
**Target:** SIMBG1 di server deployment (`52.87.56.189:8081`), label `service: mbg1`.
**Konfigurasi:** Prometheus mengambil metrik tiap 5 detik dari endpoint `/api/actuator/prometheus` milik tiap layanan (Profile dan SIMBG1 sampai SIMBG5) pada job `simbg`.

**Pengamatan** saat load dan stress test (3 Desember 2026, sekitar 11:10 sampai 11:20 WIB), dari dashboard Grafana "SIMBG 1":

| Panel | Pengamatan |
|---|---|
| Status service | SIMBG 1 berstatus HIDUP |
| Request per detik per endpoint | Naik bertahap mengikuti beban JMeter dan memuncak sekitar 11:18 (hingga sekitar 17 req/s pada satu endpoint), lalu turun ke 0 setelah tes selesai |
| Latensi HTTP p50 dan p95 | Sisi server sekitar 5 sampai 40 ms, jauh di bawah hasil JMeter (rata-rata sekitar 290 ms) karena JMeter mengukur dari laptop penguji lewat internet |
| Error HTTP per detik | Sangat kecil dan terputus-putus (maksimum 0,02 req/s, jenis 400, 401, 404, dan satu 503). Tidak berkaitan dengan beban tes karena JMeter melaporkan 0 request gagal |
| CPU proses | Naik turun dengan puncak sekitar 15 sampai 16%, kembali ke 0% setelah tes selesai, sehingga server tidak jenuh pada beban 150 user |

**Kesimpulan:** Monitoring pada server deployment menampilkan beban, latensi, error, dan CPU SIMBG1 secara langsung, dan perilakunya konsisten dengan hasil JMeter (bagian 2 dan 3).

**Bukti:**

![Status service Grafana](dokumentasi/grafana1.png)

![Dashboard SIMBG 1 saat load test](dokumentasi/grafana2.png)