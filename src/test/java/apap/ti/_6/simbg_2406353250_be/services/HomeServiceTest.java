package apap.ti._6.simbg_2406353250_be.services;

import apap.ti._6.simbg_2406353250_be.dto.responses.home.HomeResponse;
import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepRepository;
import apap.ti._6.simbg_2406353250_be.services.home.HomeServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HomeServiceTest {

    @Mock private BahanBakuRepository bahanBakuRepository;
    @Mock private ResepRepository resepRepository;
    @Mock private MenuSiklusRepository menuSiklusRepository;

    @InjectMocks
    private HomeServiceImpl homeService;

    @Test
    @DisplayName("Ringkasan beranda: hitungan dan rata-rata dibulatkan 2 desimal")
    void getDashboardSummary_Success() {
        when(bahanBakuRepository.countByStatusAndDeletedAtIsNull("Tersedia")).thenReturn(7L);
        when(resepRepository.countByStatusAndDeletedAtIsNull("Layak")).thenReturn(4L);
        when(menuSiklusRepository.countMenuDisetujuiBulanBerjalan(anyInt(), anyInt())).thenReturn(3L);
        when(resepRepository.findAverageBiayaPerPorsi()).thenReturn(10234.5678);

        HomeResponse result = homeService.getDashboardSummary();

        assertEquals(7L, result.getJumlahBahanTersedia());
        assertEquals(4L, result.getJumlahResepLayak());
        assertEquals(3L, result.getJumlahMenuDisetujuiBulanBerjalan());
        assertEquals(10234.57, result.getRataRataBiayaPerPorsi());
    }

    @Test
    @DisplayName("Tanpa data: semua metrik bernilai 0")
    void getDashboardSummary_TanpaData() {
        when(bahanBakuRepository.countByStatusAndDeletedAtIsNull("Tersedia")).thenReturn(0L);
        when(resepRepository.countByStatusAndDeletedAtIsNull("Layak")).thenReturn(0L);
        when(menuSiklusRepository.countMenuDisetujuiBulanBerjalan(anyInt(), anyInt())).thenReturn(0L);
        when(resepRepository.findAverageBiayaPerPorsi()).thenReturn(null);

        HomeResponse result = homeService.getDashboardSummary();

        assertEquals(0L, result.getJumlahBahanTersedia());
        assertEquals(0L, result.getJumlahResepLayak());
        assertEquals(0L, result.getJumlahMenuDisetujuiBulanBerjalan());
        assertEquals(0.0, result.getRataRataBiayaPerPorsi());
    }
}
