package apap.ti._6.simbg_2406353250_be.services;

import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepBahanRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepRepository;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdGeneratorServiceTest {

    @Mock private BahanBakuRepository bahanBakuRepository;
    @Mock private ResepRepository resepRepository;
    @Mock private ResepBahanRepository resepBahanRepository;
    @Mock private MenuSiklusRepository menuSiklusRepository;

    @InjectMocks
    private IdGeneratorService idGenerator;

    @Test
    @DisplayName("ID bahan baku = BHN + (jumlah data + 1), 4 digit")
    void generateBahanBakuId() {
        when(bahanBakuRepository.count()).thenReturn(5L);

        assertEquals("BHN0006", idGenerator.generateBahanBakuId());
    }

    @Test
    @DisplayName("Dua kali panggil sebelum disimpan tetap menghasilkan ID berbeda")
    void generateBahanBakuId_BerurutanTanpaSimpan() {
        when(bahanBakuRepository.count()).thenReturn(5L);

        assertEquals("BHN0006", idGenerator.generateBahanBakuId());
        assertEquals("BHN0007", idGenerator.generateBahanBakuId());
    }

    @Test
    @DisplayName("ID yang sudah dipakai dilewati")
    void generateResepId_MelewatiYangSudahAda() {
        when(resepRepository.count()).thenReturn(3L);
        when(resepRepository.existsById("RSP0004")).thenReturn(true);

        assertEquals("RSP0005", idGenerator.generateResepId());
    }

    @Test
    @DisplayName("ID resep bahan berformat RSB")
    void generateResepBahanId() {
        when(resepBahanRepository.count()).thenReturn(0L);

        assertEquals("RSB0001", idGenerator.generateResepBahanId());
    }

    @Test
    @DisplayName("ID menu siklus berformat MNS")
    void generateMenuSiklusId() {
        when(menuSiklusRepository.count()).thenReturn(11L);

        assertEquals("MNS0012", idGenerator.generateMenuSiklusId());
    }
}
