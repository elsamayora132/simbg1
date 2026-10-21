package apap.ti._6.simbg_2406353250_be.controllers;

import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.CreateMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.UpdateStatusMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.MenuSiklusResponse;
import apap.ti._6.simbg_2406353250_be.services.menusiklus.MenuSiklusService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu-siklus")

public class MenuSiklusController {

    private final MenuSiklusService menuSiklusService;

    public MenuSiklusController(MenuSiklusService menuSiklusService) {
        this.menuSiklusService = menuSiklusService;
    }

    @GetMapping
    public BaseResponse<List<MenuSiklusResponse>> getAllMenuSiklus() {
        return BaseResponse.success(menuSiklusService.getAllMenuSiklus(), "Berhasil mengambil seluruh menu siklus");
    }

    @GetMapping("/{id}")
    public BaseResponse<MenuSiklusResponse> getMenuSiklusById(@PathVariable String id) {
        return BaseResponse.success(menuSiklusService.getMenuSiklusById(id), "Berhasil mengambil detail menu siklus");
    }

    @PostMapping
    public BaseResponse<MenuSiklusResponse> createMenuSiklus(@Valid @RequestBody CreateMenuSiklusRequest request) {
        return BaseResponse.success(menuSiklusService.createMenuSiklus(request), "Berhasil menambahkan jadwal menu siklus");
    }

    @PutMapping("/{id}/status")
    public BaseResponse<MenuSiklusResponse> updateStatusMenuSiklus(@PathVariable String id, @Valid @RequestBody UpdateStatusMenuSiklusRequest request) {
        return BaseResponse.success(menuSiklusService.updateStatusMenuSiklus(id, request), "Berhasil memperbarui status menu siklus");
    }

    @DeleteMapping("/{id}")
    public BaseResponse<Void> deleteMenuSiklus(@PathVariable String id) {
        menuSiklusService.softDeleteMenuSiklus(id);
        return BaseResponse.success(null, "Berhasil menghapus menu siklus");
    }
}