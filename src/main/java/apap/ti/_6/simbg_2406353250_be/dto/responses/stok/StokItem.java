package apap.ti._6.simbg_2406353250_be.dto.responses.stok;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Stok layak per bahan dari SIMBG4 (tidak disimpan di SIMBG1)
@JsonIgnoreProperties(ignoreUnknown = true)
public record StokItem(String bahanBakuId, Double stokLayak, String kondisiStok) {
}
