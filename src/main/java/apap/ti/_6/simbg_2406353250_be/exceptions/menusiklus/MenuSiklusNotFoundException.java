package apap.ti._6.simbg_2406353250_be.exceptions.menusiklus;

import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.springframework.http.HttpStatus;

public class MenuSiklusNotFoundException extends ApiException {
    public MenuSiklusNotFoundException(String id) {
        super("Menu siklus dengan ID " + id + " tidak ditemukan", HttpStatus.NOT_FOUND);
    }
}