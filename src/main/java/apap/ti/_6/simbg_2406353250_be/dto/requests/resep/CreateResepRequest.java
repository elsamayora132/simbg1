package apap.ti._6.simbg_2406353250_be.dto.requests.resep;

import apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.CreateResepBahanRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateResepRequest {

    @NotBlank(message = "Kelompok sasaran ID wajib diisi")
    private String kelompokSasaranId;

    @NotBlank(message = "Nama menu wajib diisi")
    private String namaMenu;

    @NotBlank(message = "Waktu makan wajib diisi")
    private String waktuMakan;

    @NotBlank(message = "Deskripsi wajib diisi")
    private String deskripsi;

    @NotNull(message = "Target porsi wajib diisi")
    @Min(value = 1, message = "Target porsi minimal 1")
    @Max(value = 1000, message = "Target porsi maksimal 1000")
    private Integer targetPorsi;

    @NotEmpty(message = "Daftar bahan resep tidak boleh kosong")
    @Valid
    private List<CreateResepBahanRequest> items;

    // Hanya dipakai ADMIN. Role lain memakai dapurId dari token.
    private String dapurId;
}