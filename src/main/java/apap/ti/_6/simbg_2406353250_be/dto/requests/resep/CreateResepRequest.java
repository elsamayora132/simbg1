package apap.ti._6.simbg_2406353250_be.dto.requests.resep;

import apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.CreateResepBahanRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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

    private String deskripsi;

    @NotNull(message = "Target porsi wajib diisi")
    @Positive(message = "Target porsi harus bernilai positif")
    private Integer targetPorsi;

    @NotEmpty(message = "Daftar bahan resep tidak boleh kosong")
    @Valid
    private List<CreateResepBahanRequest> items;
}