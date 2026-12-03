package apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StatistikMenuResponse {
    private String label;
    private Integer jumlahMenu;
    private Double rataRataBiayaPerPorsi; // null jika tidak ada menu Disetujui
    private Double totalBiayaPerPorsi;    // jumlah biaya/porsi, dipakai FE untuk rata-rata total yang akurat
}