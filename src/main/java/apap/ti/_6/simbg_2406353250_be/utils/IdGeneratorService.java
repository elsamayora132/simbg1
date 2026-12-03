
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

    private long pendingBahanBaku = -1;
    private long pendingResep = -1;
    private long pendingResepBahan = -1;
    private long pendingMenuSiklus = -1;

    public IdGeneratorService(
            BahanBakuRepository bahanBakuRepository,
            ResepRepository resepRepository,
            ResepBahanRepository resepBahanRepository,
            MenuSiklusRepository menuSiklusRepository) {
        this.bahanBakuRepository = bahanBakuRepository;
        this.resepRepository = resepRepository;
        this.resepBahanRepository = resepBahanRepository;
        this.menuSiklusRepository = menuSiklusRepository;
    }

    public synchronized String generateBahanBakuId() {
        pendingBahanBaku = generateNextId(
                "BHN", bahanBakuRepository.count(),
                pendingBahanBaku, bahanBakuRepository::existsById);
        return format("BHN", pendingBahanBaku);
    }

    public synchronized String generateResepId() {
        pendingResep = generateNextId(
                "RSP", resepRepository.count(),
                pendingResep, resepRepository::existsById);
        return format("RSP", pendingResep);
    }

    public synchronized String generateResepBahanId() {
        pendingResepBahan = generateNextId(
                "RSB", resepBahanRepository.count(),
                pendingResepBahan, resepBahanRepository::existsById);
        return format("RSB", pendingResepBahan);
    }

    public synchronized String generateMenuSiklusId() {
        pendingMenuSiklus = generateNextId(
                "MNS", menuSiklusRepository.count(),
                pendingMenuSiklus, menuSiklusRepository::existsById);
        return format("MNS", pendingMenuSiklus);
    }

    private long generateNextId(
            String prefix,
            long count,
            long pending,
            java.util.function.Predicate<String> existsById) {

        long next = Math.max(count, pending) + 1;

        while (existsById.test(format(prefix, next))) {
            next++;
        }

        return next;
    }

    private String format(String prefix, long number) {
        return prefix + String.format("%04d", number);
    }
}
