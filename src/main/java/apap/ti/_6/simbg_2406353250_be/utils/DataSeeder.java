package apap.ti._6.simbg_2406353250_be.utils;

import apap.ti._6.simbg_2406353250_be.models.*;
import apap.ti._6.simbg_2406353250_be.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class DataSeeder implements CommandLineRunner {

    // ID referensi saja (bukan data milik service lain). Samakan dapurId dengan klaim token dummy saat testing.
    private static final String SEED_DAPUR_ID = "DPR0001";
    private static final String SEED_USER_ID = "USR0001";

    // Sekolah tujuan untuk beberapa menu Disetujui, supaya endpoint internal
    // GET /api/internal/menu-siklus punya data untuk SIMBG3 dan SIMBG4.
    // Ganti ID sekolah dengan ID yang ada di seeder SIMBG2 dan dipetakan ke DPR0001 di SIMBG3.
    // Tanggal menu bulanan tetap (tgl 17 dan 24), jadi hasil tes stabil.
    private static final Map<String, String> SEED_SEKOLAH = Map.of(
        "MNS0043", "SKL0001",   // SMP, Disetujui, 17 Nov
        "MNS0044", "SKL0001",   // SMA, Disetujui, 24 Nov
        "MNS0047", "SKL0002"    // SMP, Disetujui, 17 Des
    );

    private final KelompokSasaranRepository kelompokSasaranRepository;
    private final BahanBakuRepository bahanBakuRepository;
    private final ResepRepository resepRepository;
    private final MenuSiklusRepository menuSiklusRepository;

    public DataSeeder(KelompokSasaranRepository kelompokSasaranRepository,
                      BahanBakuRepository bahanBakuRepository,
                      ResepRepository resepRepository,
                      MenuSiklusRepository menuSiklusRepository) {
        this.kelompokSasaranRepository = kelompokSasaranRepository;
        this.bahanBakuRepository = bahanBakuRepository;
        this.resepRepository = resepRepository;
        this.menuSiklusRepository = menuSiklusRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (kelompokSasaranRepository.count() == 0) {
            seedKelompokSasaran();
        }
        if (bahanBakuRepository.count() == 0) {
            seedBahanBaku();
        }
        if (resepRepository.count() == 0) {
            seedResep();
        }
        if (menuSiklusRepository.count() == 0) {
            seedMenuSiklus();
        }
    }

    private void seedKelompokSasaran() {
        List<KelompokSasaran> seeds = List.of(
            KelompokSasaran.builder()
                .id("KLS01").kode("PAUD").nama("Peserta Didik PAUD/TK/RA")
                .targetKaloriMin(350.0).targetKaloriMax(450.0)
                .targetProteinMin(12.0).targetLemakMax(20.0)
                .targetKarbohidratMin(45.0).targetKarbohidratMax(65.0)
                .build(),
            KelompokSasaran.builder()
                .id("KLS02").kode("SD").nama("Peserta Didik SD")
                .targetKaloriMin(500.0).targetKaloriMax(600.0)
                .targetProteinMin(15.0).targetLemakMax(25.0)
                .targetKarbohidratMin(70.0).targetKarbohidratMax(90.0)
                .build(),
            KelompokSasaran.builder()
                .id("KLS03").kode("SMP").nama("Peserta Didik SMP")
                .targetKaloriMin(550.0).targetKaloriMax(650.0)
                .targetProteinMin(17.0).targetLemakMax(27.0)
                .targetKarbohidratMin(75.0).targetKarbohidratMax(95.0)
                .build(),
            KelompokSasaran.builder()
                .id("KLS04").kode("SMA").nama("Peserta Didik SMA")
                .targetKaloriMin(600.0).targetKaloriMax(700.0)
                .targetProteinMin(19.0).targetLemakMax(28.0)
                .targetKarbohidratMin(80.0).targetKarbohidratMax(100.0)
                .build(),
            KelompokSasaran.builder()
                .id("KLS05").kode("3B").nama("Ibu Hamil, Ibu Menyusui, dan Balita")
                .targetKaloriMin(650.0).targetKaloriMax(750.0)
                .targetProteinMin(21.0).targetLemakMax(30.0)
                .targetKarbohidratMin(85.0).targetKarbohidratMax(110.0)
                .build()
        );

        kelompokSasaranRepository.saveAll(seeds);
    }

    private void seedBahanBaku() {
        List<BahanBaku> bahanList = List.of(
            // Karbohidrat
            BahanBaku.builder().id("BHN0001").nama("Beras Putih Premium").kategori("Karbohidrat").satuan("GRAM")
                .hargaPerSatuan(15.0).kaloriPerSatuan(3.6).proteinPerSatuan(0.07).lemakPerSatuan(0.01).karbohidratPerSatuan(0.8).status("Tersedia").build(),
            BahanBaku.builder().id("BHN0002").nama("Kentang Segar").kategori("Karbohidrat").satuan("GRAM")
                .hargaPerSatuan(20.0).kaloriPerSatuan(0.77).proteinPerSatuan(0.02).lemakPerSatuan(0.001).karbohidratPerSatuan(0.17).status("Tersedia").build(),
            BahanBaku.builder().id("BHN0003").nama("Ubi Jalar Kuning").kategori("Karbohidrat").satuan("GRAM")
                .hargaPerSatuan(12.0).kaloriPerSatuan(0.86).proteinPerSatuan(0.016).lemakPerSatuan(0.001).karbohidratPerSatuan(0.2).status("Tersedia").build(),

            // Protein Hewani
            BahanBaku.builder().id("BHN0004").nama("Daging Ayam Fillet").kategori("Protein Hewani").satuan("GRAM")
                .hargaPerSatuan(45.0).kaloriPerSatuan(2.39).proteinPerSatuan(0.27).lemakPerSatuan(0.14).karbohidratPerSatuan(0.0).status("Tersedia").build(),
            BahanBaku.builder().id("BHN0005").nama("Telur Ayam").kategori("Protein Hewani").satuan("BUTIR")
                .hargaPerSatuan(2000.0).kaloriPerSatuan(78.0).proteinPerSatuan(6.0).lemakPerSatuan(5.0).karbohidratPerSatuan(0.6).status("Tersedia").build(),
            BahanBaku.builder().id("BHN0006").nama("Ikan Kembung Segar").kategori("Protein Hewani").satuan("GRAM")
                .hargaPerSatuan(35.0).kaloriPerSatuan(1.25).proteinPerSatuan(0.21).lemakPerSatuan(0.034).karbohidratPerSatuan(0.0).status("Tersedia").build(),
            BahanBaku.builder().id("BHN0007").nama("Daging Sapi Wagyu").kategori("Protein Hewani").satuan("GRAM")
                .hargaPerSatuan(250.0).kaloriPerSatuan(3.0).proteinPerSatuan(0.2).lemakPerSatuan(0.25).karbohidratPerSatuan(0.0).status("Tersedia").build(),

            // Protein Nabati
            BahanBaku.builder().id("BHN0008").nama("Tahu Putih").kategori("Protein Nabati").satuan("GRAM")
                .hargaPerSatuan(10.0).kaloriPerSatuan(0.76).proteinPerSatuan(0.08).lemakPerSatuan(0.048).karbohidratPerSatuan(0.019).status("Tersedia").build(),
            BahanBaku.builder().id("BHN0009").nama("Tempe Kedelai").kategori("Protein Nabati").satuan("GRAM")
                .hargaPerSatuan(12.0).kaloriPerSatuan(1.93).proteinPerSatuan(0.19).lemakPerSatuan(0.11).karbohidratPerSatuan(0.09).status("Tersedia").build(),

            // Sayur & Buah
            BahanBaku.builder().id("BHN0010").nama("Wortel Segar").kategori("Sayur").satuan("GRAM")
                .hargaPerSatuan(12.0).kaloriPerSatuan(0.41).proteinPerSatuan(0.009).lemakPerSatuan(0.002).karbohidratPerSatuan(0.1).status("Tersedia").build(),
            BahanBaku.builder().id("BHN0011").nama("Bayam Hijau").kategori("Sayur").satuan("GRAM")
                .hargaPerSatuan(10.0).kaloriPerSatuan(0.23).proteinPerSatuan(0.029).lemakPerSatuan(0.004).karbohidratPerSatuan(0.036).status("Tersedia").build(),
            BahanBaku.builder().id("BHN0012").nama("Pisang Ambon").kategori("Buah").satuan("BUTIR")
                .hargaPerSatuan(3000.0).kaloriPerSatuan(105.0).proteinPerSatuan(1.3).lemakPerSatuan(0.3).karbohidratPerSatuan(27.0).status("Tersedia").build(),

            // Bahan Nonaktif (Soft Delete)
            BahanBaku.builder().id("BHN0013").nama("Minyak Samin Kadaluarsa").kategori("Lainnya").satuan("MILILITER")
                .hargaPerSatuan(30.0).kaloriPerSatuan(8.0).proteinPerSatuan(0.0).lemakPerSatuan(1.0).karbohidratPerSatuan(0.0)
                .status("Nonaktif").deletedAt(LocalDateTime.now()).build(),
            BahanBaku.builder().id("BHN0014").nama("Penyedap Non-BPOM").kategori("Lainnya").satuan("GRAM")
                .hargaPerSatuan(5.0).kaloriPerSatuan(0.0).proteinPerSatuan(0.0).lemakPerSatuan(0.0).karbohidratPerSatuan(0.0)
                .status("Nonaktif").deletedAt(LocalDateTime.now()).build()
        );

        bahanList.forEach(b -> { b.setDapurId(SEED_DAPUR_ID); b.setDibuatOleh(SEED_USER_ID); });
        bahanBakuRepository.saveAll(bahanList);
    }

    private void seedResep() {
        KelompokSasaran paud = kelompokSasaranRepository.findById("KLS01").orElse(null);
        KelompokSasaran sd = kelompokSasaranRepository.findById("KLS02").orElse(null);
        KelompokSasaran smp = kelompokSasaranRepository.findById("KLS03").orElse(null);
        KelompokSasaran sma = kelompokSasaranRepository.findById("KLS04").orElse(null);
        KelompokSasaran bumil = kelompokSasaranRepository.findById("KLS05").orElse(null);

        BahanBaku beras = bahanBakuRepository.findById("BHN0001").orElse(null);
        BahanBaku kentang = bahanBakuRepository.findById("BHN0002").orElse(null);
        BahanBaku ayam = bahanBakuRepository.findById("BHN0004").orElse(null);
        BahanBaku telur = bahanBakuRepository.findById("BHN0005").orElse(null);
        BahanBaku ikan = bahanBakuRepository.findById("BHN0006").orElse(null);
        BahanBaku wagyu = bahanBakuRepository.findById("BHN0007").orElse(null);
        BahanBaku tahu = bahanBakuRepository.findById("BHN0008").orElse(null);
        BahanBaku tempe = bahanBakuRepository.findById("BHN0009").orElse(null);
        BahanBaku wortel = bahanBakuRepository.findById("BHN0010").orElse(null);
        BahanBaku bayam = bahanBakuRepository.findById("BHN0011").orElse(null);

        List<Resep> resepList = new ArrayList<>();

        // RSP0001 - LAYAK (PAUD)
        // 100g Beras, 50g Ayam, 30g Wortel per porsi
        Resep r1 = Resep.builder().id("RSP0001").kelompokSasaran(paud).namaMenu("Nasi Tim Ayam Wortel").waktuMakan("Sarapan")
                .deskripsi("Nasi tim bergizi kaya protein").targetPorsi(100).listOfResepBahan(new ArrayList<>()).build();
        r1.getListOfResepBahan().add(ResepBahan.builder().id("RSB0001").resep(r1).bahan(beras).jumlah(10000.0).build());
        r1.getListOfResepBahan().add(ResepBahan.builder().id("RSB0002").resep(r1).bahan(ayam).jumlah(5000.0).build());
        r1.getListOfResepBahan().add(ResepBahan.builder().id("RSB0003").resep(r1).bahan(wortel).jumlah(3000.0).build());
        r1.setKaloriPerPorsi(491.8); r1.setProteinPerPorsi(20.77); r1.setLemakPerPorsi(8.06); r1.setKarbohidratPerPorsi(83.0); r1.setBiayaPerPorsi(4110.0); r1.setStatus("Layak");
        resepList.add(r1);

        // RSP0002 - PERLU REVISI (PAUD)
        // 100g Beras, 20g Wortel per porsi (Kurang Protein)
        Resep r2 = Resep.builder().id("RSP0002").kelompokSasaran(paud).namaMenu("Nasi Polos Wortel").waktuMakan("Sarapan")
                .deskripsi("Nasi dan sayur wortel hemat").targetPorsi(100).listOfResepBahan(new ArrayList<>()).build();
        r2.getListOfResepBahan().add(ResepBahan.builder().id("RSB0004").resep(r2).bahan(beras).jumlah(10000.0).build());
        r2.getListOfResepBahan().add(ResepBahan.builder().id("RSB0005").resep(r2).bahan(wortel).jumlah(2000.0).build());
        r2.setKaloriPerPorsi(368.2); r2.setProteinPerPorsi(7.18); r2.setLemakPerPorsi(1.04); r2.setKarbohidratPerPorsi(82.0); r2.setBiayaPerPorsi(1740.0); r2.setStatus("Perlu Revisi");
        resepList.add(r2);

        // RSP0003 - TIDAK LAYAK (PAUD - Overbudget)
        // 100g Wagyu per porsi
        Resep r3 = Resep.builder().id("RSP0003").kelompokSasaran(paud).namaMenu("Steak Wagyu Premium").waktuMakan("Makan Siang")
                .deskripsi("Sajian daging wagyu empuk").targetPorsi(100).listOfResepBahan(new ArrayList<>()).build();
        r3.getListOfResepBahan().add(ResepBahan.builder().id("RSB0006").resep(r3).bahan(wagyu).jumlah(10000.0).build());
        r3.setKaloriPerPorsi(300.0); r3.setProteinPerPorsi(20.0); r3.setLemakPerPorsi(25.0); r3.setKarbohidratPerPorsi(0.0); r3.setBiayaPerPorsi(25000.0); r3.setStatus("Tidak Layak");
        resepList.add(r3);

        // RSP0004 - LAYAK (SD)
        // 120g Beras, 1 Butir Telur per porsi
        Resep r4 = Resep.builder().id("RSP0004").kelompokSasaran(sd).namaMenu("Nasi Kuning Telur Dadar").waktuMakan("Sarapan")
                .deskripsi("Nasi kuning harum dengan telur").targetPorsi(100).listOfResepBahan(new ArrayList<>()).build();
        r4.getListOfResepBahan().add(ResepBahan.builder().id("RSB0007").resep(r4).bahan(beras).jumlah(12000.0).build());
        r4.getListOfResepBahan().add(ResepBahan.builder().id("RSB0008").resep(r4).bahan(telur).jumlah(100.0).build());
        r4.setKaloriPerPorsi(510.0); r4.setProteinPerPorsi(14.4); r4.setLemakPerPorsi(6.2); r4.setKarbohidratPerPorsi(96.6); r4.setBiayaPerPorsi(3800.0); r4.setStatus("Layak");
        resepList.add(r4);

        // RSP0005 - LAYAK (SD)
        // 100g Beras, 80g Ikan Kembung, 30g Wortel per porsi
        Resep r5 = Resep.builder().id("RSP0005").kelompokSasaran(sd).namaMenu("Sup Ikan Kembung").waktuMakan("Makan Siang")
                .deskripsi("Sup bening segar kaya omega 3").targetPorsi(100).listOfResepBahan(new ArrayList<>()).build();
        r5.getListOfResepBahan().add(ResepBahan.builder().id("RSB0009").resep(r5).bahan(beras).jumlah(10000.0).build());
        r5.getListOfResepBahan().add(ResepBahan.builder().id("RSB0010").resep(r5).bahan(ikan).jumlah(8000.0).build());
        r5.getListOfResepBahan().add(ResepBahan.builder().id("RSB0011").resep(r5).bahan(wortel).jumlah(3000.0).build());
        r5.setKaloriPerPorsi(472.3); r5.setProteinPerPorsi(24.07); r5.setLemakPerPorsi(3.78); r5.setKarbohidratPerPorsi(83.0); r5.setBiayaPerPorsi(4660.0); r5.setStatus("Layak");
        resepList.add(r5);

        // RSP0006 - PERLU REVISI (SMP)
        // 150g Kentang, 50g Tahu per porsi
        Resep r6 = Resep.builder().id("RSP0006").kelompokSasaran(smp).namaMenu("Perkedel Kentang Tahu").waktuMakan("Sarapan")
                .deskripsi("Karbohidrat kentang olahan").targetPorsi(100).listOfResepBahan(new ArrayList<>()).build();
        r6.getListOfResepBahan().add(ResepBahan.builder().id("RSB0012").resep(r6).bahan(kentang).jumlah(15000.0).build());
        r6.getListOfResepBahan().add(ResepBahan.builder().id("RSB0013").resep(r6).bahan(tahu).jumlah(5000.0).build());
        r6.setKaloriPerPorsi(153.5); r6.setProteinPerPorsi(7.0); r6.setLemakPerPorsi(2.55); r6.setKarbohidratPerPorsi(26.45); r6.setBiayaPerPorsi(3500.0); r6.setStatus("Perlu Revisi");
        resepList.add(r6);

        // RSP0007 - LAYAK (SMP)
        // 130g Beras, 60g Ayam per porsi
        Resep r7 = Resep.builder().id("RSP0007").kelompokSasaran(smp).namaMenu("Nasi Goreng Ayam").waktuMakan("Sarapan")
                .deskripsi("Nasi goreng lezat tinggi kalori").targetPorsi(100).listOfResepBahan(new ArrayList<>()).build();
        r7.getListOfResepBahan().add(ResepBahan.builder().id("RSB0014").resep(r7).bahan(beras).jumlah(13000.0).build());
        r7.getListOfResepBahan().add(ResepBahan.builder().id("RSB0015").resep(r7).bahan(ayam).jumlah(6000.0).build());
        r7.setKaloriPerPorsi(611.4); r7.setProteinPerPorsi(25.3); r7.setLemakPerPorsi(9.7); r7.setKarbohidratPerPorsi(104.0); r7.setBiayaPerPorsi(4650.0); r7.setStatus("Layak");
        resepList.add(r7);

        // RSP0008 - LAYAK (SMA)
        // 140g Beras, 60g Ayam, 40g Tempe per porsi
        Resep r8 = Resep.builder().id("RSP0008").kelompokSasaran(sma).namaMenu("Nasi Semur Ayam Tempe").waktuMakan("Makan Siang")
                .deskripsi("Menu lengkap manis gurih").targetPorsi(100).listOfResepBahan(new ArrayList<>()).build();
        r8.getListOfResepBahan().add(ResepBahan.builder().id("RSB0016").resep(r8).bahan(beras).jumlah(14000.0).build());
        r8.getListOfResepBahan().add(ResepBahan.builder().id("RSB0017").resep(r8).bahan(ayam).jumlah(6000.0).build());
        r8.getListOfResepBahan().add(ResepBahan.builder().id("RSB0018").resep(r8).bahan(tempe).jumlah(4000.0).build());
        r8.setKaloriPerPorsi(724.6); r8.setProteinPerPorsi(33.6); r8.setLemakPerPorsi(14.2); r8.setKarbohidratPerPorsi(115.6); r8.setBiayaPerPorsi(5280.0); r8.setStatus("Layak");
        resepList.add(r8);

        // RSP0009 - LAYAK (Ibu Hamil / 3B)
        // 120g Beras, 1.5 Butir Telur, 50g Bayam per porsi
        Resep r9 = Resep.builder().id("RSP0009").kelompokSasaran(bumil).namaMenu("Nasi Sup Bayam Telur").waktuMakan("Sarapan")
                .deskripsi("Kaya asam folat dan zat besi").targetPorsi(100).listOfResepBahan(new ArrayList<>()).build();
        r9.getListOfResepBahan().add(ResepBahan.builder().id("RSB0019").resep(r9).bahan(beras).jumlah(12000.0).build());
        r9.getListOfResepBahan().add(ResepBahan.builder().id("RSB0020").resep(r9).bahan(telur).jumlah(150.0).build());
        r9.getListOfResepBahan().add(ResepBahan.builder().id("RSB0021").resep(r9).bahan(bayam).jumlah(5000.0).build());
        r9.setKaloriPerPorsi(560.5); r9.setProteinPerPorsi(18.85); r9.setLemakPerPorsi(8.9); r9.setKarbohidratPerPorsi(98.7); r9.setBiayaPerPorsi(5300.0); r9.setStatus("Layak");
        resepList.add(r9);

        // RSP0010 - NONAKTIF (Soft Delete)
        Resep r10 = Resep.builder().id("RSP0010").kelompokSasaran(paud).namaMenu("Bubur Ayam Lama").waktuMakan("Sarapan")
                .deskripsi("Resep lama terhapus").targetPorsi(50).status("Nonaktif").deletedAt(LocalDateTime.now()).listOfResepBahan(new ArrayList<>()).build();
        resepList.add(r10);

        resepList.forEach(r -> { r.setDapurId(SEED_DAPUR_ID); r.setDibuatOleh(SEED_USER_ID); });
        resepRepository.saveAll(resepList);
    }

    private void seedMenuSiklus() {
        KelompokSasaran paud = kelompokSasaranRepository.findById("KLS01").orElse(null);
        KelompokSasaran sd = kelompokSasaranRepository.findById("KLS02").orElse(null);
        KelompokSasaran smp = kelompokSasaranRepository.findById("KLS03").orElse(null);
        KelompokSasaran sma = kelompokSasaranRepository.findById("KLS04").orElse(null);
        KelompokSasaran bumil = kelompokSasaranRepository.findById("KLS05").orElse(null);

        Resep rsp1 = resepRepository.findById("RSP0001").orElse(null); // PAUD
        Resep rsp4 = resepRepository.findById("RSP0004").orElse(null); // SD 1
        Resep rsp5 = resepRepository.findById("RSP0005").orElse(null); // SD 2
        Resep rsp7 = resepRepository.findById("RSP0007").orElse(null); // SMP
        Resep rsp8 = resepRepository.findById("RSP0008").orElse(null); // SMA
        Resep rsp9 = resepRepository.findById("RSP0009").orElse(null); // Bumil (3B)

        LocalDate today = LocalDate.now();
        int currentYear = today.getYear();
        List<MenuSiklus> menuList = new ArrayList<>();
        int counter = 1;

        // =========================================================================
        // CASE 1: 48 DATA DISETUJUI (4 Jadwal Disetujui Setiap Bulan: Jan - Des)
        // =========================================================================
        for (int month = 1; month <= 12; month++) {
            // Minggu 1: PAUD
            menuList.add(MenuSiklus.builder()
                .id(String.format("MNS%04d", counter++))
                .kelompokSasaran(paud).resep(rsp1)
                .tanggal(LocalDate.of(currentYear, month, 3))
                .targetPenerima(110 + (month * 5))
                .status("Disetujui").build());

            // Minggu 2: SD (Rotasi resep berbeda antara bulan ganjil & genap)
            menuList.add(MenuSiklus.builder()
                .id(String.format("MNS%04d", counter++))
                .kelompokSasaran(sd).resep(month % 2 == 1 ? rsp4 : rsp5)
                .tanggal(LocalDate.of(currentYear, month, 10))
                .targetPenerima(240 + (month * 8))
                .status("Disetujui").build());

            // Minggu 3: SMP & SMA
            menuList.add(MenuSiklus.builder()
                .id(String.format("MNS%04d", counter++))
                .kelompokSasaran(smp).resep(rsp7)
                .tanggal(LocalDate.of(currentYear, month, 17))
                .targetPenerima(300 + (month * 10))
                .status("Disetujui").build());

            // Minggu 4: SMA atau Ibu Hamil (Bergantian tiap bulan)
            menuList.add(MenuSiklus.builder()
                .id(String.format("MNS%04d", counter++))
                .kelompokSasaran(month % 2 == 1 ? sma : bumil)
                .resep(month % 2 == 1 ? rsp8 : rsp9)
                .tanggal(LocalDate.of(currentYear, month, 24))
                .targetPenerima(month % 2 == 1 ? 340 + (month * 6) : 90 + (month * 4))
                .status("Disetujui").build());
        }

        // =========================================================================
        // CASE 2: DATA DISETUJUI SEKITAR HARI INI (Untuk Tes Rotasi 5 Hari & Lock Resep)
        // =========================================================================
        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0049
            .kelompokSasaran(sd).resep(rsp4)
            .tanggal(today.minusDays(2))
            .targetPenerima(260)
            .status("Disetujui").build());

        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0050
            .kelompokSasaran(sd).resep(rsp5)
            .tanggal(today.plusDays(1))
            .targetPenerima(265)
            .status("Disetujui").build());

        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0051
            .kelompokSasaran(paud).resep(rsp1)
            .tanggal(today.plusDays(1))
            .targetPenerima(125)
            .status("Disetujui").build());

        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0052
            .kelompokSasaran(smp).resep(rsp7)
            .tanggal(today.plusDays(2))
            .targetPenerima(315)
            .status("Disetujui").build());

        // =========================================================================
        // CASE 3: KEDALUWARSA (Tanggal Pelaksanaan Sudah Lewat)
        // =========================================================================
        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0053
            .kelompokSasaran(paud).resep(rsp1)
            .tanggal(today.minusDays(6))
            .targetPenerima(115)
            .status("Kedaluwarsa").build());

        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0054
            .kelompokSasaran(smp).resep(rsp7)
            .tanggal(today.minusDays(4))
            .targetPenerima(290)
            .status("Kedaluwarsa").build());

        // =========================================================================
        // CASE 4: DRAFT (Siap Diajukan ke Review)
        // =========================================================================
        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0055
            .kelompokSasaran(paud).resep(rsp1)
            .tanggal(today.plusDays(8))
            .targetPenerima(130)
            .status("Draft").build());

        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0056
            .kelompokSasaran(sma).resep(rsp8)
            .tanggal(today.plusDays(9))
            .targetPenerima(350)
            .status("Draft").build());

        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0057
            .kelompokSasaran(bumil).resep(rsp9)
            .tanggal(today.plusDays(10))
            .targetPenerima(95)
            .status("Draft").build());

        // =========================================================================
        // CASE 5: DITOLAK
        // =========================================================================
        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0058
            .kelompokSasaran(smp).resep(rsp7)
            .tanggal(today.plusDays(11))
            .targetPenerima(310)
            .status("Ditolak").build());

        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0059
            .kelompokSasaran(sma).resep(rsp8)
            .tanggal(today.plusDays(12))
            .targetPenerima(345)
            .status("Ditolak").build());

        // =========================================================================
        // CASE 6: DIBATALKAN (Soft Delete)
        // =========================================================================
        menuList.add(MenuSiklus.builder()
            .id(String.format("MNS%04d", counter++)) // MNS0060
            .kelompokSasaran(paud).resep(rsp1)
            .tanggal(today.plusDays(14))
            .targetPenerima(120)
            .status("Dibatalkan")
            .deletedAt(LocalDateTime.now()).build());

        menuList.forEach(m -> {
            m.setDapurId(SEED_DAPUR_ID);
            m.setDibuatOleh(SEED_USER_ID);
            m.setSekolahId(SEED_SEKOLAH.get(m.getId())); // null untuk menu yang tidak terdaftar
        });
        menuSiklusRepository.saveAll(menuList);
    }
}