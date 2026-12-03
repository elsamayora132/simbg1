package apap.ti._6.simbg_2406353250_be.services.internal;

import apap.ti._6.simbg_2406353250_be.dto.responses.internal.BahanBakuInternalResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.KebutuhanBahanResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.MenuSiklusInternalResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.internal.NamaMenuResponse;

import java.time.LocalDate;
import java.util.List;

// Data yang disediakan SIMBG1 untuk backend service lain (endpoint /api/internal/**)
public interface InternalService {

    // PBI-BE-MBG1-25: nama menu untuk SIMBG2
    NamaMenuResponse getNamaMenu(String id);

    // PBI-BE-MBG1-27: daftar bahan baku untuk SIMBG4, updatedSince bersifat opsional
    List<BahanBakuInternalResponse> getDaftarBahanBaku(String updatedSince);

    // PBI-BE-MBG1-28: menu siklus per sekolah, tanggal, dan status untuk SIMBG3 dan SIMBG4
    List<MenuSiklusInternalResponse> getDaftarMenuSiklus(String sekolahId, LocalDate tanggal, String status);

    // PBI-BE-MBG1-29: kebutuhan bahan satu menu siklus untuk SIMBG4
    KebutuhanBahanResponse getKebutuhanBahan(String id);
}
