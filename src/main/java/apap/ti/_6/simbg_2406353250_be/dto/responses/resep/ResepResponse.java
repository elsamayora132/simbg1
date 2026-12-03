package apap.ti._6.simbg_2406353250_be.dto.responses.resep;

import apap.ti._6.simbg_2406353250_be.dto.responses.resepbahan.ResepBahanResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ResepResponse {
    private String id;
    private String kelompokSasaranId;
    private String kelompokSasaranNama;
    private String namaMenu;
    private String waktuMakan;
    private String deskripsi;
    private Integer targetPorsi;
    private Double kaloriPerPorsi;
    private Double proteinPerPorsi;
    private Double lemakPerPorsi;
    private Double karbohidratPerPorsi;
    private Double biayaPerPorsi;
    private String status; // Layak, Perlu Revisi, Tidak Layak
    private Boolean dipakaiMenuDisetujui; // true jika dipakai MenuSiklus berstatus Disetujui
    private String dapurId;
    private String dibuatOleh;
    private List<ResepBahanResponse> listOfResepBahan;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}