package apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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

    @NotBlank(message = "Kelompok sasaran ID wajib diisi")
    private String kelompokSasaranId;

    @NotBlank(message = "Resep ID wajib diisi")
    private String resepId;

    @NotNull(message = "Tanggal pelaksanaan wajib diisi")
    private LocalDate tanggal;

    @NotNull(message = "Target penerima wajib diisi")
    @Positive(message = "Target penerima harus bernilai positif")
    private Integer targetPenerima;
}