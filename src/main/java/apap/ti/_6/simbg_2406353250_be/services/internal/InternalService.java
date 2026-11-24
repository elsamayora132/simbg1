package apap.ti._6.simbg_2406353250_be.services.internal;

import apap.ti._6.simbg_2406353250_be.dto.responses.internal.BahanBakuInternalResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.KebutuhanBahanResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.MenuSiklusInternalResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.NamaMenuResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.exceptions.menusiklus.MenuSiklusNotFoundException;
import apap.ti._6.simbg_2406353250_be.models.BahanBaku;
import apap.ti._6.simbg_2406353250_be.models.MenuSiklus;
import apap.ti._6.simbg_2406353250_be.models.Resep;
import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.stream.Collectors;

// Data yang disediakan SIMBG1 untuk backend service lain (endpoint /api/internal/**)
@Service
@Transactional(readOnly = true)
public class InternalService {

    private static final ZoneId WIB = ZoneId.of("Asia/Jakarta");

    private final MenuSiklusRepository menuSiklusRepository;
    private final BahanBakuRepository bahanBakuRepository;

    public InternalService(MenuSiklusRepository menuSiklusRepository,
                           BahanBakuRepository bahanBakuRepository) {
        this.menuSiklusRepository = menuSiklusRepository;
        this.bahanBakuRepository = bahanBakuRepository;
    }

    // PBI-BE-MBG1-25
    public NamaMenuResponse getNamaMenu(String id) {
        MenuSiklus m = cariMenu(id);
        return new NamaMenuResponse(m.getId(), m.getResep().getNamaMenu());
    }

    // PBI-BE-MBG1-27: tanpa updatedSince hanya yang deletedAt null; dengan updatedSince semua baris yang berubah
    public List<BahanBakuInternalResponse> getDaftarBahanBaku(String updatedSince) {
        List<BahanBaku> data;
        if (updatedSince == null || updatedSince.isBlank()) {
            data = bahanBakuRepository.findByDeletedAtIsNullOrderByIdAsc();
        } else {
            data = bahanBakuRepository.findByUpdatedAtAfterOrderByIdAsc(parseSince(updatedSince));
        }
        return data.stream().map(this::toBahanInternal).collect(Collectors.toList());
    }

    // PBI-BE-MBG1-28
    public List<MenuSiklusInternalResponse> getDaftarMenuSiklus(String sekolahId, LocalDate tanggal, String status) {
        return menuSiklusRepository
                .findBySekolahIdAndTanggalAndStatusIgnoreCaseAndDeletedAtIsNull(sekolahId, tanggal, status)
                .stream()
                .map(m -> new MenuSiklusInternalResponse(
                        m.getId(), m.getResep().getId(), m.getResep().getNamaMenu(), m.getTanggal(),
                        m.getSekolahId(), m.getTargetPenerima(), m.getStatus()))
                .collect(Collectors.toList());
    }

    // PBI-BE-MBG1-29
    public KebutuhanBahanResponse getKebutuhanBahan(String id) {
        MenuSiklus m = cariMenu(id);
        Resep r = m.getResep();
        List<KebutuhanBahanResponse.Bahan> bahan = r.getListOfResepBahan().stream()
                .map(rb -> new KebutuhanBahanResponse.Bahan(
                        rb.getBahan().getId(),
                        rb.getJumlah() / r.getTargetPorsi(),
                        rb.getJumlah(),
                        rb.getBahan().getSatuan()))
                .collect(Collectors.toList());
        return new KebutuhanBahanResponse(m.getId(), r.getId(), r.getNamaMenu(),
                m.getTargetPenerima(), r.getTargetPorsi(), bahan);
    }

    private MenuSiklus cariMenu(String id) {
        return menuSiklusRepository.findById(id).orElseThrow(() -> new MenuSiklusNotFoundException());
    }

    private BahanBakuInternalResponse toBahanInternal(BahanBaku b) {
        return new BahanBakuInternalResponse(
                b.getId(), b.getNama(), b.getKategori(), b.getSatuan(),
                b.getHargaPerSatuan(), b.getKaloriPerSatuan(), b.getProteinPerSatuan(),
                b.getLemakPerSatuan(), b.getKarbohidratPerSatuan(),
                b.getStatus(), b.getDapurId(),
                b.getUpdatedAt() == null ? null : b.getUpdatedAt().atZone(WIB).toOffsetDateTime());
    }

    // Menerima ISO dengan offset (2026-09-19T18:00:00+07:00) atau tanpa offset (dianggap WIB)
    private LocalDateTime parseSince(String raw) {
        String s = raw.trim().replace(' ', '+'); // '+' pada query string sering terbaca sebagai spasi
        try {
            return OffsetDateTime.parse(s).atZoneSameInstant(WIB).toLocalDateTime();
        } catch (DateTimeParseException e) {
            try {
                return LocalDateTime.parse(s);
            } catch (DateTimeParseException e2) {
                throw new ApiException("Parameter updatedSince tidak valid", 400);
            }
        }
    }
}
