package apap.ti._6.simbg_2406353250_be.clients;

import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.RekapPenerimaResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahResponse;

import java.util.List;
import java.util.Optional;

// Client ke endpoint internal SIMBG2. Dibuat sebagai interface agar mudah di-mock pada unit test.
// Jika SIMBG2 tidak tersedia, implementasi melempar ApiException 503.
public interface SekolahClient {
    List<SekolahResponse> getAllSekolah();
    Optional<SekolahResponse> getSekolahById(String sekolahId);
    Optional<RekapPenerimaResponse> getRekapPenerima(String sekolahId);
}
