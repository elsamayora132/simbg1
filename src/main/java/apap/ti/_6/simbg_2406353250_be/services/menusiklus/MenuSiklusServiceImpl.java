package apap.ti._6.simbg_2406353250_be.services.menusiklus;

import apap.ti._6.simbg_2406353250_be.clients.PemetaanSekolahClient;
import apap.ti._6.simbg_2406353250_be.clients.StokClient;
import apap.ti._6.simbg_2406353250_be.dto.responses.stok.StokItem;
import java.util.Set;
import java.util.Map;

import apap.ti._6.simbg_2406353250_be.security.CurrentUser;
import apap.ti._6.simbg_2406353250_be.clients.SekolahClient;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.RekapPenerimaResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahTujuanResponse;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.UpdateSekolahTujuanRequest;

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

// Implementasi layanan manajemen menu siklus
@Service
@Transactional
public class MenuSiklusServiceImpl implements MenuSiklusService {

    // Konstanta nama bulan untuk agregasi statistik bulanan
    private static final String[] NAMA_BULAN = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private final MenuSiklusRepository menuSiklusRepository;
    private final KelompokSasaranRepository kelompokSasaranRepository;
    private final ResepRepository resepRepository;
    private final IdGeneratorService idGeneratorService;
    private final SekolahClient sekolahClient;
    private final PemetaanSekolahClient pemetaanClient;
    private final StokClient stokClient;
    private final CurrentUser currentUser;

    // Dependency Injection via constructor
    public MenuSiklusServiceImpl(MenuSiklusRepository menuSiklusRepository,
                                  KelompokSasaranRepository kelompokSasaranRepository,
                                  ResepRepository resepRepository,
                                  IdGeneratorService idGeneratorService,
                                  SekolahClient sekolahClient,
                                  PemetaanSekolahClient pemetaanClient,
                                  StokClient stokClient,
                                  CurrentUser currentUser) {
        this.menuSiklusRepository = menuSiklusRepository;
        this.kelompokSasaranRepository = kelompokSasaranRepository;
        this.resepRepository = resepRepository;
        this.idGeneratorService = idGeneratorService;
        this.sekolahClient = sekolahClient;
        this.pemetaanClient = pemetaanClient;
        this.stokClient = stokClient;
        this.currentUser = currentUser;
    }

    // Mengambil seluruh menu siklus aktif (belum dihapus secara soft delete)
    @Override
    @Transactional(readOnly = true)
    public List<MenuSiklusResponse> getAllMenuSiklus() {
        List<MenuSiklus> daftar = menuSiklusRepository.findByDeletedAtIsNull().stream()
                .filter(m -> currentUser.canAccess(m.getDapurId()))
                // Urutkan berdasarkan tanggal terbaru lalu ID terbesar
                .sorted(Comparator.comparing(MenuSiklus::getTanggal).reversed()
                        .thenComparing(MenuSiklus::getId, Comparator.reverseOrder()))
                .collect(Collectors.toList());

        // SIMBG2 dipanggil satu kali per request, hanya jika ada menu yang punya sekolah tujuan
        java.util.Map<String, String> namaSekolahById = new java.util.HashMap<>();
        if (daftar.stream().anyMatch(m -> m.getSekolahId() != null)) {
            try {
                sekolahClient.getAllSekolah().forEach(s -> namaSekolahById.put(s.id(), s.namaSekolah()));
            } catch (ApiException e) {
                // SIMBG2 tidak tersedia: daftar menu tetap tampil, nama sekolah diganti "-"
            }
        }

        return daftar.stream()
                .map(m -> mapToResponse(m, false,
                        m.getSekolahId() == null ? "-" : namaSekolahById.getOrDefault(m.getSekolahId(), "-")))
                .collect(Collectors.toList());
    }

    // Mengambil seluruh entitas menu siklus aktif tanpa pemetaan DTO
    @Override
    @Transactional(readOnly = true)
    public List<MenuSiklus> getAllMenuSiklusEntity() {
        return menuSiklusRepository.findByDeletedAtIsNull();
    }

