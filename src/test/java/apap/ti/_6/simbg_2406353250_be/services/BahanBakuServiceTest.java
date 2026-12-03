package apap.ti._6.simbg_2406353250_be.services;

import apap.ti._6.simbg_2406353250_be.security.CurrentUser;
import apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.CreateBahanBakuRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.bahanbaku.BahanBakuResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.exceptions.bahanbaku.BahanBakuNotFoundException;
import apap.ti._6.simbg_2406353250_be.models.BahanBaku;
import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepBahanRepository;
import apap.ti._6.simbg_2406353250_be.services.bahanbaku.BahanBakuServiceImpl;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BahanBakuServiceTest {

    @Mock
    private BahanBakuRepository bahanBakuRepository;

    @Mock
    private ResepBahanRepository resepBahanRepository;

    @Mock
    private IdGeneratorService idGeneratorService;

    @Mock
    private CurrentUser currentUser;

    @InjectMocks
    private BahanBakuServiceImpl bahanBakuService;

    private BahanBaku bahanBakuSample;
    private CreateBahanBakuRequest requestDTO;

    @BeforeEach
    void setUp() {
        // Pengguna uji: ADMIN (akses semua dapur) yang memilih dapur DPR0001
        lenient().when(currentUser.isGlobal()).thenReturn(true);
        lenient().when(currentUser.canAccess(any())).thenReturn(true);
        lenient().when(currentUser.resolveDapurId(any())).thenReturn("DPR0001");
        lenient().when(currentUser.id()).thenReturn("USR0001");
        bahanBakuSample = BahanBaku.builder()
                .id("BHN0001")
                .nama("Daging Ayam")
                .kategori("Protein Hewani")
                .satuan("GRAM")
                .hargaPerSatuan(5000.0)
                .kaloriPerSatuan(165.0)
                .proteinPerSatuan(31.0)
                .lemakPerSatuan(3.6)
                .karbohidratPerSatuan(0.0)
                .status("Tersedia")
                .build();

        requestDTO = new CreateBahanBakuRequest();
        requestDTO.setNama("Daging Ayam");
        requestDTO.setKategori("Protein Hewani");
        requestDTO.setSatuan("GRAM");
        requestDTO.setHargaPerSatuan(5000.0);
        requestDTO.setKaloriPerSatuan(165.0);
        requestDTO.setProteinPerSatuan(31.0);
        requestDTO.setLemakPerSatuan(3.6);
        requestDTO.setKarbohidratPerSatuan(0.0);
    }

    // ==================== READ TESTS ====================

    @Test
    @DisplayName("GIVEN data valid WHEN getAllBahanBaku THEN kembalikan daftar BahanBakuResponse")
    void getAllBahanBaku_Success() {
        when(bahanBakuRepository.findByDeletedAtIsNullOrderByIdAsc()).thenReturn(List.of(bahanBakuSample));

        List<BahanBakuResponse> result = bahanBakuService.getAllBahanBaku();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("BHN0001", result.get(0).getId());
        verify(bahanBakuRepository, times(1)).findByDeletedAtIsNullOrderByIdAsc();
    }

    @Test
    @DisplayName("GIVEN ID ada WHEN getBahanBakuById THEN kembalikan detail BahanBakuResponse")
    void getBahanBakuById_Success() {
        when(bahanBakuRepository.findById("BHN0001")).thenReturn(Optional.of(bahanBakuSample));

        BahanBakuResponse result = bahanBakuService.getBahanBakuById("BHN0001");

        assertNotNull(result);
        assertEquals("BHN0001", result.getId());
        assertEquals("Daging Ayam", result.getNama());
        verify(bahanBakuRepository, times(1)).findById("BHN0001");
    }

    @Test
    @DisplayName("GIVEN ID tidak ditemukan WHEN getBahanBakuById THEN lempar BahanBakuNotFoundException")
    void getBahanBakuById_NotFound_ThrowsException() {
        when(bahanBakuRepository.findById("BHN9999")).thenReturn(Optional.empty());

        BahanBakuNotFoundException exception = assertThrows(BahanBakuNotFoundException.class, () -> {
            bahanBakuService.getBahanBakuById("BHN9999");
        });

       
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus()); 
        verify(bahanBakuRepository, times(1)).findById("BHN9999");
    }

    // ==================== CREATE TESTS ====================

    @Test
    @DisplayName("GIVEN request valid WHEN createBahanBaku THEN simpan dan kembalikan data baru")
    void createBahanBaku_Success() {
        when(bahanBakuRepository.existsByNamaIgnoreCase("Daging Ayam")).thenReturn(false);
        when(idGeneratorService.generateBahanBakuId()).thenReturn("BHN0001");
        when(bahanBakuRepository.save(any(BahanBaku.class))).thenReturn(bahanBakuSample);

        BahanBakuResponse result = bahanBakuService.createBahanBaku(requestDTO);

        assertNotNull(result);
        assertEquals("BHN0001", result.getId());
        verify(bahanBakuRepository, times(1)).existsByNamaIgnoreCase("Daging Ayam");
        verify(idGeneratorService, times(1)).generateBahanBakuId();
        verify(bahanBakuRepository, times(1)).save(any(BahanBaku.class));
    }

    @Test
    @DisplayName("GIVEN nama sudah ada WHEN createBahanBaku THEN lempar ApiException")
    void createBahanBaku_DuplicateNama_ThrowsException() {
        when(bahanBakuRepository.existsByNamaIgnoreCase("Daging Ayam")).thenReturn(true);

        ApiException exception = assertThrows(ApiException.class, () -> {
            bahanBakuService.createBahanBaku(requestDTO);
        });

        assertEquals("Nama bahan sudah digunakan", exception.getMessage());
        verify(bahanBakuRepository, times(1)).existsByNamaIgnoreCase("Daging Ayam");
        verify(bahanBakuRepository, never()).save(any());
    }

    // ==================== SOFT DELETE TESTS ====================

    @Test
    @DisplayName("GIVEN ID valid & tidak dipakai di resep aktif WHEN softDeleteBahanBaku THEN ubah status ke Nonaktif")
    void softDeleteBahanBaku_Success() {
        when(bahanBakuRepository.findById("BHN0001")).thenReturn(Optional.of(bahanBakuSample));
        when(resepBahanRepository.existsByBahanIdAndResepStatusNot("BHN0001", "Nonaktif")).thenReturn(false);
        when(bahanBakuRepository.save(any(BahanBaku.class))).thenReturn(bahanBakuSample);

        BahanBakuResponse result = bahanBakuService.softDeleteBahanBaku("BHN0001");

        assertNotNull(result);
        assertEquals("Nonaktif", bahanBakuSample.getStatus());
        assertNotNull(bahanBakuSample.getDeletedAt());
        verify(bahanBakuRepository, times(1)).findById("BHN0001");
        verify(resepBahanRepository, times(1)).existsByBahanIdAndResepStatusNot("BHN0001", "Nonaktif");
        verify(bahanBakuRepository, times(1)).save(bahanBakuSample);
    }
}