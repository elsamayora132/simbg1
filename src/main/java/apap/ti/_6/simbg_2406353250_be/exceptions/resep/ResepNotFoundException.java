package apap.ti._6.simbg_2406353250_be.exceptions.resep;

import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class ResepNotFoundException extends ApiException {
    public ResepNotFoundException(String id) {
        super("Resep dengan ID " + id + " tidak ditemukan", HttpStatus.NOT_FOUND);
    }
}