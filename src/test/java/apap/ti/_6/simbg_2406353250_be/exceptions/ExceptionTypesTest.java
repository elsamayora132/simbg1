package apap.ti._6.simbg_2406353250_be.exceptions;

import apap.ti._6.simbg_2406353250_be.exceptions.bahanbaku.BahanBakuNotFoundException;
import apap.ti._6.simbg_2406353250_be.exceptions.kelompoksasaran.KelompokSasaranNotFoundException;
import apap.ti._6.simbg_2406353250_be.exceptions.menusiklus.MenuSiklusNotFoundException;
import apap.ti._6.simbg_2406353250_be.exceptions.resep.ResepNotFoundException;
import apap.ti._6.simbg_2406353250_be.exceptions.resep.ResepValidationException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

class ExceptionTypesTest {

    @Test
    void apiExceptionRetainsMessageAndStatus() {
        ApiException ex = new ApiException("invalid", 422);

        assertEquals("invalid", ex.getMessage());
        assertEquals(HttpStatus.valueOf(422), ex.getStatus());

        ApiException statusConstructor =
                new ApiException("bad request", HttpStatus.BAD_REQUEST);

        assertEquals("bad request", statusConstructor.getMessage());
        assertEquals(HttpStatus.BAD_REQUEST, statusConstructor.getStatus());
    }

    @Test
    void unauthorizedExceptionHasUnauthorizedStatus() {
        UnauthorizedException ex =
                new UnauthorizedException("unauthorized");

        assertEquals("unauthorized", ex.getMessage());
        assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    void resourceNotFoundExceptionsUseNotFoundStatus() {
        assertEquals(HttpStatus.NOT_FOUND,
                new BahanBakuNotFoundException().getStatus());

        assertEquals(HttpStatus.NOT_FOUND,
                new ResepNotFoundException().getStatus());

        assertEquals(HttpStatus.NOT_FOUND,
                new KelompokSasaranNotFoundException("KLS01").getStatus());

        assertEquals(HttpStatus.NOT_FOUND,
                new MenuSiklusNotFoundException().getStatus());
    }

    @Test
    void resepValidationExceptionPreservesItsMessage() {
        ResepValidationException ex =
                new ResepValidationException("resep tidak valid");

        assertEquals("resep tidak valid", ex.getMessage());
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }
}