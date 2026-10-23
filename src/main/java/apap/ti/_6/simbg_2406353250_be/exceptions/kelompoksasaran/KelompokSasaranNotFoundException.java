package apap.ti._6.simbg_2406353250_be.exceptions.kelompoksasaran;

import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class KelompokSasaranNotFoundException extends ApiException {
    public KelompokSasaranNotFoundException(String id) {
        super("Kelompok sasaran dengan ID " + id + " tidak ditemukan", HttpStatus.NOT_FOUND);
    }
}