package apap.ti._6.simbg_2406353250_be.controllers;

import apap.ti._6.simbg_2406353250_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.BahanBakuInternalResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.KebutuhanBahanResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.MenuSiklusInternalResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.NamaMenuResponse;
import apap.ti._6.simbg_2406353250_be.services.internal.InternalService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

// Endpoint khusus backend service lain (wajib X-API-KEY, divalidasi di ApiKeyFilter)
@RestController
@RequestMapping("/api/internal")
public class InternalController {

    private final InternalService internalService;

    public InternalController(InternalService internalService) {
        this.internalService = internalService;
    }

    @GetMapping("/menu-siklus/{id}")
    public BaseResponse<NamaMenuResponse> getNamaMenu(@PathVariable String id) {
        return BaseResponse.success(internalService.getNamaMenu(id), "Detail nama menu berhasil diambil");
    }

    @GetMapping("/bahan-baku")
    public BaseResponse<List<BahanBakuInternalResponse>> getDaftarBahanBaku(
            @RequestParam(required = false) String updatedSince) {
        return BaseResponse.success(internalService.getDaftarBahanBaku(updatedSince),
                "Daftar bahan baku berhasil diambil");
    }

    @GetMapping("/menu-siklus")
    public BaseResponse<List<MenuSiklusInternalResponse>> getDaftarMenuSiklus(
            @RequestParam String sekolahId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tanggal,
            @RequestParam String status) {
        return BaseResponse.success(internalService.getDaftarMenuSiklus(sekolahId, tanggal, status),
                "Daftar menu siklus berhasil diambil");
    }

    @GetMapping("/menu-siklus/{id}/kebutuhan-bahan")
    public BaseResponse<KebutuhanBahanResponse> getKebutuhanBahan(@PathVariable String id) {
        return BaseResponse.success(internalService.getKebutuhanBahan(id), "Kebutuhan bahan menu berhasil diambil");
    }
}
