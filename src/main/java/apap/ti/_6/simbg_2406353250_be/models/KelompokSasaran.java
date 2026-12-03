package apap.ti._6.simbg_2406353250_be.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "kelompok_sasaran")
@Getter 
@Setter 
@Builder
@NoArgsConstructor 
@AllArgsConstructor
public class KelompokSasaran extends BaseEntity {

    @Id
    private String id; // KLS01 - KLS05

    @Column(nullable = false, unique = true)
    private String kode;

    @Column(nullable = false)
    private String nama;

    private Double targetKaloriMin;
    private Double targetKaloriMax;
    private Double targetProteinMin;
    private Double targetLemakMax;
    private Double targetKarbohidratMin;
    private Double targetKarbohidratMax;
}