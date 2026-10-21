package apap.ti._6.simbg_2406353250_be.exceptions.bahanbaku;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class BahanBakuNotFoundException extends RuntimeException {
    public BahanBakuNotFoundException(String id) {
        super(String.format("Bahan baku dengan ID %s tidak ditemukan", id));
    }
}