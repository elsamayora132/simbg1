package apap.ti._6.simbg_2406353250_be.services.home;

import apap.ti._6.simbg_2406353250_be.dto.responses.home.HomeResponse;
import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
@Transactional
public class HomeServiceImpl implements HomeService {

    private final BahanBakuRepository bahanBakuRepository;
    private final ResepRepository resepRepository;
    private final MenuSiklusRepository menuSiklusRepository;

  
    public HomeServiceImpl(BahanBakuRepository bahanBakuRepository,
                           ResepRepository resepRepository,
                           MenuSiklusRepository menuSiklusRepository) {
        this.bahanBakuRepository = bahanBakuRepository;
        this.resepRepository = resepRepository;
        this.menuSiklusRepository = menuSiklusRepository;
    }

    @Override
    public HomeResponse getDashboardSummary() {
        // Hitung jumlah bahan baku berstatus Tersedia
        long jumlahBahan = bahanBakuRepository.countByStatusAndDeletedAtIsNull("Tersedia");

        // Hitung jumlah resep berstatus Layak
        long jumlahResepLayak = resepRepository.countByStatusAndDeletedAtIsNull("Layak");

        // Hitung jumlah menu siklus Disetujui pada bulan & tahun berjalan
        LocalDate now = LocalDate.now();
        long jumlahMenuDisetujui = menuSiklusRepository.countMenuDisetujuiBulanBerjalan(now.getMonthValue(), now.getYear());

        // Hitung rata-rata biaya per porsi resep Layak & bulatkan 2 angka di belakang koma
        Double avgBiaya = resepRepository.findAverageBiayaPerPorsi();
        double rataRataBiaya = 0.0;
        
        if (avgBiaya != null) {
            rataRataBiaya = BigDecimal.valueOf(avgBiaya)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
        }

        return HomeResponse.builder()
                .jumlahBahanTersedia(jumlahBahan)
                .jumlahResepLayak(jumlahResepLayak)
                .jumlahMenuDisetujuiBulanBerjalan(jumlahMenuDisetujui)
                .rataRataBiayaPerPorsi(rataRataBiaya)
                .build();
    }
}