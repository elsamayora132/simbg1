package apap.ti._6.simbg_2406353250_be.services;

import apap.ti._6.simbg_2406353250_be.dto.responses.internal.BahanBakuInternalResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.KebutuhanBahanResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.MenuSiklusInternalResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.NamaMenuResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.exceptions.menusiklus.MenuSiklusNotFoundException;
import apap.ti._6.simbg_2406353250_be.models.BahanBaku;
import apap.ti._6.simbg_2406353250_be.models.KelompokSasaran;
import apap.ti._6.simbg_2406353250_be.models.MenuSiklus;
import apap.ti._6.simbg_2406353250_be.models.Resep;
import apap.ti._6.simbg_2406353250_be.models.ResepBahan;
import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import apap.ti._6.simbg_2406353250_be.services.internal.InternalService;
import apap.ti._6.simbg_2406353250_be.services.internal.InternalServiceImpl;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InternalServiceTest {

    @Mock
    private MenuSiklusRepository menuSiklusRepository;

    @Mock
    private BahanBakuRepository bahanBakuRepository;

    @InjectMocks
    private InternalServiceImpl internalService;

    private BahanBaku bahan;
    private Resep resep;
    private MenuSiklus menu;

    @BeforeEach
    void setUp() {
        bahan = BahanBaku.builder()
                .id("BHN0001").nama("Daging Ayam").kategori("Protein Hewani").satuan("GRAM")
                .hargaPerSatuan(100.0).kaloriPerSatuan(2.0).proteinPerSatuan(0.2)
                .lemakPerSatuan(0.05).karbohidratPerSatuan(0.5)
                .status("Tersedia").dapurId("DPR0001")
                .build();
        bahan.setUpdatedAt(LocalDateTime.of(2026, 9, 19, 18, 0, 0));

        KelompokSasaran ks = KelompokSasaran.builder().id("KLS01").nama("PAUD/TK").build();
        resep = Resep.builder()
                .id("RSP0001").kelompokSasaran(ks).namaMenu("Nasi Ayam")
                .targetPorsi(10).status("Layak").dapurId("DPR0001")
                .listOfResepBahan(new ArrayList<>())
                .build();
        resep.getListOfResepBahan().add(ResepBahan.builder()
                .id("RSB0001").resep(resep).bahan(bahan).jumlah(50.0).build());

        menu = MenuSiklus.builder()
                .id("MNS0001").kelompokSasaran(ks).resep(resep)
                .tanggal(LocalDate.of(2026, 10, 1)).targetPenerima(100)
                .status("Disetujui").dapurId("DPR0001").sekolahId("SKL0001")
                .build();
    }

    // ---------- PBI-BE-MBG1-25 ----------

    @Test
    @DisplayName("GIVEN menu ada WHEN getNamaMenu THEN id dan nama menu dari resep")
    void getNamaMenu_Success() {
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));

        NamaMenuResponse result = internalService.getNamaMenu("MNS0001");

        assertEquals("MNS0001", result.id());
        assertEquals("Nasi Ayam", result.namaMenu());
    }

    @Test
    @DisplayName("GIVEN menu tidak ada WHEN getNamaMenu THEN 404")
    void getNamaMenu_NotFound() {
        when(menuSiklusRepository.findById("MNS9999")).thenReturn(Optional.empty());

        MenuSiklusNotFoundException ex = assertThrows(MenuSiklusNotFoundException.class,
                () -> internalService.getNamaMenu("MNS9999"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    // ---------- PBI-BE-MBG1-27 ----------

    @Test
    @DisplayName("GIVEN tanpa updatedSince WHEN getDaftarBahanBaku THEN hanya yang belum dinonaktifkan")
    void getDaftarBahanBaku_TanpaUpdatedSince() {
        when(bahanBakuRepository.findByDeletedAtIsNullOrderByIdAsc()).thenReturn(List.of(bahan));

        List<BahanBakuInternalResponse> result = internalService.getDaftarBahanBaku(null);

        assertEquals(1, result.size());
        BahanBakuInternalResponse r = result.get(0);
        assertEquals("BHN0001", r.id());
        assertEquals("DPR0001", r.dapurId());
        assertEquals("Tersedia", r.status());
        assertNotNull(r.updatedAt());
        assertEquals(18, r.updatedAt().getHour());
        assertEquals(7 * 3600, r.updatedAt().getOffset().getTotalSeconds());
        verify(bahanBakuRepository, never()).findByUpdatedAtAfterOrderByIdAsc(any());
    }

    @Test
    @DisplayName("GIVEN updatedSince kosong WHEN getDaftarBahanBaku THEN diperlakukan seperti tanpa parameter")
    void getDaftarBahanBaku_UpdatedSinceBlank() {
        when(bahanBakuRepository.findByDeletedAtIsNullOrderByIdAsc()).thenReturn(List.of());

        assertTrue(internalService.getDaftarBahanBaku("  ").isEmpty());
    }

    @Test
    @DisplayName("GIVEN updatedSince beroffset WHEN getDaftarBahanBaku THEN dikonversi ke WIB")
    void getDaftarBahanBaku_UpdatedSinceDenganOffset() {
        when(bahanBakuRepository.findByUpdatedAtAfterOrderByIdAsc(LocalDateTime.of(2026, 9, 19, 18, 0, 0)))
                .thenReturn(List.of(bahan));

        List<BahanBakuInternalResponse> result = internalService.getDaftarBahanBaku("2026-09-19T18:00:00+07:00");

        assertEquals(1, result.size());
    }

    @Test
    @DisplayName("GIVEN '+' terbaca spasi di query string WHEN getDaftarBahanBaku THEN tetap diparse")
    void getDaftarBahanBaku_UpdatedSinceSpasiMenggantikanPlus() {
        when(bahanBakuRepository.findByUpdatedAtAfterOrderByIdAsc(LocalDateTime.of(2026, 9, 19, 18, 0, 0)))
                .thenReturn(List.of());

        assertTrue(internalService.getDaftarBahanBaku("2026-09-19T18:00:00 07:00").isEmpty());
    }

    @Test
    @DisplayName("GIVEN updatedSince tanpa offset WHEN getDaftarBahanBaku THEN dianggap WIB")
    void getDaftarBahanBaku_UpdatedSinceTanpaOffset() {
        when(bahanBakuRepository.findByUpdatedAtAfterOrderByIdAsc(LocalDateTime.of(2026, 9, 19, 18, 0, 0)))
                .thenReturn(List.of());

        assertTrue(internalService.getDaftarBahanBaku("2026-09-19T18:00:00").isEmpty());
    }

    @Test
    @DisplayName("GIVEN updatedSince tidak valid WHEN getDaftarBahanBaku THEN 400")
    void getDaftarBahanBaku_UpdatedSinceInvalid() {
        ApiException ex = assertThrows(ApiException.class, () -> internalService.getDaftarBahanBaku("kemarin"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    @DisplayName("GIVEN bahan tanpa updatedAt WHEN getDaftarBahanBaku THEN updatedAt null")
    void getDaftarBahanBaku_UpdatedAtNull() {
        bahan.setUpdatedAt(null);
        when(bahanBakuRepository.findByDeletedAtIsNullOrderByIdAsc()).thenReturn(List.of(bahan));

        assertNull(internalService.getDaftarBahanBaku(null).get(0).updatedAt());
    }

    // ---------- PBI-BE-MBG1-28 ----------

    @Test
    @DisplayName("GIVEN menu cocok WHEN getDaftarMenuSiklus THEN dipetakan ke respons internal")
    void getDaftarMenuSiklus_Success() {
        when(menuSiklusRepository.findBySekolahIdAndTanggalAndStatusIgnoreCaseAndDeletedAtIsNull(
                "SKL0001", LocalDate.of(2026, 10, 1), "disetujui")).thenReturn(List.of(menu));

        List<MenuSiklusInternalResponse> result =
                internalService.getDaftarMenuSiklus("SKL0001", LocalDate.of(2026, 10, 1), "disetujui");

        assertEquals(1, result.size());
        assertEquals("MNS0001", result.get(0).id());
        assertEquals("RSP0001", result.get(0).resepId());
        assertEquals("Nasi Ayam", result.get(0).namaMenu());
        assertEquals("SKL0001", result.get(0).sekolahId());
        assertEquals(100, result.get(0).targetPenerima());
        assertEquals("Disetujui", result.get(0).status());
    }

    @Test
    @DisplayName("GIVEN tidak ada menu cocok WHEN getDaftarMenuSiklus THEN list kosong")
    void getDaftarMenuSiklus_Empty() {
        when(menuSiklusRepository.findBySekolahIdAndTanggalAndStatusIgnoreCaseAndDeletedAtIsNull(any(), any(), any()))
                .thenReturn(List.of());

        assertTrue(internalService.getDaftarMenuSiklus("SKL0009", LocalDate.of(2026, 10, 1), "Draft").isEmpty());
    }

    // ---------- PBI-BE-MBG1-29 ----------

    @Test
    @DisplayName("GIVEN menu ada WHEN getKebutuhanBahan THEN jumlah per porsi dan untuk target porsi dihitung")
    void getKebutuhanBahan_Success() {
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));

        KebutuhanBahanResponse result = internalService.getKebutuhanBahan("MNS0001");

        assertEquals("MNS0001", result.id());
        assertEquals("RSP0001", result.resepId());
        assertEquals("Nasi Ayam", result.namaMenu());
        assertEquals(100, result.targetPenerima());
        assertEquals(10, result.targetPorsiResep());
        assertEquals(1, result.bahan().size());
        assertEquals("BHN0001", result.bahan().get(0).bahanBakuId());
        assertEquals(50.0, result.bahan().get(0).jumlahUntukTargetPorsi());
        assertEquals("GRAM", result.bahan().get(0).satuan());
    }

    @Test
    @DisplayName("GIVEN menu tidak ada WHEN getKebutuhanBahan THEN 404")
    void getKebutuhanBahan_NotFound() {
        when(menuSiklusRepository.findById("MNS9999")).thenReturn(Optional.empty());

        MenuSiklusNotFoundException ex = assertThrows(MenuSiklusNotFoundException.class,
                () -> internalService.getKebutuhanBahan("MNS9999"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }
}