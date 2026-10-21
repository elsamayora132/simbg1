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
public class UpdateStatusMenuSiklusRequest {

    @NotBlank(message = "Status baru wajib diisi")
    private String status;
}