package apap.ti._6.simbg_2406353250_be.security;

import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.exceptions.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Set;

// Membaca klaim JWT (sub, role, dapurId) dari pengguna yang sedang login
@Component
public class CurrentUser {

    // Role tanpa dapurId pada token: boleh melihat data lintas dapur
    private static final Set<String> ROLE_GLOBAL = Set.of("ADMIN", "KOORDINATOR_BGN");

    private Jwt jwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return jwt;
        }
        throw new UnauthorizedException("Unauthorized. silakan login terlebih dahulu");
    }

    // ID akun Profile (klaim sub), dipakai untuk dibuatOleh dan disetujuiOleh
    public String id() {
        return jwt().getSubject();
    }

    public String role() {
        return jwt().getClaimAsString("role");
    }

    public boolean isGlobal() {
        return ROLE_GLOBAL.contains(role());
    }

    private String dapurIdToken() {
        String d = jwt().getClaimAsString("dapurId");
        return (d == null || d.isBlank()) ? null : d;
    }

    // Apakah pengguna boleh mengakses data milik dapur tertentu
    public boolean canAccess(String dapurIdData) {
        if (isGlobal()) return true;
        String d = dapurIdToken();
        return d != null && Objects.equals(d, dapurIdData);
    }

    public void assertCanAccess(String dapurIdData) {
        if (!canAccess(dapurIdData)) {
            throw new ApiException("Akses ditolak untuk peran Anda", 403);
        }
    }

    // ADMIN wajib mengirim dapurId di payload; role lain selalu memakai dapurId dari token
    public String resolveDapurId(String dapurIdRequest) {
        if (isGlobal()) {
            if (dapurIdRequest == null || dapurIdRequest.isBlank()) {
                throw new ApiException("Dapur wajib dipilih", 400);
            }
            return dapurIdRequest.trim();
        }
        String d = dapurIdToken();
        if (d == null) {
            throw new ApiException("Akses ditolak untuk peran Anda", 403);
        }
        return d;
    }
}
