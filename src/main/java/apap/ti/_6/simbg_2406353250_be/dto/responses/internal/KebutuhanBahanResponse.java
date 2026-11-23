package apap.ti._6.simbg_2406353250_be.dto.responses.internal;

import java.util.List;

public record KebutuhanBahanResponse(
        String id, String resepId, String namaMenu,
        Integer targetPenerima, Integer targetPorsiResep, List<Bahan> bahan) {

    public record Bahan(String bahanBakuId, Double jumlahPerPorsiResep,
                        Double jumlahUntukTargetPorsi, String satuan) {
    }
}
