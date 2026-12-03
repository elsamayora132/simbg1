package apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus;

import jakarta.validation.constraints.Pattern;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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

    @NotNull(message = "Target penerima wajib diisi")
    @Min(value = 1, message = "Target penerima minimal 1")
    @Max(value = 1000, message = "Target penerima maksimal 1000")
    private Integer targetPenerima;

    // Hanya dipakai ADMIN. Role lain memakai dapurId dari token.
    private String dapurId;

    // Opsional. Jika diisi harus berformat SKL diikuti empat digit.
    @Pattern(regexp = "^SKL\\d{4}$", message = "Format sekolahId harus SKL diikuti empat digit")
    private String sekolahId;
}