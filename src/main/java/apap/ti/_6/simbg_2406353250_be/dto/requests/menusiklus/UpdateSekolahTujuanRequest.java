package apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateSekolahTujuanRequest {

    @NotBlank(message = "sekolahId wajib diisi")
    @Pattern(regexp = "^SKL\\d{4}$", message = "Format sekolahId harus SKL diikuti empat digit")
    private String sekolahId;
}
