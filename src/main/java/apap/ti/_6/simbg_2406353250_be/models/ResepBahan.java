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

@Entity
@Table(name = "resep_bahan")
@Getter 
@Setter 
@Builder
@NoArgsConstructor 
@AllArgsConstructor
public class ResepBahan extends BaseEntity {

    @Id
    @Column(name = "id", nullable = false)
    private String id; // Format 'RSBxxxx'

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resep_id", nullable = false)
    private Resep resep;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "bahan_id", nullable = false)
    private BahanBaku bahan;

    @Column(name = "jumlah", nullable = false)
    private Double jumlah;
}