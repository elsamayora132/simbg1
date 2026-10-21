package apap.ti._6.simbg_2406353250_be.dto.responses.resepbahan;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResepBahanResponse {
    private String id;
    private String bahanId;
    private String bahanNama;
    private String satuan;
    private Double hargaPerSatuan;
    private Double jumlah;
    private Double hargaTotal;
}