    // Mengambil detail menu siklus berdasarkan ID
    @Override
    @Transactional(readOnly = true)
    public MenuSiklusResponse getMenuSiklusById(String id) {
        MenuSiklus menu = cariMenu(id);
        MenuSiklusResponse response = mapToResponse(menu, true, namaSekolahLenient(menu));
        tambahkanStokLayak(response, menu.getDapurId());
        return response;
    }

    // Membuat penjadwalan menu siklus baru dengan serangkaian validasi bisnis
    @Override
    public MenuSiklusResponse createMenuSiklus(CreateMenuSiklusRequest request) {
        // ADMIN memilih dapur lewat payload, role lain memakai dapurId dari token
        String dapurId = currentUser.resolveDapurId(request.getDapurId());

        // Validasi keberadaan Kelompok Sasaran
        KelompokSasaran ks = kelompokSasaranRepository.findById(request.getKelompokSasaranId())
                .orElseThrow(() -> new ApiException("Kelompok sasaran tidak ditemukan", 404));

        // Validasi keberadaan Resep aktif
        Resep resep = resepRepository.findByIdAndDeletedAtIsNull(request.getResepId())
                .orElseThrow(() -> new ApiException("Resep tidak ditemukan", 404));

        // Validasi kesesuaian Kelompok Sasaran pada resep
        if (!resep.getKelompokSasaran().getId().equals(ks.getId())) {
            throw new ApiException("Resep harus milik kelompok sasaran yang dipilih", 400);
        }

        // Hanya resep berstatus 'Layak' yang boleh dijadwalkan
        if (!"Layak".equalsIgnoreCase(resep.getStatus())) {
            throw new ApiException("Hanya resep berstatus 'Layak' yang dapat dijadwalkan", 400);
        }

        // Resep harus berasal dari dapur yang sama dengan menu
        if (!dapurId.equals(resep.getDapurId())) {
            throw new ApiException("Resep bukan milik dapur yang dipilih", 400);
        }

        // Validasi tanggal penjadwalan tidak boleh di masa lalu
        if (request.getTanggal().isBefore(LocalDate.now())) {
            throw new ApiException("Tanggal tidak boleh berada di masa lalu", 400);
        }

        // Validasi batas rentang target penerima (1 - 1000)
        if (request.getTargetPenerima() == null
                || request.getTargetPenerima() < 1 || request.getTargetPenerima() > 1000) {
            throw new ApiException("Target penerima harus antara 1 sampai 1000", 400);
        }

        // Validasi keunikan menu siklus per kelompok sasaran per hari
        if (menuSiklusRepository.existsByKelompokSasaranIdAndTanggalAndStatusNot(
                ks.getId(), request.getTanggal(), "Dibatalkan")) {
            throw new ApiException("Pada tanggal tersebut kelompok ini sudah memiliki menu siklus", 400);
        }

        // Validasi aturan rotasi resep (resep yang sama tidak boleh digunakan dalam 5 hari terakhir)
        LocalDate batasAwal = request.getTanggal().minusDays(5);
        LocalDate batasAkhir = request.getTanggal().minusDays(1);
        if (menuSiklusRepository.existsByKelompokSasaranIdAndResepIdAndTanggalBetweenAndStatusNot(
                ks.getId(), resep.getId(), batasAwal, batasAkhir, "Dibatalkan")) {
            throw new ApiException("Resep sudah digunakan dalam 5 hari terakhir", 400);
        }

        // Validasi sekolah tujuan (opsional) ke SIMBG2 sebelum menyimpan
        String sekolahId = (request.getSekolahId() == null || request.getSekolahId().isBlank())
                ? null : request.getSekolahId();
        String namaSekolah = "-";
        if (sekolahId != null) {
            namaSekolah = validasiSekolahAktif(sekolahId).namaSekolah();
            validasiPemetaan(dapurId, sekolahId);
        }

        // Inisialisasi entitas MenuSiklus baru dengan status awal 'Draft'
        MenuSiklus menu = MenuSiklus.builder()
                .id(idGeneratorService.generateMenuSiklusId())
                .kelompokSasaran(ks)
                .resep(resep)
                .tanggal(request.getTanggal())
                .targetPenerima(request.getTargetPenerima())
                .status("Draft")
                .dapurId(dapurId)
                .sekolahId(sekolahId)
                .dibuatOleh(currentUser.id())
                .build();

        return mapToResponse(menuSiklusRepository.save(menu), true, namaSekolah);
    }

