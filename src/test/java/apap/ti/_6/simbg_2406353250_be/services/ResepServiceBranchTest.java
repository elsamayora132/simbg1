package apap.ti._6.simbg_2406353250_be.services;

import apap.ti._6.simbg_2406353250_be.dto.requests.resep.CreateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resep.UpdateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.CreateResepBahanRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.UpdateResepBahanRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.resep.ResepResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.resep.ResepNotFoundException;
import apap.ti._6.simbg_2406353250_be.exceptions.resep.ResepValidationException;
import apap.ti._6.simbg_2406353250_be.models.BahanBaku;
import apap.ti._6.simbg_2406353250_be.models.KelompokSasaran;
import apap.ti._6.simbg_2406353250_be.models.Resep;
import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.KelompokSasaranRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepRepository;
import apap.ti._6.simbg_2406353250_be.security.CurrentUser;
import apap.ti._6.simbg_2406353250_be.services.resep.ResepServiceImpl;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class ResepServiceBranchTest {

    @Mock private ResepRepository resepRepository;
    @Mock private KelompokSasaranRepository kelompokSasaranRepository;
    @Mock private BahanBakuRepository bahanBakuRepository;
    @Mock private MenuSiklusRepository menuSiklusRepository;
    @Mock private IdGeneratorService idGeneratorService;
    @Mock private CurrentUser currentUser;

    @InjectMocks
    private ResepServiceImpl resepService;

    private KelompokSasaran ks;
    private BahanBaku bahan;
    private Resep resep;

    @BeforeEach
    void setUp() {
        lenient().when(currentUser.isGlobal()).thenReturn(true);
        lenient().when(currentUser.canAccess(any())).thenReturn(true);
        lenient().when(currentUser.resolveDapurId(any())).thenReturn("DPR0001");
        lenient().when(currentUser.id()).thenReturn("USR0001");

        ks = KelompokSasaran.builder()
                .id("KLS01").nama("PAUD/TK")
                .targetKaloriMin(100.0).targetKaloriMax(500.0)
                .targetProteinMin(10.0).targetLemakMax(20.0)
                .targetKarbohidratMin(50.0).targetKarbohidratMax(100.0)
                .build();

        bahan = BahanBaku.builder()
                .id("BHN0001").nama("Daging Ayam").satuan("GRAM")
                .hargaPerSatuan(100.0).kaloriPerSatuan(2.0).proteinPerSatuan(0.2)
                .lemakPerSatuan(0.05).karbohidratPerSatuan(0.5)
                .status("Tersedia").dapurId("DPR0001")
                .build();

        resep = Resep.builder()
                .id("RSP0001").kelompokSasaran(ks).namaMenu("Nasi Ayam")
                .waktuMakan("Sarapan").deskripsi("Resep sarapan sehat")
                .targetPorsi(10).status("Layak").dapurId("DPR0001")
                .listOfResepBahan(new ArrayList<>())
                .build();
        resep.setCreatedAt(LocalDateTime.now());
        resep.setUpdatedAt(LocalDateTime.now());
    }

    // ==================== HELPER ====================

    private CreateResepBahanRequest item(String bahanId, Double jumlah) {
        CreateResepBahanRequest r = new CreateResepBahanRequest();
        r.setBahanId(bahanId);
        r.setJumlah(jumlah);
        return r;
    }

    /** Request create yang valid (hasilnya status Layak dengan bahan/ks bawaan). */
    private CreateResepRequest requestValid() {
        CreateResepRequest r = new CreateResepRequest();
        r.setKelompokSasaranId("KLS01");
        r.setNamaMenu("Nasi Ayam");
        r.setWaktuMakan("Sarapan");
        r.setDeskripsi("Menu sehat");
        r.setTargetPorsi(10);
        r.setItems(List.of(item("BHN0001", 1200.0)));
        return r;
    }

    private void stubKelompokSasaran() {
        when(kelompokSasaranRepository.findById("KLS01")).thenReturn(Optional.of(ks));
    }

    /** Menjalankan createResep dengan ks dan bahan yang sudah diatur di test, mengembalikan responsnya. */
    private ResepResponse createDenganBahanDanKs() {
        stubKelompokSasaran();
        when(bahanBakuRepository.findById("BHN0001")).thenReturn(Optional.of(bahan));
        when(resepRepository.save(any(Resep.class))).thenAnswer(i -> i.getArgument(0));
        return resepService.createResep(requestValid());
    }

    private void assertCreateGagal(CreateResepRequest request, String potonganPesan) {
        ResepValidationException ex = assertThrows(ResepValidationException.class,
                () -> resepService.createResep(request));
        assertTrue(ex.getMessage().contains(potonganPesan),
                "Pesan tidak sesuai: " + ex.getMessage());
        verify(resepRepository, never()).save(any(Resep.class));
    }

    // ==================== getAllResep ====================

    @Test
    @DisplayName("GIVEN akses ditolak WHEN getAllResep THEN resep disaring dari hasil")
    void getAllResep_AksesDitolak_HasilKosong() {
        when(resepRepository.findByDeletedAtIsNull()).thenReturn(List.of(resep));
        when(currentUser.canAccess("DPR0001")).thenReturn(false);

        assertTrue(resepService.getAllResep().isEmpty());
    }

    @Test
    @DisplayName("GIVEN dua resep WHEN getAllResep THEN diurutkan berdasarkan ID")
    void getAllResep_Terurut() {
        Resep kedua = Resep.builder()
                .id("RSP0000").kelompokSasaran(ks).namaMenu("Bubur").waktuMakan("Sarapan")
                .deskripsi("d").targetPorsi(5).status("Layak").dapurId("DPR0001")
                .listOfResepBahan(new ArrayList<>()).build();
        when(resepRepository.findByDeletedAtIsNull()).thenReturn(List.of(resep, kedua));

        List<ResepResponse> hasil = resepService.getAllResep();

        assertEquals(2, hasil.size());
        assertEquals("RSP0000", hasil.get(0).getId());
        assertEquals("RSP0001", hasil.get(1).getId());
    }

    // ==================== createResep: validasi umum ====================

    @Test
    @DisplayName("createResep: nama menu null ditolak")
    void create_NamaNull() {
        stubKelompokSasaran();
        CreateResepRequest r = requestValid();
        r.setNamaMenu(null);
        assertCreateGagal(r, "Nama menu wajib diisi");
    }

    @Test
    @DisplayName("createResep: nama menu kosong/spasi ditolak")
    void create_NamaKosong() {
        stubKelompokSasaran();
        CreateResepRequest r = requestValid();
        r.setNamaMenu("   ");
        assertCreateGagal(r, "Nama menu wajib diisi");
    }

    @Test
    @DisplayName("createResep: waktu makan null ditolak")
    void create_WaktuMakanNull() {
        stubKelompokSasaran();
        CreateResepRequest r = requestValid();
        r.setWaktuMakan(null);
        assertCreateGagal(r, "Waktu makan harus");
    }

    @Test
    @DisplayName("createResep: waktu makan di luar daftar ditolak")
    void create_WaktuMakanTidakValid() {
        stubKelompokSasaran();
        CreateResepRequest r = requestValid();
        r.setWaktuMakan("Makan Malam");
        assertCreateGagal(r, "Waktu makan harus");
    }

    @Test
    @DisplayName("createResep: deskripsi null ditolak")
    void create_DeskripsiNull() {
        stubKelompokSasaran();
        CreateResepRequest r = requestValid();
        r.setDeskripsi(null);
        assertCreateGagal(r, "Deskripsi wajib diisi");
    }

    @Test
    @DisplayName("createResep: deskripsi kosong ditolak")
    void create_DeskripsiKosong() {
        stubKelompokSasaran();
        CreateResepRequest r = requestValid();
        r.setDeskripsi("  ");
        assertCreateGagal(r, "Deskripsi wajib diisi");
    }

    @Test
    @DisplayName("createResep: target porsi null ditolak")
    void create_TargetPorsiNull() {
        stubKelompokSasaran();
        CreateResepRequest r = requestValid();
        r.setTargetPorsi(null);
        assertCreateGagal(r, "Target porsi");
    }

    @Test
    @DisplayName("createResep: target porsi 0 ditolak")
    void create_TargetPorsiNol() {
        stubKelompokSasaran();
        CreateResepRequest r = requestValid();
        r.setTargetPorsi(0);
        assertCreateGagal(r, "Target porsi");
    }

    @Test
    @DisplayName("createResep: target porsi 1001 ditolak")
    void create_TargetPorsiMelebihiBatas() {
        stubKelompokSasaran();
        CreateResepRequest r = requestValid();
        r.setTargetPorsi(1001);
        assertCreateGagal(r, "Target porsi");
    }

    @Test
    @DisplayName("createResep: nama menu sudah dipakai pada kelompok sasaran yang sama")
    void create_NamaMenuDuplikat() {
        stubKelompokSasaran();
        when(resepRepository.existsByKelompokSasaranIdAndNamaMenuIgnoreCase("KLS01", "Nasi Ayam"))
                .thenReturn(true);
        assertCreateGagal(requestValid(), "Nama menu sudah digunakan");
    }

    // ==================== createResep: daftar bahan ====================

    @Test
    @DisplayName("createResep: daftar bahan null ditolak")
    void create_ItemsNull() {
        stubKelompokSasaran();
        CreateResepRequest r = requestValid();
        r.setItems(null);
        assertCreateGagal(r, "Daftar bahan resep tidak boleh kosong");
    }

    @Test
    @DisplayName("createResep: daftar bahan kosong ditolak")
    void create_ItemsKosong() {
        stubKelompokSasaran();
        CreateResepRequest r = requestValid();
        r.setItems(new ArrayList<>());
        assertCreateGagal(r, "Daftar bahan resep tidak boleh kosong");
    }

    @Test
    @DisplayName("createResep: bahan baku tidak ditemukan")
    void create_BahanTidakDitemukan() {
        stubKelompokSasaran();
        when(bahanBakuRepository.findById("BHN9999")).thenReturn(Optional.empty());
        CreateResepRequest r = requestValid();
        r.setItems(List.of(item("BHN9999", 10.0)));
        assertCreateGagal(r, "tidak ditemukan");
    }

    @Test
    @DisplayName("createResep: bahan berstatus Nonaktif ditolak")
    void create_BahanNonaktif() {
        stubKelompokSasaran();
        bahan.setStatus("Nonaktif");
        when(bahanBakuRepository.findById("BHN0001")).thenReturn(Optional.of(bahan));
        assertCreateGagal(requestValid(), "dinonaktifkan");
    }

    @Test
    @DisplayName("createResep: bahan yang sudah dihapus (deletedAt terisi) ditolak")
    void create_BahanDihapus() {
        stubKelompokSasaran();
        bahan.setDeletedAt(LocalDateTime.now());
        when(bahanBakuRepository.findById("BHN0001")).thenReturn(Optional.of(bahan));
        assertCreateGagal(requestValid(), "dinonaktifkan");
    }

    @Test
    @DisplayName("createResep: bahan dari dapur berbeda ditolak")
    void create_BahanBedaDapur() {
        stubKelompokSasaran();
        bahan.setDapurId("DPR0002");
        when(bahanBakuRepository.findById("BHN0001")).thenReturn(Optional.of(bahan));
        assertCreateGagal(requestValid(), "bukan milik dapur yang sama");
    }

    @Test
    @DisplayName("createResep: jumlah bahan null ditolak")
    void create_JumlahNull() {
        stubKelompokSasaran();
        when(bahanBakuRepository.findById("BHN0001")).thenReturn(Optional.of(bahan));
        CreateResepRequest r = requestValid();
        r.setItems(List.of(item("BHN0001", null)));
        assertCreateGagal(r, "harus lebih dari 0");
    }

    @Test
    @DisplayName("createResep: jumlah bahan 0 ditolak")
    void create_JumlahNol() {
        stubKelompokSasaran();
        when(bahanBakuRepository.findById("BHN0001")).thenReturn(Optional.of(bahan));
        CreateResepRequest r = requestValid();
        r.setItems(List.of(item("BHN0001", 0.0)));
        assertCreateGagal(r, "harus lebih dari 0");
    }

    // ==================== createResep: perhitungan gizi dan status ====================

    @Test
    @DisplayName("hitung: target gizi kelompok sasaran semuanya null -> Layak")
    void hitung_SemuaTargetNull_Layak() {
        ks.setTargetKaloriMin(null);
        ks.setTargetKaloriMax(null);
        ks.setTargetProteinMin(null);
        ks.setTargetLemakMax(null);
        ks.setTargetKarbohidratMin(null);
        ks.setTargetKarbohidratMax(null);

        assertEquals("Layak", createDenganBahanDanKs().getStatus());
    }

    @Test
    @DisplayName("hitung: hanya batas atas kalori dan batas bawah karbohidrat diisi -> Layak")
    void hitung_BatasSebagian_Layak() {
        ks.setTargetKaloriMin(null);
        ks.setTargetKaloriMax(500.0);
        ks.setTargetKarbohidratMin(50.0);
        ks.setTargetKarbohidratMax(null);

        assertEquals("Layak", createDenganBahanDanKs().getStatus());
    }

    @Test
    @DisplayName("hitung: kalori melebihi batas atas -> Perlu Revisi")
    void hitung_KaloriMelebihiMax() {
        ks.setTargetKaloriMax(200.0); // kalori per porsi = 240
        assertEquals("Perlu Revisi", createDenganBahanDanKs().getStatus());
    }

    @Test
    @DisplayName("hitung: protein di bawah minimum -> Perlu Revisi")
    void hitung_ProteinDiBawahMin() {
        ks.setTargetProteinMin(30.0); // protein per porsi = 24
        assertEquals("Perlu Revisi", createDenganBahanDanKs().getStatus());
    }

    @Test
    @DisplayName("hitung: lemak melebihi maksimum -> Perlu Revisi")
    void hitung_LemakMelebihiMax() {
        ks.setTargetLemakMax(5.0); // lemak per porsi = 6
        assertEquals("Perlu Revisi", createDenganBahanDanKs().getStatus());
    }

    @Test
    @DisplayName("hitung: karbohidrat melebihi batas atas -> Perlu Revisi")
    void hitung_KarbohidratMelebihiMax() {
        ks.setTargetKarbohidratMax(55.0); // karbohidrat per porsi = 60
        assertEquals("Perlu Revisi", createDenganBahanDanKs().getStatus());
    }

    @Test
    @DisplayName("hitung: karbohidrat di bawah batas bawah -> Perlu Revisi")
    void hitung_KarbohidratDiBawahMin() {
        ks.setTargetKarbohidratMin(70.0); // karbohidrat per porsi = 60
        assertEquals("Perlu Revisi", createDenganBahanDanKs().getStatus());
    }

    @Test
    @DisplayName("hitung: kandungan gizi bahan null dianggap 0 -> Perlu Revisi")
    void hitung_GiziBahanNull_DianggapNol() {
        bahan.setKaloriPerSatuan(null);
        bahan.setProteinPerSatuan(null);
        bahan.setLemakPerSatuan(null);
        bahan.setKarbohidratPerSatuan(null);

        ResepResponse hasil = createDenganBahanDanKs();

        assertEquals("Perlu Revisi", hasil.getStatus());
        assertEquals(0.0, hasil.getKaloriPerPorsi());
        assertEquals(0.0, hasil.getProteinPerPorsi());
    }

    // ==================== updateResep ====================

    private UpdateResepRequest requestUpdate(String namaMenu) {
        return UpdateResepRequest.builder()
                .id("RSP0001").namaMenu(namaMenu).waktuMakan("Sarapan")
                .deskripsi("Deskripsi baru").targetPorsi(10).build();
    }

    @Test
    @DisplayName("updateResep: resep tidak ditemukan -> 404")
    void update_NotFound() {
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP9999")).thenReturn(Optional.empty());
        assertThrows(ResepNotFoundException.class,
                () -> resepService.updateResep("RSP9999", requestUpdate("Apa saja")));
    }

    @Test
    @DisplayName("updateResep: resep Nonaktif tidak dapat diubah")
    void update_ResepNonaktif() {
        resep.setStatus("Nonaktif");
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resep));

        ResepValidationException ex = assertThrows(ResepValidationException.class,
                () -> resepService.updateResep("RSP0001", requestUpdate("Nasi Ayam")));
        assertTrue(ex.getMessage().contains("dinonaktifkan"));
    }

    @Test
    @DisplayName("updateResep: nama baru sudah dipakai -> ditolak")
    void update_NamaBaruDuplikat() {
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resep));
        when(resepRepository.existsByKelompokSasaranIdAndNamaMenuIgnoreCase("KLS01", "Nasi Goreng"))
                .thenReturn(true);

        ResepValidationException ex = assertThrows(ResepValidationException.class,
                () -> resepService.updateResep("RSP0001", requestUpdate("Nasi Goreng")));
        assertTrue(ex.getMessage().contains("Nama menu sudah digunakan"));
        verify(resepRepository, never()).save(any(Resep.class));
    }

    @Test
    @DisplayName("updateResep: nama berganti dan unik -> tersimpan")
    void update_NamaBaruUnik_Berhasil() {
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resep));
        when(resepRepository.save(any(Resep.class))).thenAnswer(i -> i.getArgument(0));

        ResepResponse hasil = resepService.updateResep("RSP0001", requestUpdate("Nasi Goreng"));

        assertEquals("Nasi Goreng", hasil.getNamaMenu());
        verify(resepRepository).existsByKelompokSasaranIdAndNamaMenuIgnoreCase("KLS01", "Nasi Goreng");
    }

    @Test
    @DisplayName("updateResep: nama sama (beda huruf besar/kecil) tidak memeriksa keunikan")
    void update_NamaSamaBedaHuruf_TanpaCekKeunikan() {
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resep));
        when(resepRepository.save(any(Resep.class))).thenAnswer(i -> i.getArgument(0));

        resepService.updateResep("RSP0001", requestUpdate("nasi ayam"));

        verify(resepRepository, never())
                .existsByKelompokSasaranIdAndNamaMenuIgnoreCase(any(), any());
    }

    // ==================== updateResepBahan ====================

    @Test
    @DisplayName("updateResepBahan: resep tidak ditemukan -> 404")
    void updateBahan_NotFound() {
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP9999")).thenReturn(Optional.empty());
        UpdateResepBahanRequest r = UpdateResepBahanRequest.builder()
                .id("RSP9999").items(List.of(item("BHN0001", 10.0))).build();
        assertThrows(ResepNotFoundException.class, () -> resepService.updateResepBahan("RSP9999", r));
    }

    @Test
    @DisplayName("updateResepBahan: resep Nonaktif tidak dapat diubah")
    void updateBahan_ResepNonaktif() {
        resep.setStatus("Nonaktif");
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resep));
        UpdateResepBahanRequest r = UpdateResepBahanRequest.builder()
                .id("RSP0001").items(List.of(item("BHN0001", 10.0))).build();
        assertThrows(ResepValidationException.class, () -> resepService.updateResepBahan("RSP0001", r));
    }

    @Test
    @DisplayName("updateResepBahan: resep dipakai menu Disetujui tidak dapat diubah")
    void updateBahan_DipakaiMenuDisetujui() {
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resep));
        when(menuSiklusRepository.existsByResepIdAndStatus("RSP0001", "Disetujui")).thenReturn(true);
        UpdateResepBahanRequest r = UpdateResepBahanRequest.builder()
                .id("RSP0001").items(List.of(item("BHN0001", 10.0))).build();

        ResepValidationException ex = assertThrows(ResepValidationException.class,
                () -> resepService.updateResepBahan("RSP0001", r));
        assertTrue(ex.getMessage().contains("sudah dipakai pada menu disetujui"));
    }

    @Test
    @DisplayName("updateResepBahan: daftar bahan null ditolak")
    void updateBahan_ItemsNull() {
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resep));
        UpdateResepBahanRequest r = UpdateResepBahanRequest.builder().id("RSP0001").items(null).build();

        ResepValidationException ex = assertThrows(ResepValidationException.class,
                () -> resepService.updateResepBahan("RSP0001", r));
        assertTrue(ex.getMessage().contains("Daftar bahan resep tidak boleh kosong"));
    }

    @Test
    @DisplayName("updateResepBahan: daftar bahan kosong ditolak")
    void updateBahan_ItemsKosong() {
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resep));
        UpdateResepBahanRequest r = UpdateResepBahanRequest.builder()
                .id("RSP0001").items(new ArrayList<>()).build();

        assertThrows(ResepValidationException.class, () -> resepService.updateResepBahan("RSP0001", r));
    }

    // ==================== softDeleteResep ====================

    @Test
    @DisplayName("softDeleteResep: resep tidak ditemukan -> 404")
    void softDelete_NotFound() {
        when(resepRepository.findById("RSP9999")).thenReturn(Optional.empty());
        assertThrows(ResepNotFoundException.class, () -> resepService.softDeleteResep("RSP9999"));
    }

    @Test
    @DisplayName("softDeleteResep: resep dengan deletedAt terisi dianggap sudah Nonaktif")
    void softDelete_DeletedAtTerisi() {
        resep.setDeletedAt(LocalDateTime.now()); // status masih "Layak"
        when(resepRepository.findById("RSP0001")).thenReturn(Optional.of(resep));

        ResepValidationException ex = assertThrows(ResepValidationException.class,
                () -> resepService.softDeleteResep("RSP0001"));
        assertTrue(ex.getMessage().contains("sudah berstatus Nonaktif"));
    }

    @Test
    @DisplayName("softDeleteResep: resep dipakai menu Disetujui tidak dapat dinonaktifkan")
    void softDelete_DipakaiMenuDisetujui() {
        when(resepRepository.findById("RSP0001")).thenReturn(Optional.of(resep));
        when(menuSiklusRepository.existsByResepIdAndStatus("RSP0001", "Disetujui")).thenReturn(true);

        ResepValidationException ex = assertThrows(ResepValidationException.class,
                () -> resepService.softDeleteResep("RSP0001"));
        assertTrue(ex.getMessage().contains("sudah dipakai pada menu disetujui"));
        verify(resepRepository, never()).save(any(Resep.class));
    }
}