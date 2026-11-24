package apap.ti._6.simbg_2406353250_be.dto.responses.internal;

import java.time.LocalDate;

public record MenuSiklusInternalResponse(
        String id, String resepId, String namaMenu, LocalDate tanggal,
        String sekolahId, Integer targetPenerima, String status) {
}
