package apap.ti._6.simbg_2406353250_be.exceptions.resep;

import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class ResepValidationException extends ApiException {
    public ResepValidationException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}