package apap.ti._6.simbg_2406353250_be.seeder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDate;
import java.util.List;

/**
 * Bentuk berkas data demo bersama kelompok A10 (bagian simbg1).
 * Bentuk JSON ini mengikuti berkas bersama (prod-data/simbg1.json)
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record BerkasDemo(String modul, String tanggalAcuan, Data data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Data(
            List<KelompokSasaranDemo> kelompokSasaran,
            List<BahanBakuDemo> bahanBaku,
            List<ResepDemo> resep,
            List<ResepBahanDemo> resepBahan,
            List<MenuSiklusDemo> menuSiklus) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record KelompokSasaranDemo(String id, String kode, String nama,
            Double targetKaloriMin, Double targetKaloriMax, Double targetProteinMin,
            Double targetLemakMax, Double targetKarbohidratMin, Double targetKarbohidratMax) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record BahanBakuDemo(String id, String nama, String kategori, String satuan,
            Double hargaPerSatuan, Double kaloriPerSatuan, Double proteinPerSatuan,
            Double lemakPerSatuan, Double karbohidratPerSatuan, String status,
            String dapurId, String dibuatOleh) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ResepDemo(String id, String kelompokSasaranId, String namaMenu, String waktuMakan,
            String deskripsi, Integer targetPorsi, String status, String dapurId, String dibuatOleh,
            Double kaloriPerPorsi, Double proteinPerPorsi, Double lemakPerPorsi,
            Double karbohidratPerPorsi, Double biayaPerPorsi) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ResepBahanDemo(String id, String resepId, String bahanBakuId, Double jumlah) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MenuSiklusDemo(String id, String resepId, String kelompokSasaranId, LocalDate tanggal,
            Integer targetPenerima, String status, String dapurId, String sekolahId,
            String dibuatOleh, String disetujuiOleh) {
    }
}
