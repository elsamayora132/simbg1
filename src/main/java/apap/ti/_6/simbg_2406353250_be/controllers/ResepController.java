package apap.ti._6.simbg_2406353250_be.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import apap.ti._6.simbg_2406353250_be.dto.requests.resep.CreateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resep.UpdateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.UpdateResepBahanRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.resep.ResepResponse;
import apap.ti._6.simbg_2406353250_be.services.resep.ResepService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
// Controller untuk mengelola entitas Resep beserta komposisi Bahan Baku terkait
@RestController
@RequestMapping("/api/resep")
public class ResepController {

    private final ResepService resepService;

    public ResepController(ResepService resepService) {
        this.resepService = resepService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI','KEPALA_SPPG')")
    public BaseResponse<List<ResepResponse>> getAllResep() {
        return BaseResponse.success(resepService.getAllResep(), "Success");
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI','KEPALA_SPPG')")
    public BaseResponse<ResepResponse> getResepById(@PathVariable String id) {
        return BaseResponse.success(resepService.getResepById(id), "Success");
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI')")
    public BaseResponse<ResepResponse> createResep(@Valid @RequestBody CreateResepRequest request) {
        return BaseResponse.success(resepService.createResep(request), "Success");
    }

    // Sesuai soal TI: PUT /resep/update, id resep dikirim pada body
    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI')")
    public BaseResponse<ResepResponse> updateResep(@Valid @RequestBody UpdateResepRequest request) {
        return BaseResponse.success(resepService.updateResep(request.getId(), request), "Success");
    }

    // Sesuai soal TI: PUT /resep/update-bahan, id resep dikirim pada body
    @PutMapping("/update-bahan")
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI')")
    public BaseResponse<ResepResponse> updateResepBahan(@Valid @RequestBody UpdateResepBahanRequest request) {
        return BaseResponse.success(resepService.updateResepBahan(request.getId(), request), "Success");
    }

    @DeleteMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI')")
    public BaseResponse<Void> deleteResep(@PathVariable String id) {
        resepService.softDeleteResep(id);
        return BaseResponse.success(null, "Success");
    }
}