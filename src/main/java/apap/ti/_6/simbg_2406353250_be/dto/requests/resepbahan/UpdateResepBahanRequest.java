package apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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

    @NotBlank(message = "ID resep wajib diisi")
    private String id;

    // Daftar kosong dicek di ResepServiceImpl (setelah cek 404 dan status resep)
    @Valid
    private List<CreateResepBahanRequest> items;
}