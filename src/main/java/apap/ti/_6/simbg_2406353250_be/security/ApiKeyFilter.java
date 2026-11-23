package apap.ti._6.simbg_2406353250_be.security;

import apap.ti._6.simbg_2406353250_be.exceptions.UnauthorizedException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

// Memvalidasi header X-API-KEY untuk endpoint /api/internal/**
// (hanya dipasang pada rantai security internal di SecurityConfig)
public class ApiKeyFilter extends OncePerRequestFilter {

    private final String apiKey;
    private final HandlerExceptionResolver resolver;

    public ApiKeyFilter(String apiKey, HandlerExceptionResolver resolver) {
        this.apiKey = apiKey;
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        // Preflight CORS tidak membawa header kustom
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String key = request.getHeader("X-API-KEY");
        boolean valid = !apiKey.isBlank() && key != null && MessageDigest.isEqual(
                key.getBytes(StandardCharsets.UTF_8), apiKey.getBytes(StandardCharsets.UTF_8));

        if (!valid) {
            // Diteruskan ke GlobalExceptionHandler agar format error sama dengan endpoint lain
            resolver.resolveException(request, response, null, new UnauthorizedException("API key tidak valid"));
            return;
        }
        chain.doFilter(request, response);
    }
}
