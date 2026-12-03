package apap.ti._6.simbg_2406353250_be.services;

import apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.CreateBahanBakuRequest;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.exceptions.bahanbaku.BahanBakuNotFoundException;
import apap.ti._6.simbg_2406353250_be.models.BahanBaku;
import apap.ti._6.simbg_2406353250_be.repo.BahanBakuRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepBahanRepository;
import apap.ti._6.simbg_2406353250_be.security.CurrentUser;
import apap.ti._6.simbg_2406353250_be.services.bahanbaku.BahanBakuServiceImpl;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BahanBakuServiceEdgeCasesTest {

    @Mock BahanBakuRepository bahanRepo;
    @Mock ResepBahanRepository resepBahanRepo;
    @Mock IdGeneratorService idGenerator;
    @Mock CurrentUser currentUser;
    @InjectMocks BahanBakuServiceImpl service;

    private BahanBaku bahan;
    private CreateBahanBakuRequest request;

    @BeforeEach
    void setUp() {
        bahan = BahanBaku.builder().id("BHN0001").nama("Ayam")
                .kategori("Protein Hewani").satuan("GRAM")
                .hargaPerSatuan(5000d).kaloriPerSatuan(100d)
                .proteinPerSatuan(20d).lemakPerSatuan(5d)
                .karbohidratPerSatuan(0d).status("Tersedia")
                .dapurId("DPR0001").dibuatOleh("USR0001").build();

        request = validRequest();
        lenient().when(currentUser.isGlobal()).thenReturn(true);
        lenient().when(currentUser.resolveDapurId(any())).thenReturn("DPR0001");
        lenient().when(currentUser.id()).thenReturn("USR0001");
        lenient().when(currentUser.canAccess(anyString())).thenReturn(true);
    }

    private CreateBahanBakuRequest validRequest() {
        CreateBahanBakuRequest r = new CreateBahanBakuRequest();
        r.setNama("Ayam");
        r.setKategori("Protein Hewani");
        r.setSatuan("GRAM");
        r.setHargaPerSatuan(5000d);
        r.setKaloriPerSatuan(100d);
        r.setProteinPerSatuan(20d);
        r.setLemakPerSatuan(5d);
        r.setKarbohidratPerSatuan(0d);
        return r;
    }

    @Test
    void getAllForNonGlobalUserUsesOwnKitchen() {
        when(currentUser.isGlobal()).thenReturn(false);
        when(currentUser.resolveDapurId(null)).thenReturn("DPR0001");
        when(bahanRepo.findByDeletedAtIsNullAndDapurIdOrderByIdAsc("DPR0001"))
                .thenReturn(List.of(bahan));

        assertEquals(1, service.getAllBahanBaku().size());
        verify(bahanRepo).findByDeletedAtIsNullAndDapurIdOrderByIdAsc("DPR0001");
        verify(bahanRepo, never()).findByDeletedAtIsNullOrderByIdAsc();
    }

    @Test
    void getAllEntityReturnsRepositoryEntities() {
        when(bahanRepo.findByDeletedAtIsNullOrderByIdAsc()).thenReturn(List.of(bahan));
        assertEquals(List.of(bahan), service.getAllBahanBakuEntity());
    }

    @Test
    void createRejectsBlankName() {
        request.setNama("  ");
        ApiException ex = assertThrows(ApiException.class, () -> service.createBahanBaku(request));
        assertEquals("Nama bahan wajib diisi", ex.getMessage());
        verify(bahanRepo, never()).save(any());
    }

    @Test
    void createRejectsInvalidCategory() {
        request.setKategori("Tidak dikenal");
        assertEquals("Kategori tidak valid",
                assertThrows(ApiException.class, () -> service.createBahanBaku(request)).getMessage());
    }

    @Test
    void createRejectsInvalidUnit() {
        request.setSatuan("KILOGRAM");
        assertEquals("Satuan tidak valid",
                assertThrows(ApiException.class, () -> service.createBahanBaku(request)).getMessage());
    }

    @Test
    void createRejectsNullOrNonPositivePrice() {
        request.setHargaPerSatuan(null);
        assertEquals("Harga per satuan harus lebih dari 0",
                assertThrows(ApiException.class, () -> service.createBahanBaku(request)).getMessage());

        request.setHargaPerSatuan(0d);
        assertEquals("Harga per satuan harus lebih dari 0",
                assertThrows(ApiException.class, () -> service.createBahanBaku(request)).getMessage());
    }

    @Test
    void createRejectsNegativeNutrition() {
        request.setProteinPerSatuan(-1d);
        assertTrue(assertThrows(ApiException.class, () -> service.createBahanBaku(request))
                .getMessage().contains("Nilai gizi"));
    }

    @Test
    void createRejectsAllZeroNutrition() {
        request.setKaloriPerSatuan(0d);
        request.setProteinPerSatuan(0d);
        request.setLemakPerSatuan(0d);
        request.setKarbohidratPerSatuan(0d);
        assertTrue(assertThrows(ApiException.class, () -> service.createBahanBaku(request))
                .getMessage().contains("Nilai gizi"));
    }

    @Test
    void updateRejectsMissingIngredient() {
        when(bahanRepo.findById("MISSING")).thenReturn(Optional.empty());
        assertThrows(BahanBakuNotFoundException.class, () -> service.updateBahanBaku("MISSING", request));
    }

    @Test
    void updateRejectsInactiveIngredient() {
        bahan.setStatus("Nonaktif");
        when(bahanRepo.findById("BHN0001")).thenReturn(Optional.of(bahan));
        assertEquals("Bahan nonaktif tidak dapat diubah",
                assertThrows(ApiException.class, () -> service.updateBahanBaku("BHN0001", request)).getMessage());
    }

    @Test
    void updateRejectsIngredientUsedByActiveRecipe() {
        when(bahanRepo.findById("BHN0001")).thenReturn(Optional.of(bahan));
        when(resepBahanRepo.existsByBahanIdAndResepStatusNot("BHN0001", "Nonaktif")).thenReturn(true);
        assertTrue(assertThrows(ApiException.class, () -> service.updateBahanBaku("BHN0001", request))
                .getMessage().contains("masih dipakai"));
    }

    @Test
    void updateRejectsDuplicateChangedName() {
        request.setNama("Daging Sapi");
        when(bahanRepo.findById("BHN0001")).thenReturn(Optional.of(bahan));
        when(resepBahanRepo.existsByBahanIdAndResepStatusNot("BHN0001", "Nonaktif")).thenReturn(false);
        when(bahanRepo.existsByNamaIgnoreCase("Daging Sapi")).thenReturn(true);
        assertEquals("Nama bahan sudah digunakan",
                assertThrows(ApiException.class, () -> service.updateBahanBaku("BHN0001", request)).getMessage());
    }

    @Test
    void updateSuccessfulMapsUpdatedFields() {
        request.setNama(" Ayam Fillet ");
        when(bahanRepo.findById("BHN0001")).thenReturn(Optional.of(bahan));
        when(resepBahanRepo.existsByBahanIdAndResepStatusNot("BHN0001", "Nonaktif")).thenReturn(false);
        when(bahanRepo.save(any(BahanBaku.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = service.updateBahanBaku("BHN0001", request);

        assertEquals("Ayam Fillet", result.getNama());
        assertEquals("Protein Hewani", result.getKategori());
        verify(bahanRepo).save(bahan);
    }

    @Test
    void softDeleteRejectsMissingIngredient() {
        when(bahanRepo.findById("MISSING")).thenReturn(Optional.empty());
        assertThrows(BahanBakuNotFoundException.class, () -> service.softDeleteBahanBaku("MISSING"));
    }

    @Test
    void softDeleteRejectsAlreadyInactiveIngredient() {
        bahan.setStatus("Nonaktif");
        when(bahanRepo.findById("BHN0001")).thenReturn(Optional.of(bahan));
        assertEquals("Bahan sudah nonaktif",
                assertThrows(ApiException.class, () -> service.softDeleteBahanBaku("BHN0001")).getMessage());
    }

    @Test
    void softDeleteRejectsIngredientUsedByActiveRecipe() {
        when(bahanRepo.findById("BHN0001")).thenReturn(Optional.of(bahan));
        when(resepBahanRepo.existsByBahanIdAndResepStatusNot("BHN0001", "Nonaktif")).thenReturn(true);
        assertTrue(assertThrows(ApiException.class, () -> service.softDeleteBahanBaku("BHN0001"))
                .getMessage().contains("masih dipakai"));
    }

    @Test
    void getDetailRejectsAccessOutsideKitchen() {
        when(bahanRepo.findById("BHN0001")).thenReturn(Optional.of(bahan));
        doThrow(new ApiException("Akses ditolak untuk peran Anda", 403))
                .when(currentUser).assertCanAccess("DPR0001");
        assertEquals("Akses ditolak untuk peran Anda",
                assertThrows(ApiException.class, () -> service.getBahanBakuById("BHN0001")).getMessage());
    }

    @Test
    void createRejectsMissingCategoryAndUnit() {
        request.setKategori(null);
        assertEquals("Kategori tidak valid",
                assertThrows(ApiException.class, () -> service.createBahanBaku(request)).getMessage());

        request.setKategori("Protein Hewani");
        request.setSatuan(null);
        assertEquals("Satuan tidak valid",
                assertThrows(ApiException.class, () -> service.createBahanBaku(request)).getMessage());
    }

    @Test
    void createRejectsAllNutritionValuesMissing() {
        request.setKaloriPerSatuan(null);
        request.setProteinPerSatuan(null);
        request.setLemakPerSatuan(null);
        request.setKarbohidratPerSatuan(null);
        assertTrue(assertThrows(ApiException.class, () -> service.createBahanBaku(request))
                .getMessage().contains("Nilai gizi"));
    }

    @Test
    void updateRejectsDeletedIngredient() {
        bahan.setDeletedAt(java.time.LocalDateTime.now());
        when(bahanRepo.findById("BHN0001")).thenReturn(Optional.of(bahan));
        assertEquals("Bahan nonaktif tidak dapat diubah",
                assertThrows(ApiException.class, () -> service.updateBahanBaku("BHN0001", request)).getMessage());
    }

    @Test
    void softDeleteRejectsAlreadyDeletedIngredient() {
        bahan.setDeletedAt(java.time.LocalDateTime.now());
        when(bahanRepo.findById("BHN0001")).thenReturn(Optional.of(bahan));
        assertEquals("Bahan sudah nonaktif",
                assertThrows(ApiException.class, () -> service.softDeleteBahanBaku("BHN0001")).getMessage());
    }

}
