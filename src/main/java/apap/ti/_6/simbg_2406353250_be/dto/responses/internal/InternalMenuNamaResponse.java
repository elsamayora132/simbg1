package apap.ti._6.simbg_2406353250_be.dto.responses.internal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Respons PBI-BE-MBG1-25: nama menu untuk SIMBG2
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalMenuNamaResponse {
    private String id;
    private String namaMenu;
}
