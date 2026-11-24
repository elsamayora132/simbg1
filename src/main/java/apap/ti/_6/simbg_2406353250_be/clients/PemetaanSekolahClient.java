package apap.ti._6.simbg_2406353250_be.clients;

import java.util.Set;

// Client ke endpoint internal SIMBG3 untuk pemetaan sekolah ke dapur.
// Jika SIMBG3 tidak tersedia, implementasi melempar ApiException 503.
public interface PemetaanSekolahClient {
    // ID sekolah yang dipetakan ke dapur tertentu
    Set<String> getSekolahIdByDapur(String dapurId);

    // Apakah sekolah dipetakan ke dapur tersebut
    boolean isDipetakan(String dapurId, String sekolahId);
}