    // Mengajukan menu siklus dari 'Draft' menjadi 'Review'
    @Override
    public MenuSiklusResponse ajukanMenuSiklus(String id) {
        MenuSiklus menu = cariMenu(id);

        if (!"Draft".equalsIgnoreCase(menu.getStatus())) {
            throw new ApiException("Hanya menu berstatus Draft yang dapat diajukan", 400);
        }

        menu.setStatus("Review");
        MenuSiklus saved = menuSiklusRepository.save(menu);
        return mapToResponse(saved, true, namaSekolahLenient(saved));
    }

    // Meninjau menu siklus (Menyetujui atau Menolak)
    @Override
    public MenuSiklusResponse reviewMenuSiklus(String id, ReviewMenuSiklusRequest request) {
        MenuSiklus menu = cariMenu(id);

        if (!"Review".equalsIgnoreCase(menu.getStatus())) {
            throw new ApiException("Hanya menu berstatus Review yang dapat ditinjau", 400);
        }

        String keputusan = request.getKeputusan();
        if ("Setujui".equalsIgnoreCase(keputusan)) {
            menu.setStatus("Disetujui");
            menu.setDisetujuiOleh(currentUser.id());
        } else if ("Tolak".equalsIgnoreCase(keputusan)) {
            menu.setStatus("Ditolak");
        } else {
            throw new ApiException("Keputusan harus berupa Setujui atau Tolak", 400);
        }

        MenuSiklus saved = menuSiklusRepository.save(menu);
        return mapToResponse(saved, true, namaSekolahLenient(saved));
    }

    // Membatalkan menu siklus menggunakan mekanisme Soft Delete
    @Override
    public void softDeleteMenuSiklus(String id) {
        MenuSiklus menu = menuSiklusRepository.findById(id)
                .orElseThrow(MenuSiklusNotFoundException::new);
        currentUser.assertCanAccess(menu.getDapurId());

        // Hanya menu yang belum disetujui/ditolak yang dapat dibatalkan
        boolean dapatDibatalkan = "Draft".equalsIgnoreCase(menu.getStatus())
                || "Review".equalsIgnoreCase(menu.getStatus());
        if (!dapatDibatalkan) {
            throw new ApiException("Hanya menu berstatus Draft atau Review yang dapat dibatalkan", 400);
        }

        menu.setStatus("Dibatalkan");
        menu.setDeletedAt(LocalDateTime.now());
        menuSiklusRepository.save(menu);
    }

