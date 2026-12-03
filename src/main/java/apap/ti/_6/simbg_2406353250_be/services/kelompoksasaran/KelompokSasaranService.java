package apap.ti._6.simbg_2406353250_be.services.kelompoksasaran;

import apap.ti._6.simbg_2406353250_be.dto.responses.kelompoksasaran.KelompokSasaranResponse;

import java.util.List;

public interface KelompokSasaranService {
    List<KelompokSasaranResponse> getAllKelompokSasaran();
    KelompokSasaranResponse getKelompokSasaranById(String id);
}