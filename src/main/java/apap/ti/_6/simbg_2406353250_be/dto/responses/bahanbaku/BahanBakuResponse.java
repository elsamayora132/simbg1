package apap.ti._6.simbg_2406353250_be.dto.responses.bahanbaku;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BahanBakuResponse {
    private String id;
    private String nama;
    private String kategori;
    private String satuan;
    private Double hargaPerSatuan;
    private Double kaloriPerSatuan;
    private Double proteinPerSatuan;
    private Double lemakPerSatuan;
    private Double karbohidratPerSatuan;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String dapurId;
}