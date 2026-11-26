package apap.ti._6.simbg_2406353250_be.controllers;

import apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.CreateBahanBakuRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.UpdateBahanBakuRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.bahanbaku.BahanBakuResponse;
import apap.ti._6.simbg_2406353250_be.services.bahanbaku.BahanBakuService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Controller untuk mengelola seluruh transaksi REST API data Bahan Baku
@RestController
@RequestMapping("/api/bahan-baku")
public class BahanBakuController {

    private final BahanBakuService bahanBakuService;

    public BahanBakuController(BahanBakuService bahanBakuService) {
        this.bahanBakuService = bahanBakuService;
    }

    // Daftar: semua role yang punya akses ke MBG1
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'AHLI_GIZI', 'KEPALA_SPPG', 'PETUGAS_SPPG', 'KOORDINATOR_BGN')")
    public BaseResponse<List<BahanBakuResponse>> getAllBahanBaku() {
        return BaseResponse.success(bahanBakuService.getAllBahanBaku(), "Success");
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS_SPPG', 'AHLI_GIZI')")
    public BaseResponse<BahanBakuResponse> getBahanBakuById(@PathVariable String id) {
        return BaseResponse.success(bahanBakuService.getBahanBakuById(id), "Success");
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS_SPPG')")
    public BaseResponse<BahanBakuResponse> createBahanBaku(@Valid @RequestBody CreateBahanBakuRequest request) {
        return BaseResponse.success(bahanBakuService.createBahanBaku(request), "Success");
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS_SPPG')")
    public BaseResponse<BahanBakuResponse> updateBahanBaku(@Valid @RequestBody UpdateBahanBakuRequest request) {
        return BaseResponse.success(bahanBakuService.updateBahanBaku(request.getId(), request), "Success");
    }

    @DeleteMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS_SPPG')")
    public BaseResponse<Void> deleteBahanBaku(@PathVariable String id) {
        bahanBakuService.softDeleteBahanBaku(id);
        return BaseResponse.success(null, "Berhasil menonaktifkan bahan baku");
    }
}