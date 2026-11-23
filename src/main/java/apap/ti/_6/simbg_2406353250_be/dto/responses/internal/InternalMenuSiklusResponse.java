package apap.ti._6.simbg_2406353250_be.dto.responses.internal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// Respons PBI-BE-MBG1-28: menu siklus untuk SIMBG3 dan SIMBG4
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalMenuSiklusResponse {
    private String id;
    private String resepId;
    private String namaMenu;
    private LocalDate tanggal;
    private String sekolahId;
    private Integer targetPenerima;
    private String status;
}
