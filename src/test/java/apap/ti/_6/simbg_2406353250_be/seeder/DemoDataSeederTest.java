package apap.ti._6.simbg_2406353250_be.seeder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

// Pengujian seeder demo SIMBG1 tanpa database: repository di-mock, berkas dibaca dari classpath
class DemoDataSeederTest {

    private static final String BERKAS_BAWAAN = "classpath:demo/simbg1.json";

    private KelompokSasaranRepository kelompokRepo;
    private BahanBakuRepository bahanRepo;
    private ResepRepository resepRepo;
    private ResepBahanRepository resepBahanRepo;
    private MenuSiklusRepository menuRepo;
    private TransactionTemplate transaksi;
    private final ObjectMapper objectMapper = JsonMapper.builder().build();

    @BeforeEach
    @SuppressWarnings("unchecked")
    void siapkan() {
        kelompokRepo = mock(KelompokSasaranRepository.class);
        bahanRepo = mock(BahanBakuRepository.class);
        resepRepo = mock(ResepRepository.class);
        resepBahanRepo = mock(ResepBahanRepository.class);
        menuRepo = mock(MenuSiklusRepository.class);
        transaksi = mock(TransactionTemplate.class);

        doAnswer(inv -> {
            ((Consumer<Object>) inv.getArgument(0)).accept(null);
            return null;
        }).when(transaksi).executeWithoutResult(any());

        when(kelompokRepo.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
        when(bahanRepo.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
        when(resepRepo.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
        when(resepBahanRepo.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
        when(menuRepo.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private DemoDataSeeder seeder(String lokasi, int geserHari) {
        return new DemoDataSeeder(kelompokRepo, bahanRepo, resepRepo, resepBahanRepo, menuRepo,
                transaksi, objectMapper, new DefaultResourceLoader(), lokasi, geserHari);
    }

    private static String bacaBerkasBawaan() throws IOException {
        try (InputStream masuk = DemoDataSeederTest.class.getResourceAsStream("/demo/simbg1.json")) {
            return new String(masuk.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String tulisBerkas(Path folder, String isi) throws IOException {
        Path berkas = folder.resolve("simbg1-uji.json");
        Files.writeString(berkas, isi, StandardCharsets.UTF_8);
        return berkas.toUri().toString();
    }

    @Test
    void seedMemuatSemuaDataDemo() {
        seeder(BERKAS_BAWAAN, 0).run(null);

        verify(kelompokRepo, times(1)).saveAndFlush(any(KelompokSasaran.class));
        verify(bahanRepo, times(16)).saveAndFlush(any(BahanBaku.class));
        verify(resepRepo, times(10)).saveAndFlush(any(Resep.class));
        verify(resepBahanRepo, times(40)).saveAndFlush(any(ResepBahan.class));
        verify(menuRepo, times(16)).saveAndFlush(any(MenuSiklus.class));
    }

    @Test
    void dataYangSudahAdaDilewatiSehinggaSeedAmanDiulang() {
        KelompokSasaran sd = KelompokSasaran.builder().id("KLS02").kode("SD").nama("Peserta Didik SD")
                .targetKaloriMin(500.0).targetKaloriMax(600.0).targetProteinMin(15.0).targetLemakMax(25.0)
                .targetKarbohidratMin(70.0).targetKarbohidratMax(90.0).build();
        when(kelompokRepo.findById("KLS02")).thenReturn(Optional.of(sd));
        when(bahanRepo.findById(any())).thenAnswer(inv -> Optional.of(BahanBaku.builder().id(inv.getArgument(0)).build()));
        when(resepRepo.findById(any())).thenAnswer(inv -> Optional.of(Resep.builder().id(inv.getArgument(0)).build()));
        when(resepBahanRepo.existsById(any())).thenReturn(true);
        when(menuRepo.existsById(any())).thenReturn(true);

        seeder(BERKAS_BAWAAN, 0).run(null);

        verify(kelompokRepo, never()).saveAndFlush(any());
        verify(bahanRepo, never()).saveAndFlush(any());
        verify(resepRepo, never()).saveAndFlush(any());
        verify(resepBahanRepo, never()).saveAndFlush(any());
        verify(menuRepo, never()).saveAndFlush(any());
    }

    @Test
    void tanggalMenuDapatDigeserUntukTanggalPresentasiLain() {
        seeder(BERKAS_BAWAAN, 7).run(null);

        ArgumentCaptor<MenuSiklus> menu = ArgumentCaptor.forClass(MenuSiklus.class);
        verify(menuRepo, times(16)).saveAndFlush(menu.capture());
        MenuSiklus pertama = menu.getAllValues().stream()
                .filter(m -> "MNS0901".equals(m.getId())).findFirst().orElseThrow();
        assertEquals(LocalDate.of(2026, 12, 2), pertama.getTanggal()); // 25 Nov + 7 hari
    }

    @Test
    void namaBahanDemoYangSudahDipakaiMenghentikanSeed() {
        when(bahanRepo.existsByNamaIgnoreCase("Beras Demo Lazuardi")).thenReturn(true);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> seeder(BERKAS_BAWAAN, 0).run(null));

        assertTrue(e.getMessage().contains("Beras Demo Lazuardi"));
    }

    @Test
    void satuanTidakValidMenghentikanSeedSebelumBahanDisimpan(@TempDir Path folder) throws IOException {
        String isi = bacaBerkasBawaan().replace("\"satuan\": \"GRAM\"", "\"satuan\": \"KG\"");
        String lokasi = tulisBerkas(folder, isi);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> seeder(lokasi, 0).run(null));

        assertTrue(e.getMessage().contains("satuan 'KG' tidak valid"));
        verify(bahanRepo, never()).saveAndFlush(any());
        verify(menuRepo, never()).saveAndFlush(any());
    }

    @Test
    void kategoriTidakValidMenghentikanSeed(@TempDir Path folder) throws IOException {
        String isi = bacaBerkasBawaan().replace("\"kategori\": \"Sayur\"", "\"kategori\": \"Sayuran\"");
        String lokasi = tulisBerkas(folder, isi);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> seeder(lokasi, 0).run(null));

        assertTrue(e.getMessage().contains("kategori 'Sayuran' tidak valid"));
    }

    @Test
    void rotasiResepKurangDariEnamHariMenghentikanSeed(@TempDir Path folder) throws IOException {
        // MNS0902 digeser ke 30 Nov: hanya 5 hari setelah MNS0901 yang memakai resep sama
        String isi = bacaBerkasBawaan().replace("\"tanggal\": \"2026-12-01\"", "\"tanggal\": \"2026-11-30\"");
        String lokasi = tulisBerkas(folder, isi);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> seeder(lokasi, 0).run(null));

        assertTrue(e.getMessage().contains("rotasi 5 hari"));
        verify(menuRepo, never()).saveAndFlush(any());
    }

    @Test
    void berkasTidakDitemukanMenghasilkanPesanJelas() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> seeder("classpath:demo/tidak-ada.json", 0).run(null));

        assertTrue(e.getMessage().contains("tidak bisa dibaca"));
    }
}
