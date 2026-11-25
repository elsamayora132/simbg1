package apap.ti._6.simbg_2406353250_be.security;

import apap.ti._6.simbg_2406353250_be.exceptions.UnauthorizedException;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.HandlerExceptionResolver;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class ApiKeyFilterTest {

    private final HandlerExceptionResolver resolver = mock(HandlerExceptionResolver.class);
    private final FilterChain chain = mock(FilterChain.class);

    private MockHttpServletRequest request(String method, String key) {
        MockHttpServletRequest req = new MockHttpServletRequest(method, "/api/internal/bahan-baku");
        if (key != null) req.addHeader("X-API-KEY", key);
        return req;
    }

    @Test
    @DisplayName("API key benar: request diteruskan")
    void keyBenar() throws Exception {
        MockHttpServletRequest req = request("GET", "rahasia");
        MockHttpServletResponse res = new MockHttpServletResponse();

        new ApiKeyFilter("rahasia", resolver).doFilter(req, res, chain);

        verify(chain).doFilter(req, res);
        verify(resolver, never()).resolveException(any(), any(), any(), any());
    }

    @Test
    @DisplayName("API key salah: 401 lewat resolver, request tidak diteruskan")
    void keySalah() throws Exception {
        MockHttpServletRequest req = request("GET", "salah");
        MockHttpServletResponse res = new MockHttpServletResponse();

        new ApiKeyFilter("rahasia", resolver).doFilter(req, res, chain);

        verify(chain, never()).doFilter(any(), any());
        verify(resolver).resolveException(any(), any(), isNull(), any(UnauthorizedException.class));
    }

    @Test
    @DisplayName("Header tidak ada: ditolak")
    void keyTidakAda() throws Exception {
        MockHttpServletRequest req = request("GET", null);

        new ApiKeyFilter("rahasia", resolver).doFilter(req, new MockHttpServletResponse(), chain);

        verify(chain, never()).doFilter(any(), any());
        verify(resolver).resolveException(any(), any(), isNull(), any(UnauthorizedException.class));
    }

    @Test
    @DisplayName("API key server kosong: semua request ditolak")
    void keyServerKosong() throws Exception {
        MockHttpServletRequest req = request("GET", "");

        new ApiKeyFilter("", resolver).doFilter(req, new MockHttpServletResponse(), chain);

        verify(chain, never()).doFilter(any(), any());
        verify(resolver).resolveException(any(), any(), isNull(), any(UnauthorizedException.class));
    }

    @Test
    @DisplayName("Preflight OPTIONS: diteruskan tanpa API key")
    void preflightOptions() throws Exception {
        MockHttpServletRequest req = request("OPTIONS", null);
        MockHttpServletResponse res = new MockHttpServletResponse();

        new ApiKeyFilter("rahasia", resolver).doFilter(req, res, chain);

        verify(chain).doFilter(req, res);
    }
}
