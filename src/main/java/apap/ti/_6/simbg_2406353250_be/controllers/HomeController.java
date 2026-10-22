package apap.ti._6.simbg_2406353250_be.controllers;

import apap.ti._6.simbg_2406353250_be.dto.responses.BaseResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.home.HomeResponse;
import apap.ti._6.simbg_2406353250_be.services.home.HomeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/home")

// Controller untuk menangani endpoint halaman utama
public class HomeController {

    private final HomeService homeService;

    public HomeController(HomeService homeService) {
        this.homeService = homeService;
    }

    @GetMapping
    public BaseResponse<HomeResponse> getDashboardSummary() {
        return BaseResponse.success(homeService.getDashboardSummary(), "Success");
    }
}