package apap.ti._6.simbg_2406353250_be.controllers;

import apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.CreateBahanBakuRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.UpdateBahanBakuRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.bahanbaku.BahanBakuResponse;
import apap.ti._6.simbg_2406353250_be.services.bahanbaku.BahanBakuService;
import jakarta.validation.Valid;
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

    @GetMapping
    public BaseResponse<List<BahanBakuResponse>> getAllBahanBaku() {
        return BaseResponse.success(bahanBakuService.getAllBahanBaku(), "Success");
    }

    @GetMapping("/{id}")
    public BaseResponse<BahanBakuResponse> getBahanBakuById(@PathVariable String id) {
        return BaseResponse.success(bahanBakuService.getBahanBakuById(id), "Success");
    }

    @PostMapping("/create")
    public BaseResponse<BahanBakuResponse> createBahanBaku(@RequestBody CreateBahanBakuRequest request) {
        return BaseResponse.success(bahanBakuService.createBahanBaku(request), "Success");
    }

    @PutMapping("/update")
    public BaseResponse<BahanBakuResponse> updateBahanBaku(@Valid @RequestBody UpdateBahanBakuRequest request) {
        return BaseResponse.success(bahanBakuService.updateBahanBaku(request.getId(), request), "Success");
    }

    @DeleteMapping("/{id}/delete")
    public BaseResponse<Void> deleteBahanBaku(@PathVariable String id) {
        bahanBakuService.softDeleteBahanBaku(id);
        return BaseResponse.success(null, "Berhasil menonaktifkan bahan baku");
    }
}