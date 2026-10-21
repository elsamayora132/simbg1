package apap.ti._6.simbg_2406353250_be.utils;

import apap.ti._6.simbg_2406353250_be.models.KelompokSasaran;
import apap.ti._6.simbg_2406353250_be.repo.KelompokSasaranRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KelompokSasaranSeeder implements CommandLineRunner {

    private final KelompokSasaranRepository kelompokSasaranRepository;

    public KelompokSasaranSeeder(KelompokSasaranRepository kelompokSasaranRepository) {
        this.kelompokSasaranRepository = kelompokSasaranRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (kelompokSasaranRepository.count() == 0) {
            List<KelompokSasaran> seeds = List.of(
                KelompokSasaran.builder()
                    .id("KLS01").kode("PAUD").nama("Peserta Didik PAUD/TK/RA")
                    .targetKaloriMin(350.0).targetKaloriMax(450.0)
                    .targetProteinMin(12.0).targetLemakMax(20.0)
                    .targetKarbohidratMin(45.0).targetKarbohidratMax(65.0)
                    .build(),
                KelompokSasaran.builder()
                    .id("KLS02").kode("SD").nama("Peserta Didik SD")
                    .targetKaloriMin(500.0).targetKaloriMax(600.0)
                    .targetProteinMin(15.0).targetLemakMax(25.0)
                    .targetKarbohidratMin(70.0).targetKarbohidratMax(90.0)
                    .build(),
                KelompokSasaran.builder()
                    .id("KLS03").kode("SMP").nama("Peserta Didik SMP")
                    .targetKaloriMin(550.0).targetKaloriMax(650.0)
                    .targetProteinMin(17.0).targetLemakMax(27.0)
                    .targetKarbohidratMin(75.0).targetKarbohidratMax(95.0)
                    .build(),
                KelompokSasaran.builder()
                    .id("KLS04").kode("SMA").nama("Peserta Didik SMA")
                    .targetKaloriMin(600.0).targetKaloriMax(700.0)
                    .targetProteinMin(19.0).targetLemakMax(28.0)
                    .targetKarbohidratMin(80.0).targetKarbohidratMax(100.0)
                    .build(),
                KelompokSasaran.builder()
                    .id("KLS05").kode("3B").nama("Ibu Hamil, Ibu Menyusui, dan Balita")
                    .targetKaloriMin(650.0).targetKaloriMax(750.0)
                    .targetProteinMin(21.0).targetLemakMax(30.0)
                    .targetKarbohidratMin(85.0).targetKarbohidratMax(110.0)
                    .build()
            );

            kelompokSasaranRepository.saveAll(seeds);
        }
    }
}