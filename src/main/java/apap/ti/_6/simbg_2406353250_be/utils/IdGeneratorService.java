package apap.ti._6.simbg_2406353250_be.utils;

import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepBahanRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepRepository;
import org.springframework.stereotype.Service;

@Service
public class IdGeneratorService {

    private final BahanBakuRepository bahanBakuRepository;
    private final ResepRepository resepRepository;
    private final ResepBahanRepository resepBahanRepository;
    private final MenuSiklusRepository menuSiklusRepository;

    // Penghitung untuk ResepBahan dalam satu transaksi (data belum tersimpan saat dibuat berulang)
    private long pendingResepBahan = -1;

    public IdGeneratorService(BahanBakuRepository bahanBakuRepository,
                              ResepRepository resepRepository,
                              ResepBahanRepository resepBahanRepository,
                              MenuSiklusRepository menuSiklusRepository) {
        this.bahanBakuRepository = bahanBakuRepository;
        this.resepRepository = resepRepository;
        this.resepBahanRepository = resepBahanRepository;
        this.menuSiklusRepository = menuSiklusRepository;
    }

    public synchronized String generateBahanBakuId() {
        return format("BHN", bahanBakuRepository.count() + 1);
    }

    public synchronized String generateResepId() {
        return format("RSP", resepRepository.count() + 1);
    }

    public synchronized String generateResepBahanId() {
        long next = resepBahanRepository.count() + 1;
        // Jika dipanggil berulang sebelum save, lanjutkan dari nomor terakhir yang dikeluarkan
        if (next <= pendingResepBahan) {
            next = pendingResepBahan + 1;
        }
        pendingResepBahan = next;
        return format("RSB", next);
    }

    // Soft delete tidak menghapus baris, jadi count() sudah mencakup menu yang dibatalkan
    public synchronized String generateMenuSiklusId() {
        return format("MNS", menuSiklusRepository.count() + 1);
    }

    private String format(String prefix, long number) {
        return prefix + String.format("%04d", number);
    }
}