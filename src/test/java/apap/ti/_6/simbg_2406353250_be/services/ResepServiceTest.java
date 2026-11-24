package apap.ti._6.simbg_2406353250_be.services;

import apap.ti._6.simbg_2406353250_be.security.CurrentUser;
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
import apap.ti._6.simbg_2406353250_be.services.resep.ResepServiceImpl;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResepServiceTest {

    @Mock
    private ResepRepository resepRepository;

    @Mock
    private KelompokSasaranRepository kelompokSasaranRepository;

    @Mock
    private BahanBakuRepository bahanBakuRepository;

    @Mock
    private MenuSiklusRepository menuSiklusRepository;

    @Mock
    private IdGeneratorService idGeneratorService;

    @Mock
    private CurrentUser currentUser;

    @InjectMocks
    private ResepServiceImpl resepService;

    private KelompokSasaran kelompokSasaranSample;
    private BahanBaku bahanBakuSample;
    private Resep resepSample;

    @BeforeEach
    void setUp() {
        // Pengguna uji: ADMIN (akses semua dapur) yang memilih dapur DPR0001
        lenient().when(currentUser.isGlobal()).thenReturn(true);
        lenient().when(currentUser.canAccess(any())).thenReturn(true);
        lenient().when(currentUser.resolveDapurId(any())).thenReturn("DPR0001");
        lenient().when(currentUser.id()).thenReturn("USR0001");
        kelompokSasaranSample = KelompokSasaran.builder()
                .id("KLS01")
                .nama("PAUD/TK")
                .targetKaloriMin(100.0)
                .targetKaloriMax(500.0)
                .targetProteinMin(10.0)
                .targetLemakMax(20.0)
                .targetKarbohidratMin(50.0)
                .targetKarbohidratMax(100.0)
                .build();

        bahanBakuSample = BahanBaku.builder()
                .id("BHN0001")
                .nama("Daging Ayam")
                .satuan("GRAM")
                .hargaPerSatuan(100.0)
                .kaloriPerSatuan(2.0)
                .proteinPerSatuan(0.2)
                .lemakPerSatuan(0.05)
                .karbohidratPerSatuan(0.5)
                .status("Tersedia")
                .dapurId("DPR0001")
                .build();

        resepSample = Resep.builder()
            .id("RSP0001")
            .kelompokSasaran(kelompokSasaranSample)
            .namaMenu("Nasi Ayam")
            .waktuMakan("Sarapan")
            .deskripsi("Resep sarapan sehat")
            .targetPorsi(10)
            .status("Layak")
            .dapurId("DPR0001")
            .listOfResepBahan(new ArrayList<>())
            .build();

        // Set field turunan dari BaseEntity secara manual jika diperlukan
        resepSample.setCreatedAt(LocalDateTime.now());
        resepSample.setUpdatedAt(LocalDateTime.now());
    }

    // ==================== READ TESTS ====================

    @Test
    @DisplayName("GIVEN data resep ada WHEN getAllResep THEN kembalikan daftar ResepResponse terurut")
    void getAllResep_Success() {
        when(resepRepository.findByDeletedAtIsNull()).thenReturn(List.of(resepSample));

        List<ResepResponse> result = resepService.getAllResep();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("RSP0001", result.get(0).getId());
        verify(resepRepository, times(1)).findByDeletedAtIsNull();
    }

    @Test
    @DisplayName("GIVEN data resep ada WHEN getAllResepEntity THEN kembalikan daftar entitas Resep")
    void getAllResepEntity_Success() {
        when(resepRepository.findByDeletedAtIsNull()).thenReturn(List.of(resepSample));

        List<Resep> result = resepService.getAllResepEntity();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(resepRepository, times(1)).findByDeletedAtIsNull();
    }

    @Test
    @DisplayName("GIVEN ID valid WHEN getResepById THEN kembalikan ResepResponse")
    void getResepById_Success() {
        when(resepRepository.findById("RSP0001")).thenReturn(Optional.of(resepSample));

        ResepResponse result = resepService.getResepById("RSP0001");

        assertNotNull(result);
        assertEquals("RSP0001", result.getId());
        verify(resepRepository, times(1)).findById("RSP0001");
    }

    @Test
    @DisplayName("GIVEN ID tidak ada WHEN getResepById THEN lempar ResepNotFoundException 404")
    void getResepById_NotFound_ThrowsException() {
        when(resepRepository.findById("RSP9999")).thenReturn(Optional.empty());

        ResepNotFoundException exception = assertThrows(ResepNotFoundException.class, () -> {
            resepService.getResepById("RSP9999");
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(resepRepository, times(1)).findById("RSP9999");
    }

    // ==================== CREATE TESTS ====================

    @Test
    @DisplayName("GIVEN request valid WHEN createResep THEN simpan resep dan hitung status Layak")
    void createResep_Success_StatusLayak() {
        CreateResepBahanRequest itemReq = new CreateResepBahanRequest();
        itemReq.setBahanId("BHN0001");
        itemReq.setJumlah(1200.0); 

        CreateResepRequest request = new CreateResepRequest();
        request.setKelompokSasaranId("KLS01");
        request.setNamaMenu("Nasi Ayam");
        request.setWaktuMakan("Sarapan");
        request.setDeskripsi("Menu sehat");
        request.setTargetPorsi(10);
        request.setItems(List.of(itemReq));

        when(kelompokSasaranRepository.findById("KLS01")).thenReturn(Optional.of(kelompokSasaranSample));
        when(resepRepository.existsByKelompokSasaranIdAndNamaMenuIgnoreCase("KLS01", "Nasi Ayam")).thenReturn(false);
        when(idGeneratorService.generateResepId()).thenReturn("RSP0001");
        when(idGeneratorService.generateResepBahanId()).thenReturn("RSB0001");
        when(bahanBakuRepository.findById("BHN0001")).thenReturn(Optional.of(bahanBakuSample));
        when(resepRepository.save(any(Resep.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResepResponse result = resepService.createResep(request);

        assertNotNull(result);
        assertEquals("RSP0001", result.getId());
        assertEquals("Layak", result.getStatus());
        verify(resepRepository, times(1)).save(any(Resep.class));
    }

    @Test
    @DisplayName("GIVEN kandungan gizi kurang dari target min WHEN createResep THEN set status Perlu Revisi")
    void createResep_StatusPerluRevisi_GiziKurang() {
        CreateResepBahanRequest itemReq = new CreateResepBahanRequest();
        itemReq.setBahanId("BHN0001");
        // Jumlah 100.0 -> Karbohidrat per porsi = (100 * 0.5) / 10 = 5.0 (< target min karbohidrat 50.0)
        itemReq.setJumlah(100.0); 

        CreateResepRequest request = new CreateResepRequest();
        request.setKelompokSasaranId("KLS01");
        request.setNamaMenu("Nasi Ayam Ringan");
        request.setWaktuMakan("Sarapan");
        request.setDeskripsi("Menu porsi kecil");
        request.setTargetPorsi(10);
        request.setItems(List.of(itemReq));

        when(kelompokSasaranRepository.findById("KLS01")).thenReturn(Optional.of(kelompokSasaranSample));
        when(resepRepository.existsByKelompokSasaranIdAndNamaMenuIgnoreCase("KLS01", "Nasi Ayam Ringan")).thenReturn(false);
        when(idGeneratorService.generateResepId()).thenReturn("RSP0003");
        when(idGeneratorService.generateResepBahanId()).thenReturn("RSB0003");
        when(bahanBakuRepository.findById("BHN0001")).thenReturn(Optional.of(bahanBakuSample));
        when(resepRepository.save(any(Resep.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResepResponse result = resepService.createResep(request);

        assertNotNull(result);
        assertEquals("RSP0003", result.getId());
        assertEquals("Perlu Revisi", result.getStatus());
        verify(resepRepository, times(1)).save(any(Resep.class));
    }

    @Test
    @DisplayName("GIVEN biaya per porsi > 13000 WHEN createResep THEN set status Tidak Layak")
    void createResep_StatusTidakLayak_MelewatiPagu() {
        BahanBaku bahanMahal = BahanBaku.builder()
                .id("BHN0002")
                .nama("Daging Wagyu")
                .hargaPerSatuan(1000.0)
                .status("Tersedia")
                .dapurId("DPR0001")
                .build();

        CreateResepBahanRequest itemReq = new CreateResepBahanRequest();
        itemReq.setBahanId("BHN0002");
        itemReq.setJumlah(200.0); // Total biaya = 200 * 1000 = 200,000 / 10 porsi = 20,000 (> 13,000)

        CreateResepRequest request = new CreateResepRequest();
        request.setKelompokSasaranId("KLS01");
        request.setNamaMenu("Wagyu Steak");
        request.setWaktuMakan("Makan Siang");
        request.setDeskripsi("Menu mewah");
        request.setTargetPorsi(10);
        request.setItems(List.of(itemReq));

        when(kelompokSasaranRepository.findById("KLS01")).thenReturn(Optional.of(kelompokSasaranSample));
        when(resepRepository.existsByKelompokSasaranIdAndNamaMenuIgnoreCase("KLS01", "Wagyu Steak")).thenReturn(false);
        when(idGeneratorService.generateResepId()).thenReturn("RSP0002");
        when(idGeneratorService.generateResepBahanId()).thenReturn("RSB0002");
        when(bahanBakuRepository.findById("BHN0002")).thenReturn(Optional.of(bahanMahal));
        when(resepRepository.save(any(Resep.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResepResponse result = resepService.createResep(request);

        assertNotNull(result);
        assertEquals("Tidak Layak", result.getStatus());
    }

    @Test
    @DisplayName("GIVEN kelompok sasaran tidak ada WHEN createResep THEN lempar ResepValidationException")
    void createResep_KelompokSasaranNotFound_ThrowsException() {
        CreateResepRequest request = new CreateResepRequest();
        request.setKelompokSasaranId("KLS99");

        when(kelompokSasaranRepository.findById("KLS99")).thenReturn(Optional.empty());

        assertThrows(ResepValidationException.class, () -> resepService.createResep(request));
    }

    @Test
    @DisplayName("GIVEN bahan baku duplikat WHEN createResep THEN lempar ResepValidationException")
    void createResep_DuplicateBahan_ThrowsException() {
        CreateResepBahanRequest item1 = new CreateResepBahanRequest();
        item1.setBahanId("BHN0001");
        item1.setJumlah(10.0);

        CreateResepBahanRequest item2 = new CreateResepBahanRequest();
        item2.setBahanId("BHN0001");
        item2.setJumlah(20.0);

        CreateResepRequest request = new CreateResepRequest();
        request.setKelompokSasaranId("KLS01");
        request.setNamaMenu("Nasi Ayam");
        request.setWaktuMakan("Sarapan");
        request.setDeskripsi("Deskripsi");
        request.setTargetPorsi(10);
        request.setItems(List.of(item1, item2));

        when(kelompokSasaranRepository.findById("KLS01")).thenReturn(Optional.of(kelompokSasaranSample));

        assertThrows(ResepValidationException.class, () -> resepService.createResep(request));
    }

    // ==================== UPDATE TESTS ====================

    @Test
    @DisplayName("GIVEN request update valid WHEN updateResep THEN perbarui data resep")
    void updateResep_Success() {
        UpdateResepRequest request = new UpdateResepRequest();
        request.setNamaMenu("Nasi Ayam Goreng");
        request.setWaktuMakan("Makan Siang");
        request.setDeskripsi("Resep baru");
        request.setTargetPorsi(12);

        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resepSample));
        when(menuSiklusRepository.existsByResepIdAndStatus("RSP0001", "Disetujui")).thenReturn(false);
        when(resepRepository.existsByKelompokSasaranIdAndNamaMenuIgnoreCase("KLS01", "Nasi Ayam Goreng")).thenReturn(false);
        when(resepRepository.save(any(Resep.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResepResponse result = resepService.updateResep("RSP0001", request);

        assertNotNull(result);
        assertEquals("Nasi Ayam Goreng", result.getNamaMenu());
        assertEquals("Makan Siang", result.getWaktuMakan());
    }

    @Test
    @DisplayName("GIVEN resep sudah dipakai menu Disetujui WHEN updateResep THEN lempar ResepValidationException")
    void updateResep_UsedInApprovedMenu_ThrowsException() {
        UpdateResepRequest request = new UpdateResepRequest();

        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resepSample));
        when(menuSiklusRepository.existsByResepIdAndStatus("RSP0001", "Disetujui")).thenReturn(true);

        assertThrows(ResepValidationException.class, () -> resepService.updateResep("RSP0001", request));
    }

    @Test
    @DisplayName("GIVEN update bahan valid WHEN updateResepBahan THEN perbarui daftar bahan")
    void updateResepBahan_Success() {
        CreateResepBahanRequest itemReq = new CreateResepBahanRequest();
        itemReq.setBahanId("BHN0001");
        itemReq.setJumlah(50.0);

        UpdateResepBahanRequest request = new UpdateResepBahanRequest();
        request.setItems(List.of(itemReq));

        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resepSample));
        when(menuSiklusRepository.existsByResepIdAndStatus("RSP0001", "Disetujui")).thenReturn(false);
        when(bahanBakuRepository.findById("BHN0001")).thenReturn(Optional.of(bahanBakuSample));
        when(idGeneratorService.generateResepBahanId()).thenReturn("RSB0001");
        when(resepRepository.save(any(Resep.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ResepResponse result = resepService.updateResepBahan("RSP0001", request);

        assertNotNull(result);
        verify(resepRepository, times(1)).save(any(Resep.class));
    }

    // ==================== SOFT DELETE TESTS ====================

    @Test
    @DisplayName("GIVEN resep aktif WHEN softDeleteResep THEN ubah status ke Nonaktif dan set deletedAt")
    void softDeleteResep_Success() {
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resepSample));
        when(menuSiklusRepository.existsByResepIdAndStatus("RSP0001", "Disetujui")).thenReturn(false);

        resepService.softDeleteResep("RSP0001");

        assertEquals("Nonaktif", resepSample.getStatus());
        assertNotNull(resepSample.getDeletedAt());
        verify(resepRepository, times(1)).save(resepSample);
    }

    @Test
    @DisplayName("GIVEN resep sudah Nonaktif WHEN softDeleteResep THEN lempar ResepValidationException")
    void softDeleteResep_AlreadyNonaktif_ThrowsException() {
        resepSample.setStatus("Nonaktif");
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resepSample));

        assertThrows(ResepValidationException.class, () -> resepService.softDeleteResep("RSP0001"));
    }
}