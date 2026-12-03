package apap.ti._6.simbg_2406353250_be.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "menu_siklus")
@Getter 
@Setter 
@Builder
@NoArgsConstructor 
@AllArgsConstructor
public class MenuSiklus extends BaseEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id; // Format 'MNSxxxx'

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "kelompok_sasaran_id", nullable = false)
    private KelompokSasaran kelompokSasaran;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "resep_id", nullable = false)
    private Resep resep;

    @Column(name = "tanggal", nullable = false)
    private LocalDate tanggal;

    @Column(name = "target_penerima", nullable = false)
    private Integer targetPenerima;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "dapur_id", nullable = false)
    private String dapurId;

    @Column(name = "sekolah_id")
    private String sekolahId; // Referensi ke Sekolah milik SIMBG2, null = belum ada sekolah tujuan

    @Column(name = "dibuat_oleh", nullable = false)
    private String dibuatOleh;

    @Column(name = "disetujui_oleh")
    private String disetujuiOleh;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}