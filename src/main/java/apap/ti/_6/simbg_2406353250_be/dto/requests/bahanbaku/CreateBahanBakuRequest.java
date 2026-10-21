package apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBahanBakuRequest {

    @NotBlank(message = "Nama bahan wajib diisi")
    private String nama;

    @NotBlank(message = "Kategori wajib diisi")
    private String kategori;

    @NotBlank(message = "Satuan wajib diisi")
    private String satuan;

    @NotNull(message = "Harga per satuan wajib diisi")
    @Positive(message = "Harga per satuan harus lebih dari 0")
    private Double hargaPerSatuan;

    @NotNull(message = "Kalori per satuan wajib diisi")
    @PositiveOrZero(message = "Nilai gizi tidak boleh negatif")
    private Double kaloriPerSatuan;

    @NotNull(message = "Protein per satuan wajib diisi")
    @PositiveOrZero(message = "Nilai gizi tidak boleh negatif")
    private Double proteinPerSatuan;

    @NotNull(message = "Lemak per satuan wajib diisi")
    @PositiveOrZero(message = "Nilai gizi tidak boleh negatif")
    private Double lemakPerSatuan;

    @NotNull(message = "Karbohidrat per satuan wajib diisi")
    @PositiveOrZero(message = "Nilai gizi tidak boleh negatif")
    private Double karbohidratPerSatuan;
}