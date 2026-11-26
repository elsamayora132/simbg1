package apap.ti._6.simbg_2406353250_be.utils;

import apap.ti._6.simbg_2406353250_be.models.*;
import apap.ti._6.simbg_2406353250_be.repo.*;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.mockito.Mockito.*;

class DataSeederTest {

    @Test
    void seedsAllOwnedTablesWhenRepositoriesAreEmpty() throws Exception {
        KelompokSasaranRepository kelompok = mock(KelompokSasaranRepository.class);
        BahanBakuRepository bahan = mock(BahanBakuRepository.class);
        ResepRepository resep = mock(ResepRepository.class);
        MenuSiklusRepository menu = mock(MenuSiklusRepository.class);

        when(kelompok.count()).thenReturn(0L);
        when(bahan.count()).thenReturn(0L);
        when(resep.count()).thenReturn(0L);
        when(menu.count()).thenReturn(0L);

        when(kelompok.findById(anyString())).thenReturn(Optional.empty());
        when(bahan.findById(anyString())).thenReturn(Optional.empty());
        when(resep.findById(anyString())).thenReturn(Optional.empty());

        DataSeeder seeder = new DataSeeder(kelompok, bahan, resep, menu);
        seeder.run();

        verify(kelompok).saveAll(anyList());
        verify(bahan).saveAll(anyList());
        verify(resep).saveAll(anyList());
        verify(menu).saveAll(anyList());
    }

    @Test
    void doesNotReseedRepositoriesThatAlreadyContainData() throws Exception {
        KelompokSasaranRepository kelompok = mock(KelompokSasaranRepository.class);
        BahanBakuRepository bahan = mock(BahanBakuRepository.class);
        ResepRepository resep = mock(ResepRepository.class);
        MenuSiklusRepository menu = mock(MenuSiklusRepository.class);

        when(kelompok.count()).thenReturn(1L);
        when(bahan.count()).thenReturn(1L);
        when(resep.count()).thenReturn(1L);
        when(menu.count()).thenReturn(1L);

        new DataSeeder(kelompok, bahan, resep, menu).run();

        verify(kelompok, never()).saveAll(anyList());
        verify(bahan, never()).saveAll(anyList());
        verify(resep, never()).saveAll(anyList());
        verify(menu, never()).saveAll(anyList());
    }
}
