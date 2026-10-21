package apap.ti._6.simbg_2406353250_be.dto.responses.home;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HomeResponse {
    private long jumlahBahanTersedia;
    private long jumlahResepLayak;
    private long jumlahMenuDisetujuiBulanBerjalan;
    private Double rataRataBiayaPerPorsi;
}