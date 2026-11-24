package apap.ti._6.simbg_2406353250_be.dto.responses.sekolah;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Pembungkus BaseResponse dari service lain saat dibaca oleh client
@JsonIgnoreProperties(ignoreUnknown = true)
public record ExternalResponse<T>(Integer status, String message, T data) {
}
