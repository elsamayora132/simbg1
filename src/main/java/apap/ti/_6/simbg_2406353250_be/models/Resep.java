package apap.ti._6.simbg_2406353250_be.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "resep")
@Getter 
@Setter 
@Builder
@NoArgsConstructor 
@AllArgsConstructor
public class Resep extends BaseEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id; // Format 'RSPxxxx'

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "kelompok_sasaran_id", nullable = false)
    private KelompokSasaran kelompokSasaran;

    @Column(name = "nama_menu", nullable = false)
    private String namaMenu;

    @Column(name = "waktu_makan", nullable = false)
    private String waktuMakan;

    @Column(name = "deskripsi", columnDefinition = "TEXT")
    private String deskripsi;

    @Column(name = "target_porsi", nullable = false)
    private Integer targetPorsi;

    @Column(name = "kalori_per_porsi")
    private Double kaloriPerPorsi;

    @Column(name = "protein_per_porsi")
    private Double proteinPerPorsi;

    @Column(name = "lemak_per_porsi")
    private Double lemakPerPorsi;

    @Column(name = "karbohidrat_per_porsi")
    private Double karbohidratPerPorsi;

    @Column(name = "biaya_per_porsi")
    private Double biayaPerPorsi;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "dibuat_oleh", nullable = false)
    private String dibuatOleh;

    @OneToMany(mappedBy = "resep", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ResepBahan> listOfResepBahan = new ArrayList<>();

    @Column(name = "dapur_id", nullable = false) 
    private String dapurId;
}