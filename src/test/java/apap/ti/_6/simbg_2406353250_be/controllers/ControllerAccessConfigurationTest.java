package apap.ti._6.simbg_2406353250_be.controllers;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;

import static org.junit.jupiter.api.Assertions.*;

class ControllerAccessConfigurationTest {

    @Test
    void homeControllerUsesRootPath() {
        RequestMapping mapping = HomeController.class.getAnnotation(RequestMapping.class);
        assertNotNull(mapping);
        assertArrayEquals(new String[]{"/"}, mapping.value());
    }

    @Test
    void detailBahanBakuAllowsExactlyTheRequestedRoles() throws Exception {
        PreAuthorize authorization = BahanBakuController.class
                .getMethod("getBahanBakuById", String.class)
                .getAnnotation(PreAuthorize.class);

        assertNotNull(authorization);
        assertEquals(
                "hasAnyRole('ADMIN', 'PETUGAS_SPPG', 'AHLI_GIZI')",
                authorization.value()
        );
    }
}
