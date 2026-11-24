package apap.ti._6.simbg_2406353250_be.controllers;

import org.springframework.security.access.prepost.PreAuthorize;

import apap.ti._6.simbg_2406353250_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.kelompoksasaran.KelompokSasaranResponse;
import apap.ti._6.simbg_2406353250_be.services.kelompoksasaran.KelompokSasaranService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kelompok")

// Controller untuk mengelola data master Kelompok Sasaran
public class KelompokSasaranController {

    private final KelompokSasaranService kelompokSasaranService;

    public KelompokSasaranController(KelompokSasaranService kelompokSasaranService) {
        this.kelompokSasaranService = kelompokSasaranService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI','KEPALA_SPPG','PETUGAS_SPPG','KOORDINATOR_BGN')")
    public BaseResponse<List<KelompokSasaranResponse>> getAllKelompokSasaran() {
        return BaseResponse.success(kelompokSasaranService.getAllKelompokSasaran(), "Success");
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI','KEPALA_SPPG','PETUGAS_SPPG','KOORDINATOR_BGN')")
    public BaseResponse<KelompokSasaranResponse> getKelompokSasaranById(@PathVariable String id) {
        return BaseResponse.success(kelompokSasaranService.getKelompokSasaranById(id), "Success");
    }
}