package apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus;

import apap.ti._6.simbg_2406353250_be.dto.responses.resepbahan.ResepBahanResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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
    private String resepWaktuMakan;
    private LocalDate tanggal;
    private Integer targetPenerima;
    private Double biayaPerPorsi;       // snapshot resep
    private Double kaloriPerPorsi;
    private Double proteinPerPorsi;
    private Double lemakPerPorsi;
    private Double karbohidratPerPorsi;
    private Double totalBiayaHari;      // biayaPerPorsi x targetPenerima
    private String status;
    private String dapurId;
    private String sekolahId;     // null jika belum ada sekolah tujuan
    private String namaSekolah;   // dari SIMBG2, "-" jika tidak ada
    private String dibuatOleh;
    private String disetujuiOleh;
    private List<ResepBahanResponse> listOfBahan; // hanya terisi di detail
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}