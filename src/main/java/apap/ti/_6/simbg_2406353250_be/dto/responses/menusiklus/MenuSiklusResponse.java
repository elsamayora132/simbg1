package apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MenuSiklusResponse {
    private String id;
    private String kelompokSasaranId;
    private String kelompokSasaranNama;
    private String resepId;
    private String resepNamaMenu;
    private LocalDate tanggal;
    private Integer targetPenerima;
    private Double estimasiBiayaTotal;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}