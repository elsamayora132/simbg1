package apap.ti._6.simbg_2406353250_be.exceptions;

import org.springframework.http.HttpStatus;

// Dilempar saat JWT atau API key tidak ada/tidak valid (HTTP 401)
public class UnauthorizedException extends ApiException {
    public UnauthorizedException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
