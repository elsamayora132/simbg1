package apap.ti._6.simbg_2406353250_be.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.UpdateSekolahTujuanRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.RekapPenerimaResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahTujuanResponse;

import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.CreateMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.ReviewMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.MenuSiklusResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.StatistikMenuResponse;
import apap.ti._6.simbg_2406353250_be.services.menusiklus.MenuSiklusService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")

// Controller untuk mengelola seluruh siklus hidup dan statistik Menu Siklus
public class MenuSiklusController {

    private final MenuSiklusService menuSiklusService;

    public MenuSiklusController(MenuSiklusService menuSiklusService) {
        this.menuSiklusService = menuSiklusService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI','KEPALA_SPPG','PETUGAS_SPPG')")
    public BaseResponse<List<MenuSiklusResponse>> getAllMenuSiklus() {
        return BaseResponse.success(menuSiklusService.getAllMenuSiklus(), "Success");
    }

    @GetMapping("/statistik")
    @PreAuthorize("hasAnyRole('ADMIN','KEPALA_SPPG','KOORDINATOR_BGN')")
    public BaseResponse<List<StatistikMenuResponse>> getStatistik(
            @RequestParam(required = false) String period,
            @RequestParam(required = false) String year) {
        return BaseResponse.success(menuSiklusService.getStatistik(period, year), "Success");
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI','KEPALA_SPPG','PETUGAS_SPPG')")
    public BaseResponse<MenuSiklusResponse> getMenuSiklusById(@PathVariable String id) {
        return BaseResponse.success(menuSiklusService.getMenuSiklusById(id), "Success");
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI')")
    public BaseResponse<MenuSiklusResponse> createMenuSiklus(@Valid @RequestBody CreateMenuSiklusRequest request) {
        return BaseResponse.success(menuSiklusService.createMenuSiklus(request), "Success");
    }

    @PutMapping("/{id}/ajukan")
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI')")
    public BaseResponse<MenuSiklusResponse> ajukan(@PathVariable String id) {
        return BaseResponse.success(menuSiklusService.ajukanMenuSiklus(id), "Success");
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasAnyRole('ADMIN','KEPALA_SPPG')")
    public BaseResponse<MenuSiklusResponse> review(@PathVariable String id,
                                                   @Valid @RequestBody ReviewMenuSiklusRequest request) {
        return BaseResponse.success(menuSiklusService.reviewMenuSiklus(id, request), "Success");
    }

    @DeleteMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN','KEPALA_SPPG','AHLI_GIZI')")
    public BaseResponse<Void> deleteMenuSiklus(@PathVariable String id) {
        menuSiklusService.softDeleteMenuSiklus(id);
        return BaseResponse.success(null, "Success");
    }
    // ---- Integrasi dengan SIMBG2 ----

    @GetMapping("/sekolah")
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI','KEPALA_SPPG')")
    public BaseResponse<List<SekolahResponse>> getDaftarSekolah(@RequestParam(required = false) String dapurId) {
        return BaseResponse.success(menuSiklusService.getDaftarSekolahAktif(dapurId), "Daftar sekolah berhasil diambil");
    }

    @GetMapping("/sekolah/{sekolahId}/rekap-penerima")
    @PreAuthorize("hasAnyRole('ADMIN','AHLI_GIZI')")
    public BaseResponse<RekapPenerimaResponse> getRekapPenerima(@PathVariable String sekolahId) {
        return BaseResponse.success(menuSiklusService.getRekapPenerima(sekolahId), "Rekap penerima Aktif berhasil diambil");
    }

    @PutMapping("/{id}/sekolah-tujuan")
    @PreAuthorize("hasAnyRole('ADMIN','KEPALA_SPPG')")
    public BaseResponse<SekolahTujuanResponse> updateSekolahTujuan(@PathVariable String id,
                                                                   @Valid @RequestBody UpdateSekolahTujuanRequest request) {
        return BaseResponse.success(menuSiklusService.updateSekolahTujuan(id, request), "Sekolah tujuan berhasil diperbarui");
    }
}
