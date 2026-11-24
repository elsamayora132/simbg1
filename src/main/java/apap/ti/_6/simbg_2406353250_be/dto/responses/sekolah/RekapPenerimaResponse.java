package apap.ti._6.simbg_2406353250_be.dto.responses.sekolah;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RekapPenerimaResponse(
    String sekolahId,
    Long jumlahPenerimaAktif
) {}