package apap.ti._6.simbg_2406353250_be.dto.responses.sekolah;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Data sekolah milik SIMBG2 (tidak disimpan di database SIMBG1)
@JsonIgnoreProperties(ignoreUnknown = true)
public record SekolahResponse(
    String id,
    String namaSekolah,
    String jenjang,
    String statusMitra
) {}