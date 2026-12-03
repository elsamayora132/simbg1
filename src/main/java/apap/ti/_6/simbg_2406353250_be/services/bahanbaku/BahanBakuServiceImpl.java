package apap.ti._6.simbg_2406353250_be.services.bahanbaku;

import apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.CreateBahanBakuRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.bahanbaku.BahanBakuResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.exceptions.bahanbaku.BahanBakuNotFoundException;
import apap.ti._6.simbg_2406353250_be.models.BahanBaku;
import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepBahanRepository;
import apap.ti._6.simbg_2406353250_be.security.CurrentUser;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class BahanBakuServiceImpl implements BahanBakuService {

    private final BahanBakuRepository bahanBakuRepository;
    private final ResepBahanRepository resepBahanRepository;
    private final IdGeneratorService idGeneratorService;
    private final CurrentUser currentUser;

    private static final Set<String> KATEGORI_VALID = Set.of(
            "Karbohidrat", "Protein Hewani", "Protein Nabati", "Sayur", "Buah", "Lainnya");
    private static final Set<String> SATUAN_VALID = Set.of("GRAM", "MILILITER", "BUTIR", "BUNGKUS");

    public BahanBakuServiceImpl(BahanBakuRepository bahanBakuRepository,
                                ResepBahanRepository resepBahanRepository,
                                IdGeneratorService idGeneratorService,
                                CurrentUser currentUser) {
        this.bahanBakuRepository = bahanBakuRepository;
        this.resepBahanRepository = resepBahanRepository;
        this.idGeneratorService = idGeneratorService;
        this.currentUser = currentUser;
    }

    @Override
    public List<BahanBakuResponse> getAllBahanBaku() {
        // ADMIN dan KOORDINATOR_BGN melihat semua dapur; role lain hanya dapurnya sendiri
        List<BahanBaku> daftar = currentUser.isGlobal()
                ? bahanBakuRepository.findByDeletedAtIsNullOrderByIdAsc()
                : bahanBakuRepository.findByDeletedAtIsNullAndDapurIdOrderByIdAsc(currentUser.resolveDapurId(null));
        return daftar.stream()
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
                .orElseThrow(BahanBakuNotFoundException::new);
        currentUser.assertCanAccess(bahan.getDapurId());
        return mapToResponse(bahan);
    }

    @Override
    public BahanBakuResponse createBahanBaku(CreateBahanBakuRequest request) {
        // ADMIN wajib memilih dapur; role lain memakai dapurId dari token
        String dapurId = currentUser.resolveDapurId(request.getDapurId());

        validateNamaTidakKosong(request);

        // Validasi keunikan nama bahan baku untuk mencegah duplikasi
        if (bahanBakuRepository.existsByNamaIgnoreCase(request.getNama().trim())) {
            throw new ApiException("Nama bahan sudah digunakan", 400);
        }

        // Memastikan kategori, satuan, harga, dan kandungan gizi sesuai aturan bisnis
        validateAtribut(request);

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
                .dapurId(dapurId)
                .dibuatOleh(currentUser.id())
                .build();

        return mapToResponse(bahanBakuRepository.save(bahan));
    }

    @Override
    public BahanBakuResponse updateBahanBaku(String id, CreateBahanBakuRequest request) {
        BahanBaku bahan = bahanBakuRepository.findById(id)
                .orElseThrow(BahanBakuNotFoundException::new);

        currentUser.assertCanAccess(bahan.getDapurId());

        // Bahan nonaktif bersifat read-only
        if ("Nonaktif".equalsIgnoreCase(bahan.getStatus()) || bahan.getDeletedAt() != null) {
            throw new ApiException("Bahan nonaktif tidak dapat diubah", 400);
        }

        // Mencegah perubahan data jika bahan masih terikat pada resep aktif
        boolean isUsedInActiveResep = resepBahanRepository.existsByBahanIdAndResepStatusNot(id, "Nonaktif");
        if (isUsedInActiveResep) {
            throw new ApiException("Bahan tidak dapat diubah karena masih dipakai pada resep aktif", 400);
        }

        validateNamaTidakKosong(request);

        // Cek keunikan nama baru jika terdapat perubahan nama bahan baku
        if (!bahan.getNama().equalsIgnoreCase(request.getNama().trim()) && 
            bahanBakuRepository.existsByNamaIgnoreCase(request.getNama().trim())) {
            throw new ApiException("Nama bahan sudah digunakan", 400);
        }

        validateAtribut(request);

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
                .orElseThrow(BahanBakuNotFoundException::new);

        currentUser.assertCanAccess(bahan.getDapurId());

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

    private void validateNamaTidakKosong(CreateBahanBakuRequest request) {
        if (request.getNama() == null || request.getNama().trim().isEmpty()) {
            throw new ApiException("Nama bahan wajib diisi", 400);
        }
    }

    // Memvalidasi kategori, satuan, harga, dan nilai gizi sesuai urutan pada soal
    private void validateAtribut(CreateBahanBakuRequest request) {
        if (request.getKategori() == null || !KATEGORI_VALID.contains(request.getKategori())) {
            throw new ApiException("Kategori tidak valid", 400);
        }
        if (request.getSatuan() == null || !SATUAN_VALID.contains(request.getSatuan())) {
            throw new ApiException("Satuan tidak valid", 400);
        }
        if (request.getHargaPerSatuan() == null || request.getHargaPerSatuan() <= 0) {
            throw new ApiException("Harga per satuan harus lebih dari 0", 400);
        }

        double[] gizi = {
                nilaiAtauNol(request.getKaloriPerSatuan()),
                nilaiAtauNol(request.getProteinPerSatuan()),
                nilaiAtauNol(request.getLemakPerSatuan()),
                nilaiAtauNol(request.getKarbohidratPerSatuan())
        };
        boolean adaNegatif = Arrays.stream(gizi).anyMatch(v -> v < 0);
        boolean semuaNol = Arrays.stream(gizi).allMatch(v -> v == 0);
        if (adaNegatif || semuaNol) {
            throw new ApiException("Nilai gizi tidak boleh negatif dan minimal salah satu harus lebih dari 0", 400);
        }
    }

    private double nilaiAtauNol(Double nilai) {
        return nilai != null ? nilai : 0.0;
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
                .dapurId(b.getDapurId())
                .build();
    }
}