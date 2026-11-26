package apap.ti._6.simbg_2406353250_be.exceptions;

import apap.ti._6.simbg_2406353250_be.dto.responses.BaseResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("ApiException: status dan pesan diteruskan")
    void apiException() {
        ResponseEntity<BaseResponse<Void>> res = handler.handleApiException(new ApiException("Tidak ada", 404));

        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
        assertEquals(404, res.getBody().getStatus());
        assertEquals("Tidak ada", res.getBody().getMessage());
        assertNull(res.getBody().getData());
    }

    @Test
    @DisplayName("Validasi gagal: pesan field pertama")
    void validasi() {
        BeanPropertyBindingResult binding = new BeanPropertyBindingResult(new Object(), "request");
        binding.addError(new FieldError("request", "nama", "Nama wajib diisi"));
        binding.addError(new FieldError("request", "harga", "Harga wajib diisi"));
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(binding);

        ResponseEntity<BaseResponse<Void>> res = handler.handleValidationException(ex);

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertEquals("Nama wajib diisi", res.getBody().getMessage());
    }

    @Test
    @DisplayName("Validasi gagal tanpa detail field: pesan umum")
    void validasiTanpaDetail() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        when(ex.getBindingResult()).thenReturn(new BeanPropertyBindingResult(new Object(), "request"));

        assertEquals("Request data tidak valid", handler.handleValidationException(ex).getBody().getMessage());
    }

    @Test
    @DisplayName("AccessDeniedException: 403 'Akses ditolak untuk peran Anda'")
    void accessDenied() {
        ResponseEntity<BaseResponse<Void>> res = handler.handleAccessDenied(new AccessDeniedException("x"));

        assertEquals(HttpStatus.FORBIDDEN, res.getStatusCode());
        assertEquals("Akses ditolak untuk peran Anda", res.getBody().getMessage());
    }

    @Test
    @DisplayName("Parameter hilang: 400 'Request tidak valid'")
    void badRequest() {
        ResponseEntity<BaseResponse<Void>> res =
                handler.handleBadRequest(new MissingServletRequestParameterException("period", "String"));

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertEquals("Request tidak valid", res.getBody().getMessage());
    }


    @Test
    @DisplayName("Resource tidak ditemukan: 404")
    void resourceTidakDitemukan() {
        org.springframework.web.servlet.resource.NoResourceFoundException ex =
                mock(org.springframework.web.servlet.resource.NoResourceFoundException.class);
        ResponseEntity<BaseResponse<Void>> res = handler.handleNoResource(ex);

        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
        assertEquals("Endpoint tidak ditemukan", res.getBody().getMessage());
    }

    @Test
    @DisplayName("Method HTTP tidak didukung: 405")
    void methodTidakDidukung() {
        org.springframework.web.HttpRequestMethodNotSupportedException ex =
                mock(org.springframework.web.HttpRequestMethodNotSupportedException.class);
        ResponseEntity<BaseResponse<Void>> res = handler.handleMethodNotSupported(ex);

        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, res.getStatusCode());
        assertEquals("Method HTTP tidak didukung", res.getBody().getMessage());
    }

    @Test
    @DisplayName("Exception lain: 500")
    void umum() {
        ResponseEntity<BaseResponse<Void>> res = handler.handleGeneralException(new RuntimeException("meledak"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
        assertEquals("meledak", res.getBody().getMessage());
    }
}
