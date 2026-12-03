package apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateResepBahanRequest {

    @NotBlank(message = "Bahan baku ID wajib diisi")
    private String bahanId;

    @NotNull(message = "Jumlah bahan wajib diisi")
    @Positive(message = "Jumlah bahan harus bernilai positif")
    private Double jumlah;
}