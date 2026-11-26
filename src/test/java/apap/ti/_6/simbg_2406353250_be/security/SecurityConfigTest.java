package apap.ti._6.simbg_2406353250_be.security;

import apap.ti._6.simbg_2406353250_be.exceptions.UnauthorizedException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SecurityConfigTest {

    private final HandlerExceptionResolver resolver = mock(HandlerExceptionResolver.class);

    private final SecurityConfig config = new SecurityConfig(
            "01234567890123456789012345678901",
            "test-api-key",
            resolver
    );

    private Object invokePrivate(String method) throws Exception {
        Method m = SecurityConfig.class.getDeclaredMethod(method);
        m.setAccessible(true);
        return m.invoke(config);
    }

    private Jwt jwt(String role) {
        Jwt.Builder builder = Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .subject("USR0001");

        if (role != null) {
            builder.claim("role", role);
        }

        return builder.build();
    }

    @Test
    void jwtDecoderIsCreated() {
        assertNotNull(config.jwtDecoder());
    }

    @Test
    void jwtConverterMapsRoleToSpringAuthority() throws Exception {
        JwtAuthenticationConverter converter =
                (JwtAuthenticationConverter)
                        invokePrivate("jwtAuthenticationConverter");

        var authentication = converter.convert(jwt("AHLI_GIZI"));

        assertNotNull(authentication);

        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(a ->
                        a.getAuthority().equals("ROLE_AHLI_GIZI")));
    }

    @Test
    void jwtConverterReturnsNoRoleAuthorityWhenRoleMissingOrBlank()
            throws Exception {

        JwtAuthenticationConverter converter =
                (JwtAuthenticationConverter)
                        invokePrivate("jwtAuthenticationConverter");

        assertFalse(converter.convert(jwt(null)).getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().startsWith("ROLE_")));

        assertFalse(converter.convert(jwt("  ")).getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().startsWith("ROLE_")));
    }

    @Test
    void entryPointDelegatesUnauthorizedToResolver() throws Exception {
        AuthenticationEntryPoint entryPoint =
                (AuthenticationEntryPoint) invokePrivate("entryPoint");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(
                request,
                response,
                new BadCredentialsException("invalid")
        );

        verify(resolver).resolveException(
                eq(request),
                eq(response),
                isNull(),
                any(UnauthorizedException.class)
        );
    }

    @Test
    void accessDeniedHandlerDelegatesForbiddenToResolver()
            throws Exception {

        AccessDeniedHandler handler =
                (AccessDeniedHandler)
                        invokePrivate("accessDeniedHandler");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handle(
                request,
                response,
                new AccessDeniedException("forbidden")
        );

        verify(resolver).resolveException(
                eq(request),
                eq(response),
                isNull(),
                any(AccessDeniedException.class)
        );
    }

    @Test
    void corsConfigurationContainsFrontendOriginAndMethods() {
        var source = config.corsConfigurationSource();

        var cors = source.getCorsConfiguration(
                new MockHttpServletRequest("GET", "/api/home")
        );

        assertNotNull(cors);

        assertTrue(cors.getAllowedOrigins()
                .contains("http://localhost:5173"));

        assertTrue(cors.getAllowedMethods().contains("GET"));
        assertTrue(cors.getAllowedMethods().contains("OPTIONS"));
        assertTrue(cors.getAllowedHeaders().contains("*"));
    }
}