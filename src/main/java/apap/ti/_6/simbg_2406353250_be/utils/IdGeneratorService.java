package apap.ti._6.simbg_2406353250_be.utils;

import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepBahanRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepRepository;
import org.springframework.stereotype.Service;

@Service
public class IdGeneratorService {

    private final BahanBakuRepository bahanBakuRepository;
    private final ResepRepository resepRepository;
    private final ResepBahanRepository resepBahanRepository;

    // Penghitung untuk ResepBahan dalam satu transaksi (data belum tersimpan saat dibuat berulang)
    private long pendingResepBahan = -1;

    public IdGeneratorService(BahanBakuRepository bahanBakuRepository,
                              ResepRepository resepRepository,
                              ResepBahanRepository resepBahanRepository) {
        this.bahanBakuRepository = bahanBakuRepository;
        this.resepRepository = resepRepository;
        this.resepBahanRepository = resepBahanRepository;
    }

    public synchronized String generateBahanBakuId() {
        return format("BHN", bahanBakuRepository.count() + 1);
    }

    public synchronized String generateResepId() {
        return format("RSP", resepRepository.count() + 1);
    }

    public synchronized String generateResepBahanId() {
        long next = resepBahanRepository.count() + 1;
        // Jika dipanggil berulang sebelum save, lanjutin dari nomor terakhir yang dikeluarkan
        if (next <= pendingResepBahan) {
            next = pendingResepBahan + 1;
        }
        pendingResepBahan = next;
        return format("RSB", next);
    }

    public synchronized String generateMenuSiklusId() {
        return format("MNS", System.currentTimeMillis() % 10000);
    }

    private String format(String prefix, long number) {
        return prefix + String.format("%04d", number);
    }
}