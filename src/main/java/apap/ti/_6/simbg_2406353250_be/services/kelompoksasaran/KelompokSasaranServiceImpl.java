package apap.ti._6.simbg_2406353250_be.services.kelompoksasaran;

import apap.ti._6.simbg_2406353250_be.dto.responses.kelompoksasaran.KelompokSasaranResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.exceptions.kelompoksasaran.KelompokSasaranNotFoundException;
import apap.ti._6.simbg_2406353250_be.models.KelompokSasaran;
import apap.ti._6.simbg_2406353250_be.repo.KelompokSasaranRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class KelompokSasaranServiceImpl implements KelompokSasaranService {

    private final KelompokSasaranRepository kelompokSasaranRepository;

    public KelompokSasaranServiceImpl(KelompokSasaranRepository kelompokSasaranRepository) {
        this.kelompokSasaranRepository = kelompokSasaranRepository;
    }

    @Override
    public List<KelompokSasaranResponse> getAllKelompokSasaran() {
        // Mengambil seluruh data master kelompok sasaran terurut berdasarkan ID
        List<KelompokSasaran> listKelompok = kelompokSasaranRepository.findAllByOrderByIdAsc();
        return listKelompok.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public KelompokSasaranResponse getKelompokSasaranById(String id) {
        // Memastikan entitas kelompok sasaran tersedia di database sebelum dikembalikan
        KelompokSasaran kelompok = kelompokSasaranRepository.findById(id)
                .orElseThrow(() -> new KelompokSasaranNotFoundException(id));
        return mapToResponse(kelompok);
    }

    // Memetakan entitas KelompokSasaran ke DTO response beserta acuan batas kecukupan gizi
    private KelompokSasaranResponse mapToResponse(KelompokSasaran kelompok) {
        return KelompokSasaranResponse.builder()
                .id(kelompok.getId())
                .kode(kelompok.getKode())
                .nama(kelompok.getNama())
                .targetKaloriMin(kelompok.getTargetKaloriMin())
                .targetKaloriMax(kelompok.getTargetKaloriMax())
                .targetProteinMin(kelompok.getTargetProteinMin())
                .targetLemakMax(kelompok.getTargetLemakMax())
                .targetKarbohidratMin(kelompok.getTargetKarbohidratMin())
                .targetKarbohidratMax(kelompok.getTargetKarbohidratMax())
                .build();
    }
}