package apap.ti._6.simbg_2406353250_be.dto.responses.kelompoksasaran;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KelompokSasaranResponse {
    private String id;
    private String kode;
    private String nama;
    private Double targetKaloriMin;
    private Double targetKaloriMax;
    private Double targetProteinMin;
    private Double targetLemakMax;
    private Double targetKarbohidratMin;
    private Double targetKarbohidratMax;
}