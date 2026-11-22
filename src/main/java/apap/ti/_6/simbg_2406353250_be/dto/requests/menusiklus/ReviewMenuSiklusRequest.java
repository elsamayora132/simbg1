package apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewMenuSiklusRequest {

    @NotBlank(message = "ID menu siklus wajib diisi")
    private String id;

    // Divalidasi di MenuSiklusServiceImpl setelah cek 404 dan status Review
    private String keputusan; // "Setujui" atau "Tolak"
}