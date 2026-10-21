package apap.ti._6.simbg_2406353250_be.services.menusiklus;

import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.CreateMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.UpdateStatusMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.MenuSiklusResponse;
import apap.ti._6.simbg_2406353250_be.models.MenuSiklus;

import java.util.List;

public interface MenuSiklusService {
    List<MenuSiklusResponse> getAllMenuSiklus();
    List<MenuSiklus> getAllMenuSiklusEntity();
    MenuSiklusResponse getMenuSiklusById(String id);
    MenuSiklusResponse createMenuSiklus(CreateMenuSiklusRequest request);
    MenuSiklusResponse updateStatusMenuSiklus(String id, UpdateStatusMenuSiklusRequest request);
    void softDeleteMenuSiklus(String id);
}