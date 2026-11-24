package apap.ti._6.simbg_2406353250_be.services.menusiklus;

import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.RekapPenerimaResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahTujuanResponse;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.UpdateSekolahTujuanRequest;

import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.CreateMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.ReviewMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.MenuSiklusResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.StatistikMenuResponse;
import apap.ti._6.simbg_2406353250_be.models.MenuSiklus;

import java.util.List;

public interface MenuSiklusService {
    List<MenuSiklusResponse> getAllMenuSiklus();
    List<MenuSiklus> getAllMenuSiklusEntity();
    MenuSiklusResponse getMenuSiklusById(String id);
    MenuSiklusResponse createMenuSiklus(CreateMenuSiklusRequest request);
    MenuSiklusResponse ajukanMenuSiklus(String id);
    MenuSiklusResponse reviewMenuSiklus(String id, ReviewMenuSiklusRequest request);
    void softDeleteMenuSiklus(String id);
    List<StatistikMenuResponse> getStatistik(String period, String year);

    // Integrasi dengan SIMBG2
    List<SekolahResponse> getDaftarSekolahAktif(String dapurId);
    RekapPenerimaResponse getRekapPenerima(String sekolahId);
    SekolahTujuanResponse updateSekolahTujuan(String id, UpdateSekolahTujuanRequest request);
}