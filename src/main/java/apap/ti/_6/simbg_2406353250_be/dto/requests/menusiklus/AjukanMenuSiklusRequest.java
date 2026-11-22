package apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Request PUT /api/menu/ajukan: id menu siklus dikirim pada body
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AjukanMenuSiklusRequest {

    @NotBlank(message = "ID menu siklus wajib diisi")
    private String id;
}
