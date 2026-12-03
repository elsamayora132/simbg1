package apap.ti._6.simbg_2406353250_be.services;

import apap.ti._6.simbg_2406353250_be.clients.PemetaanSekolahClient;
import apap.ti._6.simbg_2406353250_be.clients.SekolahClient;
import apap.ti._6.simbg_2406353250_be.clients.StokClient;
import apap.ti._6.simbg_2406353250_be.security.CurrentUser;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.CreateMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.ReviewMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.MenuSiklusResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.StatistikMenuResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.exceptions.menusiklus.MenuSiklusNotFoundException;
import apap.ti._6.simbg_2406353250_be.models.KelompokSasaran;
import apap.ti._6.simbg_2406353250_be.models.MenuSiklus;
import apap.ti._6.simbg_2406353250_be.models.Resep;
import apap.ti._6.simbg_2406353250_be.repo.KelompokSasaranRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepRepository;
import apap.ti._6.simbg_2406353250_be.services.menusiklus.MenuSiklusServiceImpl;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MenuSiklusServiceTest {

    @Mock
    private MenuSiklusRepository menuSiklusRepository;

    @Mock
    private KelompokSasaranRepository kelompokSasaranRepository;

    @Mock
    private ResepRepository resepRepository;

    @Mock
    private IdGeneratorService idGeneratorService;

    @Mock
    private CurrentUser currentUser;

    @Mock
    private SekolahClient sekolahClient;

    @Mock
    private PemetaanSekolahClient pemetaanClient;

    @Mock
    private StokClient stokClient;

    @InjectMocks
    private MenuSiklusServiceImpl menuSiklusService;

    private KelompokSasaran kelompokSasaranSample;
    private Resep resepSample;
    private MenuSiklus menuSiklusSample;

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
                .build();

        resepSample = Resep.builder()
                .id("RSP0001")
                .kelompokSasaran(kelompokSasaranSample)
                .namaMenu("Nasi Ayam")
                .waktuMakan("Sarapan")
                .status("Layak")
                .biayaPerPorsi(10000.0)
                .kaloriPerPorsi(300.0)
                .proteinPerPorsi(15.0)
                .lemakPerPorsi(8.0)
                .karbohidratPerPorsi(40.0)
                .dapurId("DPR0001")
                .listOfResepBahan(new ArrayList<>())
                .build();

        menuSiklusSample = MenuSiklus.builder()
                .id("MNS0001")
                .kelompokSasaran(kelompokSasaranSample)
                .resep(resepSample)
                .tanggal(LocalDate.now().plusDays(1))
                .targetPenerima(100)
                .status("Draft")
                .dapurId("DPR0001")
                .build();
    }

    // ==================== READ TESTS ====================

    @Test
    @DisplayName("GIVEN data menu siklus ada WHEN getAllMenuSiklus THEN kembalikan daftar response terurut")
    void getAllMenuSiklus_Success() {
        when(menuSiklusRepository.findByDeletedAtIsNull()).thenReturn(List.of(menuSiklusSample));

        List<MenuSiklusResponse> result = menuSiklusService.getAllMenuSiklus();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("MNS0001", result.get(0).getId());
        verify(menuSiklusRepository, times(1)).findByDeletedAtIsNull();
    }

    @Test
    @DisplayName("GIVEN data menu siklus ada WHEN getAllMenuSiklusEntity THEN kembalikan daftar entitas")
    void getAllMenuSiklusEntity_Success() {
        when(menuSiklusRepository.findByDeletedAtIsNull()).thenReturn(List.of(menuSiklusSample));

        List<MenuSiklus> result = menuSiklusService.getAllMenuSiklusEntity();

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(menuSiklusRepository, times(1)).findByDeletedAtIsNull();
    }

    @Test
    @DisplayName("GIVEN ID valid WHEN getMenuSiklusById THEN kembalikan detail response")
    void getMenuSiklusById_Success() {
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menuSiklusSample));

        MenuSiklusResponse result = menuSiklusService.getMenuSiklusById("MNS0001");

        assertNotNull(result);
        assertEquals("MNS0001", result.getId());
        verify(menuSiklusRepository, times(1)).findById("MNS0001");
    }

    @Test
    @DisplayName("GIVEN ID tidak ada WHEN getMenuSiklusById THEN lempar MenuSiklusNotFoundException 404")
    void getMenuSiklusById_NotFound_ThrowsException() {
        when(menuSiklusRepository.findById("MNS9999")).thenReturn(Optional.empty());

        MenuSiklusNotFoundException exception = assertThrows(MenuSiklusNotFoundException.class, () -> {
            menuSiklusService.getMenuSiklusById("MNS9999");
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(menuSiklusRepository, times(1)).findById("MNS9999");
    }

    // ==================== CREATE TESTS ====================

    @Test
    @DisplayName("GIVEN request valid WHEN createMenuSiklus THEN buat menu baru dengan status Draft")
    void createMenuSiklus_Success() {
        CreateMenuSiklusRequest request = CreateMenuSiklusRequest.builder()
                .kelompokSasaranId("KLS01")
                .resepId("RSP0001")
                .tanggal(LocalDate.now().plusDays(2))
                .targetPenerima(50)
                .build();

        when(kelompokSasaranRepository.findById("KLS01")).thenReturn(Optional.of(kelompokSasaranSample));
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resepSample));
        when(menuSiklusRepository.existsByKelompokSasaranIdAndTanggalAndStatusNot(
                eq("KLS01"), any(LocalDate.class), eq("Dibatalkan"))).thenReturn(false);
        when(menuSiklusRepository.existsByKelompokSasaranIdAndResepIdAndTanggalBetweenAndStatusNot(
                eq("KLS01"), eq("RSP0001"), any(LocalDate.class), any(LocalDate.class), eq("Dibatalkan"))).thenReturn(false);
        when(idGeneratorService.generateMenuSiklusId()).thenReturn("MNS0001");
        when(menuSiklusRepository.save(any(MenuSiklus.class))).thenAnswer(i -> i.getArgument(0));

        MenuSiklusResponse result = menuSiklusService.createMenuSiklus(request);

        assertNotNull(result);
        assertEquals("MNS0001", result.getId());
        assertEquals("Draft", result.getStatus());
        verify(menuSiklusRepository, times(1)).save(any(MenuSiklus.class));
    }

    @Test
    @DisplayName("GIVEN resep bukan milik kelompok sasaran WHEN createMenuSiklus THEN lempar ApiException 400")
    void createMenuSiklus_ResepMismatchedKelompok_ThrowsException() {
        KelompokSasaran ksBeda = KelompokSasaran.builder().id("KLS02").build();
        Resep resepBeda = Resep.builder().id("RSP0002").kelompokSasaran(ksBeda).status("Layak").build();

        CreateMenuSiklusRequest request = CreateMenuSiklusRequest.builder()
                .kelompokSasaranId("KLS01")
                .resepId("RSP0002")
                .tanggal(LocalDate.now().plusDays(1))
                .targetPenerima(10)
                .build();

        when(kelompokSasaranRepository.findById("KLS01")).thenReturn(Optional.of(kelompokSasaranSample));
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0002")).thenReturn(Optional.of(resepBeda));

        ApiException exception = assertThrows(ApiException.class, () -> menuSiklusService.createMenuSiklus(request));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    @DisplayName("GIVEN resep belum Layak WHEN createMenuSiklus THEN lempar ApiException 400")
    void createMenuSiklus_ResepNotLayak_ThrowsException() {
        resepSample.setStatus("Perlu Revisi");

        CreateMenuSiklusRequest request = CreateMenuSiklusRequest.builder()
                .kelompokSasaranId("KLS01")
                .resepId("RSP0001")
                .tanggal(LocalDate.now().plusDays(1))
                .targetPenerima(10)
                .build();

        when(kelompokSasaranRepository.findById("KLS01")).thenReturn(Optional.of(kelompokSasaranSample));
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resepSample));

        ApiException exception = assertThrows(ApiException.class, () -> menuSiklusService.createMenuSiklus(request));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    @DisplayName("GIVEN tanggal di masa lalu WHEN createMenuSiklus THEN lempar ApiException 400")
    void createMenuSiklus_DateInPast_ThrowsException() {
        CreateMenuSiklusRequest request = CreateMenuSiklusRequest.builder()
                .kelompokSasaranId("KLS01")
                .resepId("RSP0001")
                .tanggal(LocalDate.now().minusDays(1))
                .targetPenerima(10)
                .build();

        when(kelompokSasaranRepository.findById("KLS01")).thenReturn(Optional.of(kelompokSasaranSample));
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resepSample));

        ApiException exception = assertThrows(ApiException.class, () -> menuSiklusService.createMenuSiklus(request));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    // ==================== AJUKAN & REVIEW TESTS ====================

    @Test
    @DisplayName("GIVEN status Draft WHEN ajukanMenuSiklus THEN ubah status ke Review")
    void ajukanMenuSiklus_Success() {
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menuSiklusSample));
        when(menuSiklusRepository.save(any(MenuSiklus.class))).thenAnswer(i -> i.getArgument(0));

        MenuSiklusResponse result = menuSiklusService.ajukanMenuSiklus("MNS0001");

        assertNotNull(result);
        assertEquals("Review", result.getStatus());
    }

    @Test
    @DisplayName("GIVEN status bukan Draft WHEN ajukanMenuSiklus THEN lempar ApiException 400")
    void ajukanMenuSiklus_NotDraft_ThrowsException() {
        menuSiklusSample.setStatus("Disetujui");
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menuSiklusSample));

        ApiException exception = assertThrows(ApiException.class, () -> menuSiklusService.ajukanMenuSiklus("MNS0001"));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    @DisplayName("GIVEN status Review dan keputusan Setujui WHEN reviewMenuSiklus THEN ubah status ke Disetujui")
    void reviewMenuSiklus_Setujui_Success() {
        menuSiklusSample.setStatus("Review");
        ReviewMenuSiklusRequest request = ReviewMenuSiklusRequest.builder().keputusan("Setujui").build();

        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menuSiklusSample));
        when(menuSiklusRepository.save(any(MenuSiklus.class))).thenAnswer(i -> i.getArgument(0));

        MenuSiklusResponse result = menuSiklusService.reviewMenuSiklus("MNS0001", request);

        assertEquals("Disetujui", result.getStatus());
    }

    @Test
    @DisplayName("GIVEN status Review dan keputusan Tolak WHEN reviewMenuSiklus THEN ubah status ke Ditolak")
    void reviewMenuSiklus_Tolak_Success() {
        menuSiklusSample.setStatus("Review");
        ReviewMenuSiklusRequest request = ReviewMenuSiklusRequest.builder().keputusan("Tolak").build();

        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menuSiklusSample));
        when(menuSiklusRepository.save(any(MenuSiklus.class))).thenAnswer(i -> i.getArgument(0));

        MenuSiklusResponse result = menuSiklusService.reviewMenuSiklus("MNS0001", request);

        assertEquals("Ditolak", result.getStatus());
    }

    // ==================== SOFT DELETE TESTS ====================

    @Test
    @DisplayName("GIVEN status Draft/Review WHEN softDeleteMenuSiklus THEN set status Dibatalkan dan deletedAt")
    void softDeleteMenuSiklus_Success() {
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menuSiklusSample));

        menuSiklusService.softDeleteMenuSiklus("MNS0001");

        assertEquals("Dibatalkan", menuSiklusSample.getStatus());
        assertNotNull(menuSiklusSample.getDeletedAt());
        verify(menuSiklusRepository, times(1)).save(menuSiklusSample);
    }

    @Test
    @DisplayName("GIVEN menu sudah pernah dibatalkan WHEN softDeleteMenuSiklus THEN lempar ApiException 400")
    void softDeleteMenuSiklus_AlreadyDeleted_ThrowsException() {
        menuSiklusSample.setStatus("Dibatalkan");
        menuSiklusSample.setDeletedAt(LocalDateTime.now());
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menuSiklusSample));

        ApiException exception = assertThrows(ApiException.class, () -> menuSiklusService.softDeleteMenuSiklus("MNS0001"));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    @Test
    @DisplayName("GIVEN status sudah Disetujui WHEN softDeleteMenuSiklus THEN lempar ApiException 400")
    void softDeleteMenuSiklus_AlreadyDisetujui_ThrowsException() {
        menuSiklusSample.setStatus("Disetujui");
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menuSiklusSample));

        ApiException exception = assertThrows(ApiException.class, () -> menuSiklusService.softDeleteMenuSiklus("MNS0001"));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }

    // ==================== STATISTIK TESTS ====================

    @Test
    @DisplayName("GIVEN period bulanan dan tahun valid WHEN getStatistik THEN hitung 12 bulan statistik")
    void getStatistik_Bulanan_Success() {
        menuSiklusSample.setStatus("Disetujui");
        menuSiklusSample.setTanggal(LocalDate.of(2026, 1, 15));

        when(menuSiklusRepository.findByDeletedAtIsNull()).thenReturn(List.of(menuSiklusSample));

        List<StatistikMenuResponse> result = menuSiklusService.getStatistik("bulanan", "2026");

        assertNotNull(result);
        assertEquals(12, result.size());
        assertEquals("Januari", result.get(0).getLabel());
        assertEquals(1, result.get(0).getJumlahMenu());
        assertEquals(10000.0, result.get(0).getRataRataBiayaPerPorsi());
    }

    @Test
    @DisplayName("GIVEN period kuartalan dan tahun valid WHEN getStatistik THEN hitung 4 kuartal statistik")
    void getStatistik_Kuartalan_Success() {
        menuSiklusSample.setStatus("Disetujui");
        menuSiklusSample.setTanggal(LocalDate.of(2026, 4, 10));

        when(menuSiklusRepository.findByDeletedAtIsNull()).thenReturn(List.of(menuSiklusSample));

        List<StatistikMenuResponse> result = menuSiklusService.getStatistik("kuartalan", "2026");

        assertNotNull(result);
        assertEquals(4, result.size());
        assertEquals("Kuartal 2", result.get(1).getLabel());
        assertEquals(1, result.get(1).getJumlahMenu());
    }

    @Test
    @DisplayName("GIVEN period tidak valid WHEN getStatistik THEN lempar ApiException 400")
    void getStatistik_InvalidPeriod_ThrowsException() {
        ApiException exception = assertThrows(ApiException.class, () -> menuSiklusService.getStatistik("tahunan", "2026"));
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatus());
    }
}