package apap.ti._6.simbg_2406353250_be.services.resep;

import apap.ti._6.simbg_2406353250_be.dto.requests.resep.CreateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.CreateResepBahanRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.resep.ResepResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.resepbahan.ResepBahanResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.models.*;
import apap.ti._6.simbg_2406353250_be.repo.*;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
    
    public ResepServiceImpl(ResepRepository resepRepository,
                            KelompokSasaranRepository kelompokSasaranRepository,
                            BahanBakuRepository bahanBakuRepository,
                            MenuSiklusRepository menuSiklusRepository,
                            IdGeneratorService idGeneratorService) {
        this.resepRepository = resepRepository;
        this.kelompokSasaranRepository = kelompokSasaranRepository;
        this.bahanBakuRepository = bahanBakuRepository;
        this.menuSiklusRepository = menuSiklusRepository;
        this.idGeneratorService = idGeneratorService;
    }

    @Override
    public List<ResepResponse> getAllResep() {
        return resepRepository.findByDeletedAtIsNull().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<Resep> getAllResepEntity() {
        return resepRepository.findByDeletedAtIsNull();
    }

    @Override
    public ResepResponse getResepById(String id) {
        Resep resep = resepRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ApiException("Resep tidak ditemukan", 404));
        return mapToResponse(resep);
    }

    @Override
    public ResepResponse createResep(CreateResepRequest request) {
        if (resepRepository.existsByKelompokSasaranIdAndNamaMenuIgnoreCase(request.getKelompokSasaranId(), request.getNamaMenu())) {
            throw new ApiException("Kombinasi kelompok sasaran dan nama menu tersebut sudah ada", 400);
        }

        KelompokSasaran ks = kelompokSasaranRepository.findById(request.getKelompokSasaranId())
                .orElseThrow(() -> new ApiException("Kelompok sasaran tidak ditemukan", 404));

        Resep resep = Resep.builder()
                .id(idGeneratorService.generateResepId())
                .kelompokSasaran(ks)
                .namaMenu(request.getNamaMenu())
                .waktuMakan(request.getWaktuMakan())
                .deskripsi(request.getDeskripsi())
                .targetPorsi(request.getTargetPorsi())
                .listOfResepBahan(new ArrayList<>())
                .build();

        processResepBahanItems(resep, request.getItems());
        calculateAndSetNutritionalValues(resep);

        return mapToResponse(resepRepository.save(resep));
    }

    @Override
    public ResepResponse updateResep(String id, CreateResepRequest request) {
        Resep resep = resepRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ApiException("Resep tidak ditemukan", 404));

        boolean isUsedInApprovedMenu = menuSiklusRepository.existsByResepIdAndStatus(id, "Disetujui");
        if (isUsedInApprovedMenu) {
            throw new ApiException("Resep tidak dapat diubah karena sudah digunakan pada Menu Siklus berstatus Disetujui", 400);
        }

        resep.setNamaMenu(request.getNamaMenu());
        resep.setWaktuMakan(request.getWaktuMakan());
        resep.setDeskripsi(request.getDeskripsi());
        resep.setTargetPorsi(request.getTargetPorsi());

        resep.getListOfResepBahan().clear();
        processResepBahanItems(resep, request.getItems());
        calculateAndSetNutritionalValues(resep);

        return mapToResponse(resepRepository.save(resep));
    }

    @Override
    public void softDeleteResep(String id) {
        Resep resep = resepRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ApiException("Resep tidak ditemukan", 404));

        boolean isUsedInApprovedMenu = menuSiklusRepository.existsByResepIdAndStatus(id, "Disetujui");
        if (isUsedInApprovedMenu) {
            throw new ApiException("Resep tidak dapat dinonaktifkan karena sudah digunakan pada Menu Siklus berstatus Disetujui", 400);
        }

        resep.setStatus("Nonaktif");
        resep.setDeletedAt(LocalDateTime.now());
        resepRepository.save(resep);
    }

    private void processResepBahanItems(Resep resep, List<CreateResepBahanRequest> items) {
        Set<String> seenBahanIds = new HashSet<>();
        for (CreateResepBahanRequest item : items) {
            if (!seenBahanIds.add(item.getBahanId())) {
                throw new ApiException("Bahan baku tidak boleh duplikat di dalam satu resep", 400);
            }

            BahanBaku bahan = bahanBakuRepository.findByIdAndDeletedAtIsNull(item.getBahanId())
                    .orElseThrow(() -> new ApiException("Bahan baku tidak ditemukan: " + item.getBahanId(), 404));

            if ("Nonaktif".equalsIgnoreCase(bahan.getStatus())) {
                throw new ApiException("Bahan baku berstatus Nonaktif tidak dapat dipilih", 400);
            }

            ResepBahan rb = ResepBahan.builder()
                    .id(idGeneratorService.generateResepBahanId())
                    .resep(resep)
                    .bahan(bahan)
                    .jumlah(item.getJumlah())
                    .build();

            resep.getListOfResepBahan().add(rb);
        }
    }

    private void calculateAndSetNutritionalValues(Resep resep) {
        double totalBiaya = 0, totalKalori = 0, totalProtein = 0, totalLemak = 0, totalKarbo = 0;
        int porsi = resep.getTargetPorsi();

        for (ResepBahan rb : resep.getListOfResepBahan()) {
            BahanBaku b = rb.getBahan();
            double qty = rb.getJumlah();
            totalBiaya += qty * b.getHargaPerSatuan();
            totalKalori += qty * b.getKaloriPerSatuan();
            totalProtein += qty * b.getProteinPerSatuan();
            totalLemak += qty * b.getLemakPerSatuan();
            totalKarbo += qty * b.getKarbohidratPerSatuan();
        }

        resep.setBiayaPerPorsi(totalBiaya / porsi);
        resep.setKaloriPerPorsi(totalKalori / porsi);
        resep.setProteinPerPorsi(totalProtein / porsi);
        resep.setLemakPerPorsi(totalLemak / porsi);
        resep.setKarbohidratPerPorsi(totalKarbo / porsi);

        KelompokSasaran ks = resep.getKelompokSasaran();
        double biaya = resep.getBiayaPerPorsi();
        double kalori = resep.getKaloriPerPorsi();
        double protein = resep.getProteinPerPorsi();
        double lemak = resep.getLemakPerPorsi();
        double karbo = resep.getKarbohidratPerPorsi();

        if (biaya > 13000.0) {
            resep.setStatus("Tidak Layak");
        } else if (kalori >= ks.getTargetKaloriMin() && kalori <= ks.getTargetKaloriMax() &&
                   protein >= ks.getTargetProteinMin() &&
                   lemak <= ks.getTargetLemakMax() &&
                   karbo >= ks.getTargetKarbohidratMin() && karbo <= ks.getTargetKarbohidratMax()) {
            resep.setStatus("Layak");
        } else {
            resep.setStatus("Perlu Revisi");
        }
    }

    private ResepResponse mapToResponse(Resep r) {
        List<ResepBahanResponse> items = r.getListOfResepBahan().stream()
                .map(rb -> ResepBahanResponse.builder()
                        .id(rb.getId())
                        .bahanId(rb.getBahan().getId())
                        .bahanNama(rb.getBahan().getNama())
                        .satuan(rb.getBahan().getSatuan())
                        .hargaPerSatuan(rb.getBahan().getHargaPerSatuan())
                        .jumlah(rb.getJumlah())
                        .hargaTotal(rb.getJumlah() * rb.getBahan().getHargaPerSatuan())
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
                .listOfResepBahan(items)
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}