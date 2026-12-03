package apap.ti._6.simbg_2406353250_be.config;

import apap.ti._6.simbg_2406353250_be.models.MenuSiklus;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MenuSiklusSchedulerTest {

    @Mock private MenuSiklusRepository menuSiklusRepository;

    @InjectMocks
    private MenuSiklusScheduler scheduler;

    @Test
    @DisplayName("Menu Draft/Review yang tanggalnya lewat diubah menjadi Kedaluwarsa")
    void tandaiKedaluwarsa_UbahStatus() {
        MenuSiklus draft = MenuSiklus.builder().id("MNS0001").status("Draft").build();
        MenuSiklus review = MenuSiklus.builder().id("MNS0002").status("Review").build();
        when(menuSiklusRepository.findByStatusInAndTanggalBeforeAndDeletedAtIsNull(
                List.of("Draft", "Review"), LocalDate.now())).thenReturn(List.of(draft, review));

        scheduler.tandaiKedaluwarsa();

        assertEquals("Kedaluwarsa", draft.getStatus());
        assertEquals("Kedaluwarsa", review.getStatus());
        verify(menuSiklusRepository).saveAll(List.of(draft, review));
    }

    @Test
    @DisplayName("Tidak ada menu yang lewat: tidak ada yang disimpan")
    void tandaiKedaluwarsa_Kosong() {
        when(menuSiklusRepository.findByStatusInAndTanggalBeforeAndDeletedAtIsNull(any(), any()))
                .thenReturn(List.of());

        scheduler.tandaiKedaluwarsa();

        verify(menuSiklusRepository, never()).saveAll(any());
    }
}
