package apap.ti._6.simbg_2406353250_be.services.resep;

import apap.ti._6.simbg_2406353250_be.security.CurrentUser;

import apap.ti._6.simbg_2406353250_be.dto.requests.resep.CreateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resep.UpdateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.CreateResepBahanRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.UpdateResepBahanRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.resep.ResepResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.resepbahan.ResepBahanResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.resep.ResepNotFoundException;
import apap.ti._6.simbg_2406353250_be.exceptions.resep.ResepValidationException;
import apap.ti._6.simbg_2406353250_be.models.BahanBaku;
import apap.ti._6.simbg_2406353250_be.models.KelompokSasaran;
import apap.ti._6.simbg_2406353250_be.models.Resep;
import apap.ti._6.simbg_2406353250_be.models.ResepBahan;
import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.KelompokSasaranRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ResepServiceImpl implements ResepService {

    private final ResepRepository resepRepository;
    private final KelompokSasaranRepository kelompokSasaranRepository;
    private final BahanBakuRepository bahanBakuRepository;
    private final MenuSiklusRepository menuSiklusRepository;
    private final IdGeneratorService idGeneratorService;
    private final CurrentUser currentUser;

    private static final Set<String> VALID_WAKTU_MAKAN = Set.of("Sarapan", "Makan Siang");
    private static final double PAGU_BIAYA_PER_PORSI = 13000.0;

    public ResepServiceImpl(ResepRepository resepRepository,
                            KelompokSasaranRepository kelompokSasaranRepository,
                            BahanBakuRepository bahanBakuRepository,
                            IdGeneratorService idGeneratorService, 
                            MenuSiklusRepository menuSiklusRepository,
                            CurrentUser currentUser) {
        this.resepRepository = resepRepository;
        this.kelompokSasaranRepository = kelompokSasaranRepository;
        this.bahanBakuRepository = bahanBakuRepository;
        this.idGeneratorService = idGeneratorService;
        this.menuSiklusRepository = menuSiklusRepository;
        this.currentUser = currentUser;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResepResponse> getAllResep() {
        return resepRepository.findByDeletedAtIsNull().stream()
                .filter(r -> currentUser.canAccess(r.getDapurId()))
                .sorted(Comparator.comparing(Resep::getId))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Resep> getAllResepEntity() {
        return resepRepository.findByDeletedAtIsNull();
    }

    @Override
    @Transactional(readOnly = true)
    public ResepResponse getResepById(String id) {
        Resep resep = resepRepository.findById(id)
            .orElseThrow(ResepNotFoundException::new);
        currentUser.assertCanAccess(resep.getDapurId());
        return mapToResponse(resep);
    }

    @Override
    public ResepResponse createResep(CreateResepRequest request) {
        // ADMIN memilih dapur lewat payload, role lain memakai dapurId dari token
        String dapurId = currentUser.resolveDapurId(request.getDapurId());

        // Validasi Halaman 1: kelompok sasaran, data umum, dan keunikan nama menu
        KelompokSasaran ks = validateAndGetKelompokSasaran(request.getKelompokSasaranId());
        validateGeneral(request.getNamaMenu(), request.getWaktuMakan(),
                request.getDeskripsi(), request.getTargetPorsi());
        // Memastikan keunikan nama menu dalam lingkup kelompok sasaran yang sama
        validateNamaMenuUnik(ks.getId(), request.getNamaMenu());

        // Validasi Halaman 2: minimal satu bahan
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ResepValidationException("Daftar bahan resep tidak boleh kosong");
        }

        Resep resep = Resep.builder()
                .id(idGeneratorService.generateResepId())
                .kelompokSasaran(ks)
                .namaMenu(request.getNamaMenu().trim())
                .waktuMakan(request.getWaktuMakan())
                .deskripsi(request.getDeskripsi().trim())
                .targetPorsi(request.getTargetPorsi())
                .dapurId(dapurId)
                .dibuatOleh(currentUser.id())
                .listOfResepBahan(new ArrayList<>())
                .build();

        // Menyusun relasi komposisi bahan dan menghitung otomatis kandungan gizi, biaya, serta status kelayakan
        processResepBahanList(resep, request.getItems());
        calculateGiziBiayaAndStatus(resep, ks);

        return mapToResponse(resepRepository.save(resep));
    }

    @Override
    public ResepResponse updateResep(String id, UpdateResepRequest request) {
        Resep resep = resepRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(ResepNotFoundException::new);
        currentUser.assertCanAccess(resep.getDapurId());
        
        // Memastikan resep dalam status yang diizinkan untuk diubah
        validateEditable(resep);
        validateGeneral(request.getNamaMenu(), request.getWaktuMakan(),
                request.getDeskripsi(), request.getTargetPorsi());

        // Kelompok sasaran bersifat imutabel setelah resep dibuat
        KelompokSasaran ks = resep.getKelompokSasaran();

        // Validasi keunikan nama baru jika terjadi perubahan nama menu
        if (!resep.getNamaMenu().equalsIgnoreCase(request.getNamaMenu().trim())) {
            validateNamaMenuUnik(ks.getId(), request.getNamaMenu());
        }

        resep.setNamaMenu(request.getNamaMenu().trim());
        resep.setWaktuMakan(request.getWaktuMakan());
        resep.setDeskripsi(request.getDeskripsi().trim());
        resep.setTargetPorsi(request.getTargetPorsi());

        // Melakukan kalkulasi ulang gizi, biaya, dan status kelayakan karena target porsi berubah
        calculateGiziBiayaAndStatus(resep, ks);

        return mapToResponse(resepRepository.save(resep));
    }

    @Override
    public ResepResponse updateResepBahan(String id, UpdateResepBahanRequest request) {
        Resep resep = resepRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(ResepNotFoundException::new);
        currentUser.assertCanAccess(resep.getDapurId());
        
        validateEditable(resep);

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new ResepValidationException("Daftar bahan resep tidak boleh kosong");
        }

        // Memperbarui seluruh daftar bahan resep dan menghitung ulang gizi serta statusnya
        resep.getListOfResepBahan().clear();
        processResepBahanList(resep, request.getItems());
        calculateGiziBiayaAndStatus(resep, resep.getKelompokSasaran());

        return mapToResponse(resepRepository.save(resep));
    }

    @Override
    public void softDeleteResep(String id) {
        // findById (bukan ...DeletedAtIsNull) agar resep yang sudah Nonaktif menghasilkan 400, bukan 404
        Resep resep = resepRepository.findById(id)
                .orElseThrow(ResepNotFoundException::new);
        currentUser.assertCanAccess(resep.getDapurId());

        if ("Nonaktif".equalsIgnoreCase(resep.getStatus()) || resep.getDeletedAt() != null) {
            throw new ResepValidationException("Resep sudah berstatus Nonaktif");
        }
        
        // Mencegah penonaktifan jika resep sudah terikat pada menu siklus berstatus Disetujui
        if (isDipakaiMenuDisetujui(resep.getId())) {
            throw new ResepValidationException(
                    "Resep tidak dapat dinonaktifkan karena sudah dipakai pada menu disetujui");
        }

        resep.setStatus("Nonaktif");
        resep.setDeletedAt(LocalDateTime.now());
        resepRepository.save(resep);
    }

    // Memastikan resep belum dinonaktifkan dan belum digunakan pada menu berstatus Disetujui
    private void validateEditable(Resep resep) {
        if ("Nonaktif".equalsIgnoreCase(resep.getStatus())) {
            throw new ResepValidationException("Resep yang sudah dinonaktifkan tidak dapat diubah");
        }
        if (isDipakaiMenuDisetujui(resep.getId())) {
            throw new ResepValidationException(
                    "Resep tidak dapat diubah karena sudah dipakai pada menu disetujui");
        }
    }

    // Memeriksa keterkaitan resep dengan menu siklus yang telah disetujui
    private boolean isDipakaiMenuDisetujui(String resepId) {
        return menuSiklusRepository.existsByResepIdAndStatus(resepId, "Disetujui");
    }

    private KelompokSasaran validateAndGetKelompokSasaran(String ksId) {
        return kelompokSasaranRepository.findById(ksId)
                .orElseThrow(() -> new ResepValidationException("Kelompok sasaran tidak ditemukan"));
    }

    // Memvalidasi format dasar seluruh field teks dan batas porsi resep
    private void validateGeneral(String namaMenu, String waktuMakan, String deskripsi, Integer targetPorsi) {
        if (namaMenu == null || namaMenu.trim().isEmpty()) {
            throw new ResepValidationException("Nama menu wajib diisi");
        }
        if (waktuMakan == null || !VALID_WAKTU_MAKAN.contains(waktuMakan)) {
            throw new ResepValidationException("Waktu makan harus Sarapan atau Makan Siang");
        }
        if (deskripsi == null || deskripsi.trim().isEmpty()) {
            throw new ResepValidationException("Deskripsi wajib diisi");
        }
        if (targetPorsi == null || targetPorsi < 1 || targetPorsi > 1000) {
            throw new ResepValidationException("Target porsi harus antara 1 sampai 1000");
        }
    }

    private void validateNamaMenuUnik(String ksId, String namaMenu) {
        if (resepRepository.existsByKelompokSasaranIdAndNamaMenuIgnoreCase(ksId, namaMenu.trim())) {
            throw new ResepValidationException("Nama menu sudah digunakan pada kelompok ini");
        }
    }

    // Mencegah duplikasi bahan baku aktif dalam satu resep dan memvalidasi kuantitas
    private void processResepBahanList(Resep resep, List<CreateResepBahanRequest> items) {
        Set<String> uniqueBahanIds = new HashSet<>();

        for (CreateResepBahanRequest itemReq : items) {
            if (!uniqueBahanIds.add(itemReq.getBahanId())) {
                throw new ResepValidationException(
                        "Bahan baku tidak boleh di-input lebih dari satu kali dalam resep yang sama");
            }

            BahanBaku bahan = bahanBakuRepository.findById(itemReq.getBahanId())
                    .orElseThrow(() -> new ResepValidationException(
                            "Bahan baku dengan ID " + itemReq.getBahanId() + " tidak ditemukan"));

            if ("Nonaktif".equalsIgnoreCase(bahan.getStatus()) || bahan.getDeletedAt() != null) {
                throw new ResepValidationException(
                        "Bahan baku '" + bahan.getNama() + "' sudah dinonaktifkan dan tidak dapat digunakan");
            }

            // Resep dan bahan baku harus berasal dari dapur yang sama
            if (!java.util.Objects.equals(bahan.getDapurId(), resep.getDapurId())) {
                throw new ResepValidationException(
                        "Bahan baku '" + bahan.getNama() + "' bukan milik dapur yang sama dengan resep");
            }

            if (itemReq.getJumlah() == null || itemReq.getJumlah() <= 0) {
                throw new ResepValidationException(
                        "Jumlah bahan '" + bahan.getNama() + "' harus lebih dari 0");
            }

            ResepBahan resepBahan = ResepBahan.builder()
                    .id(idGeneratorService.generateResepBahanId())
                    .resep(resep)
                    .bahan(bahan)
                    .jumlah(itemReq.getJumlah())
                    .build();

            resep.getListOfResepBahan().add(resepBahan);
        }
    }

    // Menghitung akumulasi gizi/biaya per porsi dan mengevaluasi status (Layak / Perlu Revisi / Tidak Layak)
    private void calculateGiziBiayaAndStatus(Resep resep, KelompokSasaran ks) {
        double totalKalori = 0.0;
        double totalProtein = 0.0;
        double totalLemak = 0.0;
        double totalKarbo = 0.0;
        double totalBiaya = 0.0;

        for (ResepBahan rb : resep.getListOfResepBahan()) {
            BahanBaku b = rb.getBahan();
            double qty = rb.getJumlah();

            totalKalori += (b.getKaloriPerSatuan() != null ? b.getKaloriPerSatuan() : 0.0) * qty;
            totalProtein += (b.getProteinPerSatuan() != null ? b.getProteinPerSatuan() : 0.0) * qty;
            totalLemak += (b.getLemakPerSatuan() != null ? b.getLemakPerSatuan() : 0.0) * qty;
            totalKarbo += (b.getKarbohidratPerSatuan() != null ? b.getKarbohidratPerSatuan() : 0.0) * qty;
            totalBiaya += (b.getHargaPerSatuan() != null ? b.getHargaPerSatuan() : 0.0) * qty;
        }

        int targetPorsi = resep.getTargetPorsi();
        double kaloriPerPorsi = totalKalori / targetPorsi;
        double proteinPerPorsi = totalProtein / targetPorsi;
        double lemakPerPorsi = totalLemak / targetPorsi;
        double karboPerPorsi = totalKarbo / targetPorsi;
        double biayaPerPorsi = totalBiaya / targetPorsi;

        resep.setKaloriPerPorsi(kaloriPerPorsi);
        resep.setProteinPerPorsi(proteinPerPorsi);
        resep.setLemakPerPorsi(lemakPerPorsi);
        resep.setKarbohidratPerPorsi(karboPerPorsi);
        resep.setBiayaPerPorsi(biayaPerPorsi);

        // Prioritas 1: biaya melebihi pagu -> Tidak Layak
        if (biayaPerPorsi > PAGU_BIAYA_PER_PORSI) {
            resep.setStatus("Tidak Layak");
            return;
        }

        // Prioritas 2: semua gizi sesuai target -> Layak, selain itu Perlu Revisi
        boolean kaloriOk = inRange(kaloriPerPorsi, ks.getTargetKaloriMin(), ks.getTargetKaloriMax());
        boolean proteinOk = ks.getTargetProteinMin() == null || proteinPerPorsi >= ks.getTargetProteinMin();
        boolean lemakOk = ks.getTargetLemakMax() == null || lemakPerPorsi <= ks.getTargetLemakMax();
        boolean karboOk = inRange(karboPerPorsi, ks.getTargetKarbohidratMin(), ks.getTargetKarbohidratMax());

        resep.setStatus(kaloriOk && proteinOk && lemakOk && karboOk ? "Layak" : "Perlu Revisi");
    }

    // Memeriksa apakah nilai berada dalam rentang minimum dan maksimum target
    private boolean inRange(double value, Double min, Double max) {
        return (min == null || value >= min) && (max == null || value <= max);
    }

    // Memetakan entitas Resep beserta daftar komposisi bahannya ke ResepResponse
    private ResepResponse mapToResponse(Resep r) {
        List<ResepBahanResponse> bahanResponses = r.getListOfResepBahan().stream()
                .map(rb -> ResepBahanResponse.builder()
                        .id(rb.getId())
                        .bahanId(rb.getBahan().getId())
                        .bahanNama(rb.getBahan().getNama())
                        .satuan(rb.getBahan().getSatuan())
                        .hargaPerSatuan(rb.getBahan().getHargaPerSatuan())
                        .jumlah(rb.getJumlah())
                        .hargaTotal(rb.getBahan().getHargaPerSatuan() * rb.getJumlah())
                        .build())
                .collect(Collectors.toList());

        return ResepResponse.builder()
                .id(r.getId())
                .kelompokSasaranId(r.getKelompokSasaran().getId())
                .kelompokSasaranNama(r.getKelompokSasaran().getNama())
                .namaMenu(r.getNamaMenu())
                .waktuMakan(r.getWaktuMakan())
                .deskripsi(r.getDeskripsi())
                .targetPorsi(r.getTargetPorsi())
                .kaloriPerPorsi(r.getKaloriPerPorsi())
                .proteinPerPorsi(r.getProteinPerPorsi())
                .lemakPerPorsi(r.getLemakPerPorsi())
                .karbohidratPerPorsi(r.getKarbohidratPerPorsi())
                .biayaPerPorsi(r.getBiayaPerPorsi())
                .status(r.getStatus())
                .dipakaiMenuDisetujui(isDipakaiMenuDisetujui(r.getId()))
                .dapurId(r.getDapurId())
                .dibuatOleh(r.getDibuatOleh())
                .listOfResepBahan(bahanResponses)
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}