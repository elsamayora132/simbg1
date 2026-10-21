package apap.ti._6.simbg_2406353250_be.services.menusiklus;

import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.CreateMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.UpdateStatusMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.MenuSiklusResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.models.*;
import apap.ti._6.simbg_2406353250_be.repo.*;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MenuSiklusServiceImpl implements MenuSiklusService {

    private final MenuSiklusRepository menuSiklusRepository;
    private final KelompokSasaranRepository kelompokSasaranRepository;
    private final ResepRepository resepRepository;
    private final IdGeneratorService idGeneratorService;

    public MenuSiklusServiceImpl(MenuSiklusRepository menuSiklusRepository,
                                  KelompokSasaranRepository kelompokSasaranRepository,
                                  ResepRepository resepRepository,
                                  IdGeneratorService idGeneratorService) {
        this.menuSiklusRepository = menuSiklusRepository;
        this.kelompokSasaranRepository = kelompokSasaranRepository;
        this.resepRepository = resepRepository;
        this.idGeneratorService = idGeneratorService;
    }

    @Override
    public List<MenuSiklusResponse> getAllMenuSiklus() {
        return menuSiklusRepository.findByDeletedAtIsNull().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<MenuSiklus> getAllMenuSiklusEntity() {
        return menuSiklusRepository.findByDeletedAtIsNull();
    }

    @Override
    public MenuSiklusResponse getMenuSiklusById(String id) {
        MenuSiklus menu = menuSiklusRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ApiException("Menu siklus tidak ditemukan", 404));
        return mapToResponse(menu);
    }

    @Override
    public MenuSiklusResponse createMenuSiklus(CreateMenuSiklusRequest request) {
        if (request.getTanggal().isBefore(LocalDate.now())) {
            throw new ApiException("Tanggal tidak boleh berada di masa lalu", 400);
        }

        KelompokSasaran ks = kelompokSasaranRepository.findById(request.getKelompokSasaranId())
                .orElseThrow(() -> new ApiException("Kelompok sasaran tidak ditemukan", 404));

        Resep resep = resepRepository.findByIdAndDeletedAtIsNull(request.getResepId())
                .orElseThrow(() -> new ApiException("Resep tidak ditemukan", 404));

        if (!resep.getKelompokSasaran().getId().equals(ks.getId())) {
            throw new ApiException("Resep harus milik kelompok sasaran yang dipilih", 400);
        }

        if (!"Layak".equalsIgnoreCase(resep.getStatus())) {
            throw new ApiException("Hanya resep berstatus 'Layak' yang dapat dijadwalkan", 400);
        }

        if (menuSiklusRepository.existsByKelompokSasaranIdAndTanggalAndStatusNot(ks.getId(), request.getTanggal(), "Dibatalkan")) {
            throw new ApiException("Pada tanggal tersebut kelompok ini sudah memiliki menu siklus", 400);
        }

        LocalDate startDate = request.getTanggal().minusDays(5);
        boolean isUsedRecently = menuSiklusRepository.existsByKelompokSasaranIdAndResepIdAndTanggalBetweenAndStatusNot(
                ks.getId(), resep.getId(), startDate, request.getTanggal(), "Dibatalkan");

        if (isUsedRecently) {
            throw new ApiException("Resep sudah digunakan dalam 5 hari terakhir", 400);
        }

        MenuSiklus menu = MenuSiklus.builder()
                .id(idGeneratorService.generateMenuSiklusId())
                .kelompokSasaran(ks)
                .resep(resep)
                .tanggal(request.getTanggal())
                .targetPenerima(request.getTargetPenerima())
                .status("Draft")
                .build();

        return mapToResponse(menuSiklusRepository.save(menu));
    }

    @Override
    public MenuSiklusResponse updateStatusMenuSiklus(String id, UpdateStatusMenuSiklusRequest request) {
        MenuSiklus menu = menuSiklusRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ApiException("Menu siklus tidak ditemukan", 404));

        String currentStatus = menu.getStatus();
        String targetStatus = request.getStatus();

        if ("Draft".equalsIgnoreCase(currentStatus)) {
            if (!"Review".equalsIgnoreCase(targetStatus) && !"Dibatalkan".equalsIgnoreCase(targetStatus)) {
                throw new ApiException("Hanya menu berstatus Draft yang dapat diajukan", 400);
            }
        } else if ("Review".equalsIgnoreCase(currentStatus)) {
            if (!"Disetujui".equalsIgnoreCase(targetStatus) && !"Ditolak".equalsIgnoreCase(targetStatus) && !"Dibatalkan".equalsIgnoreCase(targetStatus)) {
                throw new ApiException("Hanya menu berstatus Review yang dapat ditinjau", 400);
            }
        } else {
            throw new ApiException("Status menu saat ini bersifat final dan tidak dapat diubah", 400);
        }

        menu.setStatus(targetStatus);
        return mapToResponse(menuSiklusRepository.save(menu));
    }

    @Override
    public void softDeleteMenuSiklus(String id) {
        MenuSiklus menu = menuSiklusRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ApiException("Menu siklus tidak ditemukan", 404));

        if (!"Draft".equalsIgnoreCase(menu.getStatus()) && !"Review".equalsIgnoreCase(menu.getStatus())) {
            throw new ApiException("Membatalkan hanya berlaku untuk status Draft atau Review", 400);
        }

        menu.setStatus("Dibatalkan");
        menu.setDeletedAt(LocalDateTime.now());
        menuSiklusRepository.save(menu);
    }

    private MenuSiklusResponse mapToResponse(MenuSiklus m) {
        Double estimasiBiaya = m.getResep().getBiayaPerPorsi() != null ? m.getResep().getBiayaPerPorsi() * m.getTargetPenerima() : 0.0;

        return MenuSiklusResponse.builder()
                .id(m.getId())
                .kelompokSasaranId(m.getKelompokSasaran().getId())
                .kelompokSasaranNama(m.getKelompokSasaran().getNama())
                .resepId(m.getResep().getId())
                .resepNamaMenu(m.getResep().getNamaMenu())
                .tanggal(m.getTanggal())
                .targetPenerima(m.getTargetPenerima())
                .estimasiBiayaTotal(estimasiBiaya)
                .status(m.getStatus())
                .createdAt(m.getCreatedAt())
                .updatedAt(m.getUpdatedAt())
                .build();
    }
}