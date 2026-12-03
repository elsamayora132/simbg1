package apap.ti._6.simbg_2406353250_be.services;

import apap.ti._6.simbg_2406353250_be.dto.responses.kelompoksasaran.KelompokSasaranResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.models.KelompokSasaran;
import apap.ti._6.simbg_2406353250_be.repo.KelompokSasaranRepository;
import apap.ti._6.simbg_2406353250_be.services.kelompoksasaran.KelompokSasaranServiceImpl;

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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KelompokSasaranServiceTest {

    @Mock
    private KelompokSasaranRepository kelompokSasaranRepository;

    @InjectMocks
    private KelompokSasaranServiceImpl kelompokSasaranService;

    private KelompokSasaran kelompokSasaranSample;

    @BeforeEach
    void setUp() {
        kelompokSasaranSample = KelompokSasaran.builder()
                .id("KLS01")
                .kode("BALITA")
                .nama("Anak Balita")
                .targetKaloriMin(1000.0)
                .targetKaloriMax(1400.0)
                .targetProteinMin(20.0)
                .targetLemakMax(45.0)
                .targetKarbohidratMin(150.0)
                .targetKarbohidratMax(200.0)
                .build();
    }

    // ==================== READ TESTS ====================
    
    @Test
    @DisplayName("GIVEN data master ada WHEN getAllKelompokSasaran THEN kembalikan daftar KelompokSasaranResponse")
    void getAllKelompokSasaran_Success() {
        when(kelompokSasaranRepository.findAllByOrderByIdAsc()).thenReturn(List.of(kelompokSasaranSample));

        List<KelompokSasaranResponse> result = kelompokSasaranService.getAllKelompokSasaran();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("KLS01", result.get(0).getId());
        assertEquals("BALITA", result.get(0).getKode());
        assertEquals("Anak Balita", result.get(0).getNama());
        assertEquals(1000.0, result.get(0).getTargetKaloriMin());
        verify(kelompokSasaranRepository, times(1)).findAllByOrderByIdAsc();
    }

    @Test
    @DisplayName("GIVEN ID valid WHEN getKelompokSasaranById THEN kembalikan detail KelompokSasaranResponse")
    void getKelompokSasaranById_Success() {
        when(kelompokSasaranRepository.findById("KLS01")).thenReturn(Optional.of(kelompokSasaranSample));

        KelompokSasaranResponse result = kelompokSasaranService.getKelompokSasaranById("KLS01");

        assertNotNull(result);
        assertEquals("KLS01", result.getId());
        assertEquals("BALITA", result.getKode());
        assertEquals("Anak Balita", result.getNama());
        verify(kelompokSasaranRepository, times(1)).findById("KLS01");
    }

    @Test
    @DisplayName("GIVEN ID tidak ditemukan WHEN getKelompokSasaranById THEN lempar ApiException HttpStatus.NOT_FOUND")
    void getKelompokSasaranById_NotFound_ThrowsApiException() {
        when(kelompokSasaranRepository.findById("KLS99")).thenReturn(Optional.empty());

        ApiException exception = assertThrows(ApiException.class, () -> {
            kelompokSasaranService.getKelompokSasaranById("KLS99");
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals("Kelompok sasaran dengan ID KLS99 tidak ditemukan", exception.getMessage());
        verify(kelompokSasaranRepository, times(1)).findById("KLS99");
    }
}