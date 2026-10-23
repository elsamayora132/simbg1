package apap.ti._6.simbg_2406353250_be.services.menusiklus;

import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.CreateMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.ReviewMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.MenuSiklusResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.StatistikMenuResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.resepbahan.ResepBahanResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.exceptions.menusiklus.MenuSiklusNotFoundException;
import apap.ti._6.simbg_2406353250_be.models.KelompokSasaran;
import apap.ti._6.simbg_2406353250_be.models.MenuSiklus;
import apap.ti._6.simbg_2406353250_be.models.Resep;
import apap.ti._6.simbg_2406353250_be.repo.KelompokSasaranRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepRepository;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class MenuSiklusServiceImpl implements MenuSiklusService {

    private static final String[] NAMA_BULAN = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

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
    @Transactional(readOnly = true)
    public List<MenuSiklusResponse> getAllMenuSiklus() {
        // Menampilkan daftar menu siklus aktif yang diurutkan dari tanggal paling baru
        return menuSiklusRepository.findByDeletedAtIsNull().stream()
                .sorted(Comparator.comparing(MenuSiklus::getTanggal).reversed()
                        .thenComparing(MenuSiklus::getId, Comparator.reverseOrder()))
                .map(m -> mapToResponse(m, false))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuSiklus> getAllMenuSiklusEntity() {
        return menuSiklusRepository.findByDeletedAtIsNull();
    }

    @Override
    @Transactional(readOnly = true)
    public MenuSiklusResponse getMenuSiklusById(String id) {
        return mapToResponse(cariMenu(id), true);
    }

    @Override
    public MenuSiklusResponse createMenuSiklus(CreateMenuSiklusRequest request) {
        KelompokSasaran ks = kelompokSasaranRepository.findById(request.getKelompokSasaranId())
                .orElseThrow(() -> new ApiException("Kelompok sasaran tidak ditemukan", 404));

        Resep resep = resepRepository.findByIdAndDeletedAtIsNull(request.getResepId())
                .orElseThrow(() -> new ApiException("Resep tidak ditemukan", 404));

        // Memvalidasi kesesuaian kepemilikan resep dengan kelompok sasaran yang dipilih
        if (!resep.getKelompokSasaran().getId().equals(ks.getId())) {
            throw new ApiException("Resep harus milik kelompok sasaran yang dipilih", 400);
        }

        // Memastikan resep sudah lolos kriteria kelayakan gizi dan biaya
        if (!"Layak".equalsIgnoreCase(resep.getStatus())) {
            throw new ApiException("Hanya resep berstatus 'Layak' yang dapat dijadwalkan", 400);
        }

        // Mencegah penjadwalan menu mundur dari tanggal berjalan
        if (request.getTanggal().isBefore(LocalDate.now())) {
            throw new ApiException("Tanggal tidak boleh berada di masa lalu", 400);
        }

        if (request.getTargetPenerima() == null
                || request.getTargetPenerima() < 1 || request.getTargetPenerima() > 1000) {
            throw new ApiException("Target penerima harus antara 1 sampai 1000", 400);
        }

        // Memastikan tidak ada bentrok menu aktif pada kelompok dan tanggal yang sama
        if (menuSiklusRepository.existsByKelompokSasaranIdAndTanggalAndStatusNot(
                ks.getId(), request.getTanggal(), "Dibatalkan")) {
            throw new ApiException("Pada tanggal tersebut kelompok ini sudah memiliki menu siklus", 400);
        }

        // Menjaga variasi menu dengan melarang resep sama digunakan dalam rentang 5 hari
        LocalDate batasAwal = request.getTanggal().minusDays(5);
        if (menuSiklusRepository.existsByKelompokSasaranIdAndResepIdAndTanggalBetweenAndStatusNot(
                ks.getId(), resep.getId(), batasAwal, request.getTanggal(), "Dibatalkan")) {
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

        return mapToResponse(menuSiklusRepository.save(menu), true);
    }

    @Override
    public MenuSiklusResponse ajukanMenuSiklus(String id) {
        MenuSiklus menu = cariMenu(id);

        // Hanya menu yang masih berstatus Draft yang diizinkan untuk diajukan
        if (!"Draft".equalsIgnoreCase(menu.getStatus())) {
            throw new ApiException("Hanya menu berstatus Draft yang dapat diajukan", 400);
        }

        menu.setStatus("Review");
        return mapToResponse(menuSiklusRepository.save(menu), true);
    }

    @Override
    public MenuSiklusResponse reviewMenuSiklus(String id, ReviewMenuSiklusRequest request) {
        MenuSiklus menu = cariMenu(id);

        // Hanya menu dalam tahap Review yang boleh disetujui atau ditolak
        if (!"Review".equalsIgnoreCase(menu.getStatus())) {
            throw new ApiException("Hanya menu berstatus Review yang dapat ditinjau", 400);
        }

        String keputusan = request.getKeputusan();
        if ("Setujui".equalsIgnoreCase(keputusan)) {
            menu.setStatus("Disetujui");
        } else if ("Tolak".equalsIgnoreCase(keputusan)) {
            menu.setStatus("Ditolak");
        } else {
            throw new ApiException("Keputusan harus berupa Setujui atau Tolak", 400);
        }

        return mapToResponse(menuSiklusRepository.save(menu), true);
    }

    @Override
    public void softDeleteMenuSiklus(String id) {
        MenuSiklus menu = cariMenu(id);

        // Pembatalan hanya diperbolehkan sebelum menu disetujui atau ditolak
        if (!"Draft".equalsIgnoreCase(menu.getStatus()) && !"Review".equalsIgnoreCase(menu.getStatus())) {
            throw new ApiException("Hanya menu berstatus Draft atau Review yang dapat dibatalkan", 400);
        }

        menu.setStatus("Dibatalkan");
        menu.setDeletedAt(LocalDateTime.now());
        menuSiklusRepository.save(menu);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StatistikMenuResponse> getStatistik(String period, String year) {
        if (period == null || !(period.equalsIgnoreCase("bulanan") || period.equalsIgnoreCase("kuartalan"))) {
            throw new ApiException("Parameter period tidak valid, gunakan bulanan atau kuartalan", 400);
        }

        int tahun;
        try {
            tahun = Integer.parseInt(year == null ? "" : year.trim());
        } catch (NumberFormatException e) {
            throw new ApiException("Parameter year tidak valid", 400);
        }

        if (tahun < 1900 || tahun > 2200) {
            throw new ApiException("Parameter year tidak valid", 400);
        }

        boolean bulanan = period.equalsIgnoreCase("bulanan");
        int jumlahPeriode = bulanan ? 12 : 4;
        int[] jumlah = new int[jumlahPeriode];
        double[] total = new double[jumlahPeriode];

        // Mengakumulasi statistik biaya hanya dari menu berstatus 'Disetujui' pada tahun terkait
        for (MenuSiklus m : menuSiklusRepository.findByDeletedAtIsNull()) {
            if (!"Disetujui".equalsIgnoreCase(m.getStatus()) || m.getTanggal().getYear() != tahun) continue;
            int bulan = m.getTanggal().getMonthValue() - 1;
            int idx = bulanan ? bulan : bulan / 3;
            jumlah[idx]++;
            total[idx] += m.getResep().getBiayaPerPorsi() != null ? m.getResep().getBiayaPerPorsi() : 0.0;
        }

        List<StatistikMenuResponse> hasil = new ArrayList<>();
        for (int i = 0; i < jumlahPeriode; i++) {
            // Menghitung rerata biaya per porsi dan membulatkannya ke 2 desimal
            Double rata = jumlah[i] > 0 ? Math.round(total[i] / jumlah[i] * 100.0) / 100.0 : null;
            hasil.add(StatistikMenuResponse.builder()
                    .label(bulanan ? NAMA_BULAN[i] : "Kuartal " + (i + 1))
                    .jumlahMenu(jumlah[i])
                    .rataRataBiayaPerPorsi(rata)
                    .totalBiayaPerPorsi(total[i])
                    .build());
        }

        return hasil;
    }

    // Memastikan keberadaan menu siklus yang belum di-soft-delete
    private MenuSiklus cariMenu(String id) {
        return menuSiklusRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new MenuSiklusNotFoundException(id));
    }

    // Memetakan entitas MenuSiklus ke DTO response beserta rincian resep dan daftar bahannya
    private MenuSiklusResponse mapToResponse(MenuSiklus m, boolean detail) {
        Resep r = m.getResep();
        double biaya = r.getBiayaPerPorsi() != null ? r.getBiayaPerPorsi() : 0.0;

        var builder = MenuSiklusResponse.builder()
                .id(m.getId())
                .kelompokSasaranId(m.getKelompokSasaran().getId())
                .kelompokSasaranNama(m.getKelompokSasaran().getNama())
                .resepId(r.getId())
                .resepNamaMenu(r.getNamaMenu())
                .resepWaktuMakan(r.getWaktuMakan())
                .tanggal(m.getTanggal())
                .targetPenerima(m.getTargetPenerima())
                .biayaPerPorsi(biaya)
                .kaloriPerPorsi(r.getKaloriPerPorsi())
                .proteinPerPorsi(r.getProteinPerPorsi())
                .lemakPerPorsi(r.getLemakPerPorsi())
                .karbohidratPerPorsi(r.getKarbohidratPerPorsi())
                .totalBiayaHari(biaya * m.getTargetPenerima())
                .status(m.getStatus())
                .createdAt(m.getCreatedAt())
                .updatedAt(m.getUpdatedAt());

        if (detail) {
            builder.listOfBahan(r.getListOfResepBahan().stream()
                    .map(rb -> ResepBahanResponse.builder()
                            .id(rb.getId())
                            .bahanId(rb.getBahan().getId())
                            .bahanNama(rb.getBahan().getNama())
                            .satuan(rb.getBahan().getSatuan())
                            .hargaPerSatuan(rb.getBahan().getHargaPerSatuan())
                            .jumlah(rb.getJumlah())
                            .hargaTotal(rb.getBahan().getHargaPerSatuan() * rb.getJumlah())
                            .build())
                    .collect(Collectors.toList()));
        }

        return builder.build();
    }
}