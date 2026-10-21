package apap.ti._6.simbg_2406353250_be.exceptions;

import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {
    private final HttpStatus status;

 
    public ApiException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

   
    public ApiException(String message, int statusCode) {
        super(message);
        this.status = HttpStatus.resolve(statusCode) != null 
                ? HttpStatus.resolve(statusCode) 
                : HttpStatus.INTERNAL_SERVER_ERROR;
    }

    public HttpStatus getStatus() {
        return status;
    }
}