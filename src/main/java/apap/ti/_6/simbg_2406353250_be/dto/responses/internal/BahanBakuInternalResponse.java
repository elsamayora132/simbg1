package apap.ti._6.simbg_2406353250_be.dto.responses.internal;

import java.time.OffsetDateTime;

public record BahanBakuInternalResponse(
        String id, String nama, String kategori, String satuan,
        Double hargaPerSatuan, Double kaloriPerSatuan, Double proteinPerSatuan,
        Double lemakPerSatuan, Double karbohidratPerSatuan,
        String status, String dapurId, OffsetDateTime updatedAt) {
}
