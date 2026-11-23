package apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateMenuSiklusRequest {

    @NotBlank(message = "Kelompok sasaran wajib dipilih")
    private String kelompokSasaranId;

    @NotBlank(message = "Resep wajib dipilih")
    private String resepId;

    @NotNull(message = "Tanggal wajib diisi")
    private LocalDate tanggal;

    // Rentang 1-1000 dicek di MenuSiklusServiceImpl agar urutan validasi sesuai soal
    @NotNull(message = "Target penerima wajib diisi")
    private Integer targetPenerima;

    private String dapurId;
    private String sekolahId;
}