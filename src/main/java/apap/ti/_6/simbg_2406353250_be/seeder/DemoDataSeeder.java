package apap.ti._6.simbg_2406353250_be.seeder;

import apap.ti._6.simbg_2406353250_be.models.BahanBaku;
import apap.ti._6.simbg_2406353250_be.models.KelompokSasaran;
import apap.ti._6.simbg_2406353250_be.models.MenuSiklus;
import apap.ti._6.simbg_2406353250_be.models.Resep;
import apap.ti._6.simbg_2406353250_be.models.ResepBahan;
import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.KelompokSasaranRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepBahanRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Memuat data demo SIMBG1 dari berkas JSON bersama kelompok A10.
 *
 * Hanya aktif kalau DEMO_SEED=true. Aman dijalankan berulang: data yang ID-nya sudah ada
 * dilewati. Kalau nama bahan atau nama menu demo sudah dipakai data lain dengan ID berbeda,
 * seed dihentikan dan tidak ada yang tersimpan (seluruh proses berada dalam satu transaksi).
 *
 * Semua entitas diisi lewat repository, jadi aturan validasi pada API (misalnya daftar satuan,
 * batas 5 hari, dan keunikan menu per tanggal) tidak ikut dijalankan. Nilai gizi dan biaya
 * resep memakai snapshot dari berkas, sama seperti hasil kalkulasi saat resep dibuat.
 *
 * Rujukan lintas service (dapurId, dibuatOleh, disetujuiOleh, sekolahId) hanya disimpan sebagai
 * ID. Datanya milik Profile, SIMBG2, dan SIMBG3, jadi harus sudah di-seed di service masing-masing.
 */
