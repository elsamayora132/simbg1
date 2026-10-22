package apap.ti._6.simbg_2406353250_be.services.bahanbaku;

import apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.CreateBahanBakuRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.bahanbaku.BahanBakuResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.exceptions.bahanbaku.BahanBakuNotFoundException;
import apap.ti._6.simbg_2406353250_be.models.BahanBaku;
import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepBahanRepository;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BahanBakuServiceImpl implements BahanBakuService {

    private final BahanBakuRepository bahanBakuRepository;
    private final ResepBahanRepository resepBahanRepository;
    private final IdGeneratorService idGeneratorService;

    public BahanBakuServiceImpl(BahanBakuRepository bahanBakuRepository,
                                ResepBahanRepository resepBahanRepository,
                                IdGeneratorService idGeneratorService) {
        this.bahanBakuRepository = bahanBakuRepository;
        this.resepBahanRepository = resepBahanRepository;
        this.idGeneratorService = idGeneratorService;
    }

    @Override
    public List<BahanBakuResponse> getAllBahanBaku() {
        return bahanBakuRepository.findByDeletedAtIsNullOrderByIdAsc().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<BahanBaku> getAllBahanBakuEntity() {
        return bahanBakuRepository.findByDeletedAtIsNullOrderByIdAsc();
    }

    @Override
    public BahanBakuResponse getBahanBakuById(String id) {
        BahanBaku bahan = bahanBakuRepository.findById(id)
                .orElseThrow(() -> new BahanBakuNotFoundException(id));
        return mapToResponse(bahan);
    }

    @Override
    public BahanBakuResponse createBahanBaku(CreateBahanBakuRequest request) {
        // Validasi keunikan nama bahan baku untuk mencegah duplikasi
        if (bahanBakuRepository.existsByNamaIgnoreCase(request.getNama().trim())) {
            throw new ApiException("Nama bahan sudah digunakan", 400);
        }

        // Memastikan kelayakan kandungan gizi sesuai aturan bisnis
        validateNilaiGizi(request);

        BahanBaku bahan = BahanBaku.builder()
                .id(idGeneratorService.generateBahanBakuId())
                .nama(request.getNama().trim())
                .kategori(request.getKategori())
                .satuan(request.getSatuan())
                .hargaPerSatuan(request.getHargaPerSatuan())
                .kaloriPerSatuan(request.getKaloriPerSatuan())
                .proteinPerSatuan(request.getProteinPerSatuan())
                .lemakPerSatuan(request.getLemakPerSatuan())
                .karbohidratPerSatuan(request.getKarbohidratPerSatuan())
                .status("Tersedia")
                .build();

        return mapToResponse(bahanBakuRepository.save(bahan));
    }

    @Override
    public BahanBakuResponse updateBahanBaku(String id, CreateBahanBakuRequest request) {
        BahanBaku bahan = bahanBakuRepository.findById(id)
                .orElseThrow(() -> new BahanBakuNotFoundException(id));

        // Mencegah perubahan data jika bahan masih terikat pada resep aktif
        boolean isUsedInActiveResep = resepBahanRepository.existsByBahanIdAndResepStatusNot(id, "Nonaktif");
        if (isUsedInActiveResep) {
            throw new ApiException("Bahan tidak dapat diubah karena masih dipakai pada resep aktif", 400);
        }

        // Cek keunikan nama baru jika terdapat perubahan nama bahan baku
        if (!bahan.getNama().equalsIgnoreCase(request.getNama().trim()) && 
            bahanBakuRepository.existsByNamaIgnoreCase(request.getNama().trim())) {
            throw new ApiException("Nama bahan sudah digunakan", 400);
        }

        validateNilaiGizi(request);

        bahan.setNama(request.getNama().trim());
        bahan.setKategori(request.getKategori());
        bahan.setSatuan(request.getSatuan());
        bahan.setHargaPerSatuan(request.getHargaPerSatuan());
        bahan.setKaloriPerSatuan(request.getKaloriPerSatuan());
        bahan.setProteinPerSatuan(request.getProteinPerSatuan());
        bahan.setLemakPerSatuan(request.getLemakPerSatuan());
        bahan.setKarbohidratPerSatuan(request.getKarbohidratPerSatuan());

        return mapToResponse(bahanBakuRepository.save(bahan));
    }

    @Override
    public BahanBakuResponse softDeleteBahanBaku(String id) {
        BahanBaku bahan = bahanBakuRepository.findById(id)
                .orElseThrow(() -> new ApiException("Bahan baku tidak ditemukan", 404));

        if ("Nonaktif".equalsIgnoreCase(bahan.getStatus()) || bahan.getDeletedAt() != null) {
            throw new ApiException("Bahan sudah nonaktif", 400);
        }

        // Mencegah penonaktifan jika bahan masih digunakan oleh resep aktif
        boolean isUsedInActiveResep = resepBahanRepository.existsByBahanIdAndResepStatusNot(id, "Nonaktif");
        if (isUsedInActiveResep) {
            throw new ApiException("Bahan tidak dapat dinonaktifkan karena masih dipakai pada resep aktif", 400);
        }

        // Menandai status nonaktif dan memcatat waktu pemutakhiran soft delete
        bahan.setStatus("Nonaktif");
        bahan.setDeletedAt(LocalDateTime.now());
        return mapToResponse(bahanBakuRepository.save(bahan));
    }

    // Memastikan minimal salah satu nilai gizi bernilai positif
    private void validateNilaiGizi(CreateBahanBakuRequest request) {
        double kalori = request.getKaloriPerSatuan() != null ? request.getKaloriPerSatuan() : 0;
        double protein = request.getProteinPerSatuan() != null ? request.getProteinPerSatuan() : 0;
        double lemak = request.getLemakPerSatuan() != null ? request.getLemakPerSatuan() : 0;
        double karbo = request.getKarbohidratPerSatuan() != null ? request.getKarbohidratPerSatuan() : 0;

        if (kalori == 0 && protein == 0 && lemak == 0 && karbo == 0) {
            throw new ApiException("Nilai gizi tidak boleh negatif dan minimal salah satu harus lebih dari 0", 400);
        }
    }

    // Memetakan entitas BahanBaku ke DTO BahanBakuResponse
    private BahanBakuResponse mapToResponse(BahanBaku b) {
        return BahanBakuResponse.builder()
                .id(b.getId())
                .nama(b.getNama())
                .kategori(b.getKategori())
                .satuan(b.getSatuan())
                .hargaPerSatuan(b.getHargaPerSatuan())
                .kaloriPerSatuan(b.getKaloriPerSatuan())
                .proteinPerSatuan(b.getProteinPerSatuan())
                .lemakPerSatuan(b.getLemakPerSatuan())
                .karbohidratPerSatuan(b.getKarbohidratPerSatuan())
                .status(b.getStatus())
                .createdAt(b.getCreatedAt())
                .updatedAt(b.getUpdatedAt())
                .build();
    }
}