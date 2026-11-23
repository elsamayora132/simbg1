package apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
// Validasi field dilakukan di BahanBakuServiceImpl agar urutan dan pesan error sesuai soal
public class CreateBahanBakuRequest {

    private String nama;

    private String kategori;

    private String satuan;

    private Double hargaPerSatuan;

    private Double kaloriPerSatuan;

    private Double proteinPerSatuan;

    private Double lemakPerSatuan;

    private Double karbohidratPerSatuan;

    private String dapurId;
}