@Component
@ConditionalOnProperty(prefix = "app.demo-seed", name = "enabled", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DemoDataSeeder.class);

    private static final Set<String> KATEGORI_VALID = Set.of(
            "Karbohidrat", "Protein Hewani", "Protein Nabati", "Sayur", "Buah", "Lainnya");
    private static final Set<String> SATUAN_VALID = Set.of("GRAM", "MILILITER", "BUTIR", "BUNGKUS");
    private static final Set<String> STATUS_BAHAN_VALID = Set.of("Tersedia", "Nonaktif");
    private static final Set<String> STATUS_RESEP_VALID = Set.of("Layak", "Perlu Revisi", "Tidak Layak", "Nonaktif");
    private static final Set<String> STATUS_MENU_VALID = Set.of("Draft", "Review", "Disetujui", "Ditolak", "Dibatalkan");
    private static final Set<String> WAKTU_MAKAN_VALID = Set.of("Sarapan", "Makan Siang");
    private static final double PAGU_BIAYA_PER_PORSI = 13000.0;
    private static final long JEDA_ROTASI_HARI = 6; // resep yang sama tidak boleh dipakai dalam 5 hari terakhir

    private final KelompokSasaranRepository kelompokSasaranRepository;
    private final BahanBakuRepository bahanBakuRepository;
    private final ResepRepository resepRepository;
    private final ResepBahanRepository resepBahanRepository;
    private final MenuSiklusRepository menuSiklusRepository;
    private final TransactionTemplate transaksi;
    private final ObjectMapper objectMapper;
    private final ResourceLoader resourceLoader;
    private final String lokasiBerkas;
    private final int geserHari;

    public DemoDataSeeder(KelompokSasaranRepository kelompokSasaranRepository,
                          BahanBakuRepository bahanBakuRepository,
                          ResepRepository resepRepository,
                          ResepBahanRepository resepBahanRepository,
                          MenuSiklusRepository menuSiklusRepository,
                          TransactionTemplate transaksi,
                          ObjectMapper objectMapper,
                          ResourceLoader resourceLoader,
                          @Value("${app.demo-seed.berkas:classpath:demo/simbg1.json}") String lokasiBerkas,
                          @Value("${app.demo-seed.geser-hari:0}") int geserHari) {
        this.kelompokSasaranRepository = kelompokSasaranRepository;
        this.bahanBakuRepository = bahanBakuRepository;
        this.resepRepository = resepRepository;
        this.resepBahanRepository = resepBahanRepository;
        this.menuSiklusRepository = menuSiklusRepository;
        this.transaksi = transaksi;
        this.objectMapper = objectMapper;
        this.resourceLoader = resourceLoader;
        this.lokasiBerkas = lokasiBerkas;
        this.geserHari = geserHari;
    }

    @Override
    public void run(ApplicationArguments args) {
        BerkasDemo.Data data = baca();
        transaksi.executeWithoutResult(status -> muat(data));
    }

    private BerkasDemo.Data baca() {
        Resource berkas = resourceLoader.getResource(lokasiBerkas);
        try (InputStream masuk = berkas.getInputStream()) {
            return objectMapper.readValue(masuk, BerkasDemo.class).data();
        } catch (IOException e) {
            throw new IllegalStateException("Berkas data demo tidak bisa dibaca: " + lokasiBerkas, e);
        }
    }

    private void muat(BerkasDemo.Data data) {
        int baru = 0;
        int dilewati = 0;

        // Kelompok sasaran: KLS02 biasanya sudah ada dari seeder TI, jadi tidak ditimpa
        Map<String, KelompokSasaran> kelompokPerId = new HashMap<>();
        for (BerkasDemo.KelompokSasaranDemo k : daftar(data.kelompokSasaran())) {
            Optional<KelompokSasaran> ada = kelompokSasaranRepository.findById(k.id());
            if (ada.isPresent()) {
                kelompokPerId.put(k.id(), ada.get());
                dilewati++;
                continue;
            }
            kelompokPerId.put(k.id(), kelompokSasaranRepository.saveAndFlush(KelompokSasaran.builder()
                    .id(k.id())
                    .kode(k.kode())
                    .nama(k.nama())
                    .targetKaloriMin(k.targetKaloriMin())
                    .targetKaloriMax(k.targetKaloriMax())
                    .targetProteinMin(k.targetProteinMin())
                    .targetLemakMax(k.targetLemakMax())
                    .targetKarbohidratMin(k.targetKarbohidratMin())
                    .targetKarbohidratMax(k.targetKarbohidratMax())
                    .build()));
            baru++;
        }

        // Data harus lolos aturan SIMBG1 (kategori, satuan, status, gizi, rotasi, dst). Jika tidak, seed dihentikan
        validasi(data, kelompokPerId);

        // Bahan baku: nama bersifat unik, jadi nama demo yang sudah dipakai bahan lain menghentikan seed
        Map<String, BahanBaku> bahanPerId = new HashMap<>();
        for (BerkasDemo.BahanBakuDemo b : daftar(data.bahanBaku())) {
            Optional<BahanBaku> ada = bahanBakuRepository.findById(b.id());
            if (ada.isPresent()) {
                bahanPerId.put(b.id(), ada.get());
                dilewati++;
                continue;
            }
            if (bahanBakuRepository.existsByNamaIgnoreCase(b.nama())) {
                throw new IllegalStateException(
                        "Nama bahan demo '" + b.nama() + "' sudah dipakai bahan lain. Seed dihentikan.");
            }
            bahanPerId.put(b.id(), bahanBakuRepository.saveAndFlush(BahanBaku.builder()
                    .id(b.id())
                    .nama(b.nama())
                    .kategori(b.kategori())
                    .satuan(b.satuan())
                    .hargaPerSatuan(b.hargaPerSatuan())
                    .kaloriPerSatuan(b.kaloriPerSatuan())
                    .proteinPerSatuan(b.proteinPerSatuan())
                    .lemakPerSatuan(b.lemakPerSatuan())
                    .karbohidratPerSatuan(b.karbohidratPerSatuan())
                    .status(b.status())
                    .dapurId(b.dapurId())
                    .dibuatOleh(b.dibuatOleh())
                    .build()));
            baru++;
        }

        // Resep: nama menu unik per kelompok sasaran. Nilai gizi dan biaya memakai snapshot dari berkas
        Map<String, Resep> resepPerId = new HashMap<>();
        for (BerkasDemo.ResepDemo r : daftar(data.resep())) {
            Optional<Resep> ada = resepRepository.findById(r.id());
            if (ada.isPresent()) {
                resepPerId.put(r.id(), ada.get());
                dilewati++;
                continue;
            }
            KelompokSasaran kelompok = ambil(kelompokPerId, r.kelompokSasaranId(), "kelompok sasaran", r.id());
            if (resepRepository.existsByKelompokSasaranIdAndNamaMenuIgnoreCase(kelompok.getId(), r.namaMenu())) {
                throw new IllegalStateException(
                        "Nama menu demo '" + r.namaMenu() + "' sudah dipakai resep lain. Seed dihentikan.");
            }
            resepPerId.put(r.id(), resepRepository.saveAndFlush(Resep.builder()
                    .id(r.id())
                    .kelompokSasaran(kelompok)
                    .namaMenu(r.namaMenu())
                    .waktuMakan(r.waktuMakan())
                    .deskripsi(r.deskripsi())
                    .targetPorsi(r.targetPorsi())
                    .kaloriPerPorsi(r.kaloriPerPorsi())
                    .proteinPerPorsi(r.proteinPerPorsi())
                    .lemakPerPorsi(r.lemakPerPorsi())
                    .karbohidratPerPorsi(r.karbohidratPerPorsi())
                    .biayaPerPorsi(r.biayaPerPorsi())
                    .status(r.status())
                    .dapurId(r.dapurId())
                    .dibuatOleh(r.dibuatOleh())
                    .build()));
            baru++;
        }

        // Komposisi bahan resep: jumlah untuk satu batch resep (sebanyak targetPorsi)
        for (BerkasDemo.ResepBahanDemo rb : daftar(data.resepBahan())) {
            if (resepBahanRepository.existsById(rb.id())) {
                dilewati++;
                continue;
            }
            Resep resep = ambil(resepPerId, rb.resepId(), "resep", rb.id());
            BahanBaku bahan = ambil(bahanPerId, rb.bahanBakuId(), "bahan baku", rb.id());
            resepBahanRepository.saveAndFlush(ResepBahan.builder()
                    .id(rb.id())
                    .resep(resep)
                    .bahan(bahan)
                    .jumlah(rb.jumlah())
                    .build());
            baru++;
        }

        // Menu siklus: tanggal dapat digeser lewat app.demo-seed.geser-hari untuk tanggal presentasi lain
        for (BerkasDemo.MenuSiklusDemo m : daftar(data.menuSiklus())) {
            if (menuSiklusRepository.existsById(m.id())) {
                dilewati++;
                continue;
            }
            KelompokSasaran kelompok = ambil(kelompokPerId, m.kelompokSasaranId(), "kelompok sasaran", m.id());
            Resep resep = ambil(resepPerId, m.resepId(), "resep", m.id());
            LocalDate tanggal = m.tanggal().plusDays(geserHari);
            menuSiklusRepository.saveAndFlush(MenuSiklus.builder()
                    .id(m.id())
                    .kelompokSasaran(kelompok)
                    .resep(resep)
                    .tanggal(tanggal)
                    .targetPenerima(m.targetPenerima())
                    .status(m.status())
                    .dapurId(m.dapurId())
                    .sekolahId(m.sekolahId())
                    .dibuatOleh(m.dibuatOleh())
                    .disetujuiOleh(m.disetujuiOleh())
                    .build());
            baru++;
        }

        LOG.info("Data demo SIMBG1 dimuat dari {}: {} baru, {} dilewati, geser {} hari",
                lokasiBerkas, baru, dilewati, geserHari);
    }

    private static double nol(Double v) {
        return v == null ? 0.0 : v;
    }

    private static boolean dalamRentang(double nilai, Double min, Double max) {
        return (min == null || nilai >= min) && (max == null || nilai <= max);
    }

    /**
     * Memeriksa data berkas terhadap aturan SIMBG1 yang sama dengan API. Seluruh pelanggaran
     * dikumpulkan lalu dilaporkan sekaligus, dan seed dihentikan (tidak ada yang tersimpan).
     * Pemeriksaan rotasi dan keunikan hari hanya membandingkan menu di dalam berkas.
     */
    private void validasi(BerkasDemo.Data data, Map<String, KelompokSasaran> kelompokPerId) {
        List<String> galat = new ArrayList<>();

        Map<String, BerkasDemo.BahanBakuDemo> bahanPerId = new HashMap<>();
        for (BerkasDemo.BahanBakuDemo b : daftar(data.bahanBaku())) {
            bahanPerId.put(b.id(), b);
            if (b.nama() == null || b.nama().isBlank()) galat.add("Bahan " + b.id() + ": nama wajib diisi");
            if (!KATEGORI_VALID.contains(b.kategori()))
                galat.add("Bahan " + b.id() + ": kategori '" + b.kategori() + "' tidak valid");
            if (!SATUAN_VALID.contains(b.satuan()))
                galat.add("Bahan " + b.id() + ": satuan '" + b.satuan() + "' tidak valid (GRAM, MILILITER, BUTIR, BUNGKUS)");
            if (!STATUS_BAHAN_VALID.contains(b.status()))
                galat.add("Bahan " + b.id() + ": status '" + b.status() + "' tidak valid");
            if (b.hargaPerSatuan() == null || b.hargaPerSatuan() <= 0)
                galat.add("Bahan " + b.id() + ": harga per satuan harus lebih dari 0");
            double[] gizi = {nol(b.kaloriPerSatuan()), nol(b.proteinPerSatuan()),
                    nol(b.lemakPerSatuan()), nol(b.karbohidratPerSatuan())};
            boolean negatif = false;
            boolean adaIsi = false;
            for (double g : gizi) {
                if (g < 0) negatif = true;
                if (g > 0) adaIsi = true;
            }
            if (negatif || !adaIsi)
                galat.add("Bahan " + b.id() + ": nilai gizi tidak boleh negatif dan minimal satu harus lebih dari 0");
        }

        Map<String, List<BerkasDemo.ResepBahanDemo>> komposisi = new HashMap<>();
        for (BerkasDemo.ResepBahanDemo rb : daftar(data.resepBahan())) {
            komposisi.computeIfAbsent(rb.resepId(), k -> new ArrayList<>()).add(rb);
            if (rb.jumlah() == null || rb.jumlah() <= 0)
                galat.add("Komposisi " + rb.id() + ": jumlah harus lebih dari 0");
        }

        Map<String, BerkasDemo.ResepDemo> resepPerId = new HashMap<>();
        for (BerkasDemo.ResepDemo r : daftar(data.resep())) {
            resepPerId.put(r.id(), r);
            if (!WAKTU_MAKAN_VALID.contains(r.waktuMakan()))
                galat.add("Resep " + r.id() + ": waktu makan harus Sarapan atau Makan Siang");
            if (r.targetPorsi() == null || r.targetPorsi() < 1 || r.targetPorsi() > 1000)
                galat.add("Resep " + r.id() + ": target porsi harus antara 1 sampai 1000");
            if (r.deskripsi() == null || r.deskripsi().isBlank())
                galat.add("Resep " + r.id() + ": deskripsi wajib diisi");
            if (!STATUS_RESEP_VALID.contains(r.status()))
                galat.add("Resep " + r.id() + ": status '" + r.status() + "' tidak valid");

            KelompokSasaran ks = kelompokPerId.get(r.kelompokSasaranId());
            List<BerkasDemo.ResepBahanDemo> items = komposisi.getOrDefault(r.id(), List.of());
            if (items.isEmpty()) galat.add("Resep " + r.id() + ": belum punya bahan");
            if (ks == null || r.targetPorsi() == null || r.targetPorsi() < 1 || items.isEmpty()) continue;

            double kal = 0, pro = 0, lem = 0, kar = 0, biaya = 0;
            boolean lengkap = true;
            for (BerkasDemo.ResepBahanDemo rb : items) {
                BerkasDemo.BahanBakuDemo b = bahanPerId.get(rb.bahanBakuId());
                if (b == null) { lengkap = false; continue; }
                if (!java.util.Objects.equals(b.dapurId(), r.dapurId()))
                    galat.add("Resep " + r.id() + ": bahan " + b.id() + " milik dapur lain");
                double q = nol(rb.jumlah());
                kal += nol(b.kaloriPerSatuan()) * q;
                pro += nol(b.proteinPerSatuan()) * q;
                lem += nol(b.lemakPerSatuan()) * q;
                kar += nol(b.karbohidratPerSatuan()) * q;
                biaya += nol(b.hargaPerSatuan()) * q;
            }
            if (!lengkap) continue;
            int p = r.targetPorsi();
            double kalP = kal / p, proP = pro / p, lemP = lem / p, karP = kar / p, biayaP = biaya / p;
            if (Math.abs(kalP - nol(r.kaloriPerPorsi())) > 0.05 || Math.abs(proP - nol(r.proteinPerPorsi())) > 0.05
                    || Math.abs(lemP - nol(r.lemakPerPorsi())) > 0.05 || Math.abs(karP - nol(r.karbohidratPerPorsi())) > 0.05
                    || Math.abs(biayaP - nol(r.biayaPerPorsi())) > 0.5) {
                galat.add("Resep " + r.id() + ": nilai gizi atau biaya per porsi tidak sama dengan hitungan dari bahan");
            }
            String statusSeharusnya;
            if (biayaP > PAGU_BIAYA_PER_PORSI) {
                statusSeharusnya = "Tidak Layak";
            } else {
                boolean ok = dalamRentang(kalP, ks.getTargetKaloriMin(), ks.getTargetKaloriMax())
                        && (ks.getTargetProteinMin() == null || proP >= ks.getTargetProteinMin())
                        && (ks.getTargetLemakMax() == null || lemP <= ks.getTargetLemakMax())
                        && dalamRentang(karP, ks.getTargetKarbohidratMin(), ks.getTargetKarbohidratMax());
                statusSeharusnya = ok ? "Layak" : "Perlu Revisi";
            }
            if (!"Nonaktif".equals(r.status()) && !statusSeharusnya.equals(r.status()))
                galat.add("Resep " + r.id() + ": status '" + r.status() + "' tidak sesuai hitungan BE ('" + statusSeharusnya + "')");
        }

        List<BerkasDemo.MenuSiklusDemo> menu = daftar(data.menuSiklus());
        for (BerkasDemo.MenuSiklusDemo m : menu) {
            BerkasDemo.ResepDemo r = resepPerId.get(m.resepId());
            if (!STATUS_MENU_VALID.contains(m.status()))
                galat.add("Menu " + m.id() + ": status '" + m.status() + "' tidak valid");
            if (m.tanggal() == null) galat.add("Menu " + m.id() + ": tanggal wajib diisi");
            if (m.targetPenerima() == null || m.targetPenerima() < 1 || m.targetPenerima() > 1000)
                galat.add("Menu " + m.id() + ": target penerima harus antara 1 sampai 1000");
            if (r == null) {
                galat.add("Menu " + m.id() + ": resep " + m.resepId() + " tidak ada di berkas");
            } else {
                if (!"Layak".equals(r.status())) galat.add("Menu " + m.id() + ": resep " + r.id() + " tidak berstatus Layak");
                if (!java.util.Objects.equals(r.dapurId(), m.dapurId()))
                    galat.add("Menu " + m.id() + ": resep " + r.id() + " bukan milik dapur menu");
                if (!java.util.Objects.equals(r.kelompokSasaranId(), m.kelompokSasaranId()))
                    galat.add("Menu " + m.id() + ": resep " + r.id() + " bukan milik kelompok sasaran menu");
            }
        }
        for (int i = 0; i < menu.size(); i++) {
            for (int j = i + 1; j < menu.size(); j++) {
                BerkasDemo.MenuSiklusDemo a = menu.get(i);
                BerkasDemo.MenuSiklusDemo b = menu.get(j);
                if (a.tanggal() == null || b.tanggal() == null) continue;
                if ("Dibatalkan".equals(a.status()) || "Dibatalkan".equals(b.status())) continue;
                if (!java.util.Objects.equals(a.kelompokSasaranId(), b.kelompokSasaranId())) continue;
                if (a.tanggal().equals(b.tanggal()))
                    galat.add("Menu " + a.id() + " dan " + b.id() + ": kelompok sasaran yang sama sudah punya menu pada " + a.tanggal());
                if (java.util.Objects.equals(a.resepId(), b.resepId())
                        && Math.abs(java.time.temporal.ChronoUnit.DAYS.between(a.tanggal(), b.tanggal())) < JEDA_ROTASI_HARI)
                    galat.add("Menu " + a.id() + " dan " + b.id() + ": resep " + a.resepId()
                            + " dipakai kurang dari 6 hari (aturan rotasi 5 hari)");
            }
        }

        if (!galat.isEmpty()) {
            throw new IllegalStateException("Data demo tidak sesuai aturan SIMBG1:\n- "
                    + String.join("\n- ", galat) + "\nSeed dihentikan, tidak ada data yang tersimpan.");
        }
    }

    private static <T> List<T> daftar(List<T> isi) {
        return isi == null ? List.of() : isi;
    }

    private static <T> T ambil(Map<String, T> peta, String id, String jenis, String pemilik) {
        T nilai = peta.get(id);
        if (nilai == null) {
            throw new IllegalStateException("Data demo " + pemilik + " merujuk " + jenis + " " + id
                    + " yang tidak ada di berkas. Seed dihentikan.");
        }
        return nilai;
    }
}
