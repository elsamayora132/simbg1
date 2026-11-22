package apap.ti._6.simbg_2406353250_be.exceptions.bahanbaku;

import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class BahanBakuNotFoundException extends ApiException {
    public BahanBakuNotFoundException() {
        super("Bahan baku tidak ditemukan", HttpStatus.NOT_FOUND);
    }
}