    // Menghitung statistik resep dan biaya berdasarkan periode (bulanan/kuartalan)
    @Override
    @Transactional(readOnly = true)
    public List<StatistikMenuResponse> getStatistik(String period, String year) {
        // Validasi jenis periode
        if (period == null || !(period.equalsIgnoreCase("bulanan") || period.equalsIgnoreCase("kuartalan"))) {
            throw new ApiException("Parameter period tidak valid, gunakan bulanan atau kuartalan", 400);
        }

        // Validasi format angka tahun
        int tahun;
        try {
            tahun = Integer.parseInt(year == null ? "" : year.trim());
        } catch (NumberFormatException e) {
            throw new ApiException("Parameter year tidak valid", 400);
        }

        // Validasi rentang tahun logis
        if (tahun < 1900 || tahun > 2200) {
            throw new ApiException("Parameter year tidak valid", 400);
        }

        boolean bulanan = period.equalsIgnoreCase("bulanan");
        int jumlahPeriode = bulanan ? 12 : 4;
        int[] jumlah = new int[jumlahPeriode];
        double[] total = new double[jumlahPeriode];

        // Agregasi jumlah menu dan total biaya per porsi untuk menu yang disetujui pada tahun tersebut
        for (MenuSiklus m : menuSiklusRepository.findByDeletedAtIsNull()) {
            if (!currentUser.canAccess(m.getDapurId())) continue;
            if (!"Disetujui".equalsIgnoreCase(m.getStatus()) || m.getTanggal().getYear() != tahun) continue;
            int bulan = m.getTanggal().getMonthValue() - 1;
            int idx = bulanan ? bulan : bulan / 3;
            jumlah[idx]++;
            total[idx] += m.getResep().getBiayaPerPorsi() != null ? m.getResep().getBiayaPerPorsi() : 0.0;
        }

        // Menyusun DTO statistik hasil komputasi
        List<StatistikMenuResponse> hasil = new ArrayList<>();
        for (int i = 0; i < jumlahPeriode; i++) {
            Double rata = jumlah[i] > 0 ? Math.round(total[i] / jumlah[i] * 100.0) / 100.0 : null;
            // Pembulatan total biaya ke 2 angka desimal untuk menghindari isu floating-point Java
            double totalRounded = Math.round(total[i] * 100.0) / 100.0;

            hasil.add(StatistikMenuResponse.builder()
                    .label(bulanan ? NAMA_BULAN[i] : "Kuartal " + (i + 1))
                    .jumlahMenu(jumlah[i])
                    .rataRataBiayaPerPorsi(rata)
                    .totalBiayaPerPorsi(totalRounded)
                    .build());
        }

        return hasil;
    }

    // Daftar sekolah Aktif dari SIMBG2 (PBI-BE-MBG1-21)
    @Override
    @Transactional(readOnly = true)
    public List<SekolahResponse> getDaftarSekolahAktif(String dapurIdParam) {
        List<SekolahResponse> aktif = sekolahClient.getAllSekolah().stream()
                .filter(s -> "Aktif".equalsIgnoreCase(s.statusMitra()))
                .collect(Collectors.toList());

        // Role berdapur memakai dapurId dari token; ADMIN memakai parameter (opsional)
        String dapurId;
        if (currentUser.isGlobal()) {
            dapurId = (dapurIdParam == null || dapurIdParam.isBlank()) ? null : dapurIdParam.trim();
        } else {
            dapurId = currentUser.resolveDapurId(null);
        }
        if (dapurId == null) {
            return aktif;
        }

        // Hanya sekolah Aktif yang dipetakan ke dapur tersebut (SIMBG3)
        Set<String> dipetakan = pemetaanClient.getSekolahIdByDapur(dapurId);
        return aktif.stream()
                .filter(s -> dipetakan.contains(s.id()))
                .collect(Collectors.toList());
    }

    // Rekap penerima Aktif per sekolah dari SIMBG2 (PBI-BE-MBG1-22)
    @Override
    @Transactional(readOnly = true)
    public RekapPenerimaResponse getRekapPenerima(String sekolahId) {
        if (sekolahId == null || !sekolahId.matches("^SKL\\d{4}$")) {
            throw new ApiException("Format sekolahId harus SKL diikuti empat digit", 400);
        }
        return sekolahClient.getRekapPenerima(sekolahId)
                .orElseThrow(() -> new ApiException("Sekolah tidak ditemukan", 404));
    }

    // Mengganti sekolah tujuan menu siklus (PBI-BE-MBG1-23)
    @Override
    public SekolahTujuanResponse updateSekolahTujuan(String id, UpdateSekolahTujuanRequest request) {
        MenuSiklus menu = cariMenu(id); // 404 jika tidak ada, 403 jika bukan dapur pengguna

        // Dokumen TK (Mengganti Sekolah Tujuan): sekolah tujuan hanya dapat diganti saat menu masih Draft atau Review
        if (!"Draft".equalsIgnoreCase(menu.getStatus()) && !"Review".equalsIgnoreCase(menu.getStatus())) {
            throw new ApiException("Sekolah tujuan hanya dapat diubah pada menu berstatus Draft atau Review", 409);
        }

        validasiSekolahAktif(request.getSekolahId());
        validasiPemetaan(menu.getDapurId(), request.getSekolahId());
        menu.setSekolahId(request.getSekolahId());
        menuSiklusRepository.save(menu);
        return new SekolahTujuanResponse(menu.getId(), menu.getSekolahId());
    }

