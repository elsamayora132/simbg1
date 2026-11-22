package apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

// Request PUT /api/bahan-baku/update: id dikirim pada body, field lain sama dengan create
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class UpdateBahanBakuRequest extends CreateBahanBakuRequest {

    @NotBlank(message = "ID bahan baku wajib diisi")
    private String id;
}
