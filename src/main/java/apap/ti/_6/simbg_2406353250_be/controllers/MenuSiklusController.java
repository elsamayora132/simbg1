package apap.ti._6.simbg_2406353250_be.controllers;

import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.AjukanMenuSiklusRequest;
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
    public BaseResponse<List<MenuSiklusResponse>> getAllMenuSiklus() {
        return BaseResponse.success(menuSiklusService.getAllMenuSiklus(), "Success");
    }

    @GetMapping("/statistik")
    public BaseResponse<List<StatistikMenuResponse>> getStatistik(
            @RequestParam(required = false) String period,
            @RequestParam(required = false) String year) {
        return BaseResponse.success(menuSiklusService.getStatistik(period, year), "Success");
    }

    @GetMapping("/{id}")
    public BaseResponse<MenuSiklusResponse> getMenuSiklusById(@PathVariable String id) {
        return BaseResponse.success(menuSiklusService.getMenuSiklusById(id), "Success");
    }

    @PostMapping("/create")
    public BaseResponse<MenuSiklusResponse> createMenuSiklus(@Valid @RequestBody CreateMenuSiklusRequest request) {
        return BaseResponse.success(menuSiklusService.createMenuSiklus(request), "Success");
    }

    @PutMapping("/ajukan")
    public BaseResponse<MenuSiklusResponse> ajukan(@Valid @RequestBody AjukanMenuSiklusRequest request) {
        return BaseResponse.success(menuSiklusService.ajukanMenuSiklus(request.getId()), "Success");
    }

    @PutMapping("/review")
    public BaseResponse<MenuSiklusResponse> review(@Valid @RequestBody ReviewMenuSiklusRequest request) {
        return BaseResponse.success(menuSiklusService.reviewMenuSiklus(request.getId(), request), "Success");
    }

    @DeleteMapping("/{id}/delete")
    public BaseResponse<Void> deleteMenuSiklus(@PathVariable String id) {
        menuSiklusService.softDeleteMenuSiklus(id);
        return BaseResponse.success(null, "Success");
    }
}