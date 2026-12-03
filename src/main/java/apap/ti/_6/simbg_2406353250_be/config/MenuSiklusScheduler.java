package apap.ti._6.simbg_2406353250_be.config;

import apap.ti._6.simbg_2406353250_be.models.MenuSiklus;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

// Komponen penjadwalan otomatis untuk pemeliharaan status Menu Siklus
@Component
public class MenuSiklusScheduler {

    private final MenuSiklusRepository menuSiklusRepository;

    public MenuSiklusScheduler(MenuSiklusRepository menuSiklusRepository) {
        this.menuSiklusRepository = menuSiklusRepository;
    }

    
    // Menjalankan pembaruan otomatis status menu siklus setiap hari pukul 00:00 WIB
    // Menu yang telah melewati tanggal pelaksanaan akan diperbarui statusnya secara otomatis

    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Jakarta")
    @Transactional
    public void tandaiKedaluwarsa() {
        List<MenuSiklus> daftar = menuSiklusRepository
                .findByStatusInAndTanggalBeforeAndDeletedAtIsNull(List.of("Draft", "Review"), LocalDate.now());
        if (daftar.isEmpty()) return;
        daftar.forEach(m -> m.setStatus("Kedaluwarsa"));
        menuSiklusRepository.saveAll(daftar);
    }
}