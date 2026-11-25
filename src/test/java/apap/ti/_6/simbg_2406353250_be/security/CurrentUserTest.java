package apap.ti._6.simbg_2406353250_be.security;

import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.exceptions.UnauthorizedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import static org.junit.jupiter.api.Assertions.*;

class CurrentUserTest {

    private final CurrentUser currentUser = new CurrentUser();

    @AfterEach
    void bersihkan() {
        SecurityContextHolder.clearContext();
    }

    private void login(String sub, String role, String dapurId) {
        Jwt.Builder builder = Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .subject(sub)
                .claim("role", role);
        if (dapurId != null) builder.claim("dapurId", dapurId);
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(builder.build()));
    }

    @Test
    @DisplayName("id() dan role() dibaca dari klaim sub dan role")
    void idDanRole() {
        login("USR0001", "AHLI_GIZI", "DPR0001");

        assertEquals("USR0001", currentUser.id());
        assertEquals("AHLI_GIZI", currentUser.role());
    }

    @Test
    @DisplayName("Tanpa login: UnauthorizedException")
    void tanpaLogin() {
        assertThrows(UnauthorizedException.class, currentUser::id);
    }

    @Test
    @DisplayName("ADMIN dan KOORDINATOR_BGN bersifat global, role lain tidak")
    void isGlobal() {
        login("U1", "ADMIN", null);
        assertTrue(currentUser.isGlobal());
        login("U2", "KOORDINATOR_BGN", null);
        assertTrue(currentUser.isGlobal());
        login("U3", "KEPALA_SPPG", "DPR0001");
        assertFalse(currentUser.isGlobal());
    }

    @Test
    @DisplayName("canAccess: global semua dapur, role dapur hanya dapurnya")
    void canAccess() {
        login("U1", "ADMIN", null);
        assertTrue(currentUser.canAccess("DPR0009"));

        login("U2", "AHLI_GIZI", "DPR0001");
        assertTrue(currentUser.canAccess("DPR0001"));
        assertFalse(currentUser.canAccess("DPR0002"));

        login("U3", "AHLI_GIZI", "   ");
        assertFalse(currentUser.canAccess("DPR0001"));
    }

    @Test
    @DisplayName("assertCanAccess: 403 jika bukan dapurnya")
    void assertCanAccess() {
        login("U2", "AHLI_GIZI", "DPR0001");

        assertDoesNotThrow(() -> currentUser.assertCanAccess("DPR0001"));
        ApiException ex = assertThrows(ApiException.class, () -> currentUser.assertCanAccess("DPR0002"));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        assertEquals("Akses ditolak untuk peran Anda", ex.getMessage());
    }

    @Test
    @DisplayName("resolveDapurId: global wajib kirim dapur")
    void resolveDapurId_Global() {
        login("U1", "ADMIN", null);

        assertEquals("DPR0003", currentUser.resolveDapurId(" DPR0003 "));
        ApiException kosong = assertThrows(ApiException.class, () -> currentUser.resolveDapurId(null));
        assertEquals(HttpStatus.BAD_REQUEST, kosong.getStatus());
        assertEquals("Dapur wajib dipilih", kosong.getMessage());
        assertThrows(ApiException.class, () -> currentUser.resolveDapurId("  "));
    }

    @Test
    @DisplayName("resolveDapurId: role dapur memakai dapurId token, abaikan payload")
    void resolveDapurId_RoleDapur() {
        login("U2", "AHLI_GIZI", "DPR0001");

        assertEquals("DPR0001", currentUser.resolveDapurId("DPR0099"));
    }

    @Test
    @DisplayName("resolveDapurId: role dapur tanpa dapurId di token -> 403")
    void resolveDapurId_TanpaDapurDiToken() {
        login("U2", "KEPALA_SPPG", null);

        ApiException ex = assertThrows(ApiException.class, () -> currentUser.resolveDapurId(null));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
    }
}