    // 404 jika sekolah tidak ada, 409 jika Nonaktif, 503 jika SIMBG2 tidak tersedia
    private SekolahResponse validasiSekolahAktif(String sekolahId) {
        SekolahResponse sekolah = sekolahClient.getSekolahById(sekolahId)
                .orElseThrow(() -> new ApiException("Sekolah tidak ditemukan", 404));
        if (!"Aktif".equalsIgnoreCase(sekolah.statusMitra())) {
            throw new ApiException("Sekolah berstatus Nonaktif", 409);
        }
        return sekolah;
    }

    // 409 jika sekolah tidak dipetakan ke dapur menu, 503 jika SIMBG3 tidak tersedia
    private void validasiPemetaan(String dapurId, String sekolahId) {
        if (!pemetaanClient.isDipetakan(dapurId, sekolahId)) {
            throw new ApiException("Sekolah tidak dipetakan ke dapur menu ini", 409);
        }
    }

    // Stok layak dari SIMBG4 (PBI-BE-MBG1-30). Role berdapur memakai dapurId dari token,
    // ADMIN memakai dapur milik menu, KOORDINATOR_BGN tidak melihat stok.
    // Jika SIMBG4 tidak tersedia, detail menu tetap tampil tanpa informasi stok.
    private void tambahkanStokLayak(MenuSiklusResponse response, String dapurMenu) {
        if (response.getListOfBahan() == null) {
            return;
        }
        if (currentUser.isGlobal() && !"ADMIN".equals(currentUser.role())) {
            return;
        }
        try {
            String dapurId = currentUser.isGlobal() ? dapurMenu : currentUser.resolveDapurId(null);
            Map<String, StokItem> stok = stokClient.getStokByDapur(dapurId);
            for (ResepBahanResponse bahan : response.getListOfBahan()) {
                StokItem item = stok.get(bahan.getBahanId());
                if (item != null) {
                    bahan.setStokLayak(item.stokLayak());
                    bahan.setKondisiStok(item.kondisiStok());
                }
            }
        } catch (ApiException e) {
            // SIMBG4 tidak tersedia: detail menu tetap ditampilkan tanpa informasi stok
        }
    }

    // Nama sekolah untuk detail: "-" jika null/tidak ditemukan, 503 jika SIMBG2 tidak tersedia
    private String namaSekolahDetail(MenuSiklus m) {
        if (m.getSekolahId() == null) return "-";
        return sekolahClient.getSekolahById(m.getSekolahId())
                .map(SekolahResponse::namaSekolah)
                .orElse("-");
    }

    // Respons ajukan dan review tidak boleh gagal karena SIMBG2 tidak tersedia; nama sekolah diganti "-"
    private String namaSekolahLenient(MenuSiklus m) {
        try {
            return namaSekolahDetail(m);
        } catch (ApiException e) {
            return "-";
        }
    }

    // Helper privat untuk pencarian menu berdasarkan ID
    private MenuSiklus cariMenu(String id) {
        MenuSiklus menu = menuSiklusRepository.findById(id)
                .orElseThrow(MenuSiklusNotFoundException::new);
        currentUser.assertCanAccess(menu.getDapurId());
        return menu;
    }

    // Helper privat untuk memetakan entitas MenuSiklus ke DTO MenuSiklusResponse
    private MenuSiklusResponse mapToResponse(MenuSiklus m, boolean detail, String namaSekolah) {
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
                .dapurId(m.getDapurId())
                .sekolahId(m.getSekolahId())
                .namaSekolah(namaSekolah)
                .dibuatOleh(m.getDibuatOleh())
                .disetujuiOleh(m.getDisetujuiOleh())
                .createdAt(m.getCreatedAt())
                .updatedAt(m.getUpdatedAt());

        // Sertakan rincian daftar bahan baku jika flag detail bernilai true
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