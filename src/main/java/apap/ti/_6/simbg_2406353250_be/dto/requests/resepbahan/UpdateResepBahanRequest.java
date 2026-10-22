package apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateResepBahanRequest {

    @NotEmpty(message = "Daftar bahan resep tidak boleh kosong")
    @Valid
    private List<CreateResepBahanRequest> items;
}