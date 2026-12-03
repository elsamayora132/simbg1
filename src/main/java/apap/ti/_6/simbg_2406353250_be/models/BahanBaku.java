package apap.ti._6.simbg_2406353250_be.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "bahan_baku")
@Getter 
@Setter 
@Builder
@NoArgsConstructor 
@AllArgsConstructor
public class BahanBaku extends BaseEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id; // Format 'BHNxxxx'

    @Column(name = "nama", nullable = false, unique = true)
    private String nama;

    @Column(name = "kategori", nullable = false)
    private String kategori;

    @Column(name = "satuan", nullable = false)
    private String satuan;

    @Column(name = "harga_per_satuan", nullable = false)
    private Double hargaPerSatuan;

    @Column(name = "kalori_per_satuan", nullable = false)
    private Double kaloriPerSatuan;

    @Column(name = "protein_per_satuan", nullable = false)
    private Double proteinPerSatuan;

    @Column(name = "lemak_per_satuan", nullable = false)
    private Double lemakPerSatuan;

    @Column(name = "karbohidrat_per_satuan", nullable = false)
    private Double karbohidratPerSatuan;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
    
    @Column(name = "dapur_id", nullable = false) 
    private String dapurId;

    @Column(name = "dibuat_oleh", nullable = false)
    private String dibuatOleh;
}