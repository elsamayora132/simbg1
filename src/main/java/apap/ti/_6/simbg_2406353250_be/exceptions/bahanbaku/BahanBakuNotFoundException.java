package apap.ti._6.simbg_2406353250_be.exceptions.bahanbaku;

import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class BahanBakuNotFoundException extends ApiException {
    public BahanBakuNotFoundException(String id) {
        super("Bahan baku dengan " + id + " tidak ditemukan", HttpStatus.NOT_FOUND);
    }
}
