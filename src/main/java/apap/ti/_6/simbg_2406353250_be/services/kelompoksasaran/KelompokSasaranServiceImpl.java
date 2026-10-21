package apap.ti._6.simbg_2406353250_be.services.kelompoksasaran;

import apap.ti._6.simbg_2406353250_be.dto.responses.kelompoksasaran.KelompokSasaranResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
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
        List<KelompokSasaran> listKelompok = kelompokSasaranRepository.findAllByOrderByIdAsc();
        return listKelompok.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public KelompokSasaranResponse getKelompokSasaranById(String id) {
        KelompokSasaran kelompok = kelompokSasaranRepository.findById(id)
                .orElseThrow(() -> new ApiException("Kelompok sasaran dengan ID " + id + " tidak ditemukan", HttpStatus.NOT_FOUND));
        return mapToResponse(kelompok);
    }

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