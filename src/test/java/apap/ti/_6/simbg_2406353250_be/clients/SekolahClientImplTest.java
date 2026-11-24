package apap.ti._6.simbg_2406353250_be.clients;

import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.RekapPenerimaResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SekolahClientImplTest {

    private static final String LIST_JSON = "{\"status\":200,\"message\":\"Success\",\"data\":["
            + "{\"id\":\"SKL0001\",\"namaSekolah\":\"SDN 1\",\"jenjang\":\"SD\",\"statusMitra\":\"Aktif\",\"npsn\":\"123\"}]}";
    private static final String ONE_JSON = "{\"status\":200,\"message\":\"Success\","
            + "\"data\":{\"id\":\"SKL0001\",\"namaSekolah\":\"SDN 1\",\"jenjang\":\"SD\",\"statusMitra\":\"Aktif\"}}";
    private static final String REKAP_JSON = "{\"status\":200,\"message\":\"Success\","
            + "\"data\":{\"sekolahId\":\"SKL0001\",\"jumlahPenerimaAktif\":120}}";

    private SekolahClientImpl client(String baseUrl) {
        return new SekolahClientImpl(RestClient.builder(), baseUrl, "kunci-test");
    }

    @Test
    @DisplayName("GIVEN MBG2 membalas daftar WHEN getAllSekolah THEN data terbaca dan X-API-KEY dikirim")
    void getAllSekolah_Success() throws Exception {
        try (FakeServer server = new FakeServer(200, LIST_JSON)) {
            List<SekolahResponse> result = client(server.baseUrl()).getAllSekolah();

            assertEquals(1, result.size());
            assertEquals("SKL0001", result.get(0).id());
            assertEquals("SDN 1", result.get(0).namaSekolah());
            assertEquals("Aktif", result.get(0).statusMitra());
            assertEquals("kunci-test", server.lastApiKey.get());
            assertTrue(server.lastUri.get().startsWith("/api/internal/sekolah"));
        }
    }

    @Test
    @DisplayName("GIVEN data null WHEN getAllSekolah THEN kembalikan list kosong")
    void getAllSekolah_NullData_ReturnsEmpty() throws Exception {
        try (FakeServer server = new FakeServer(200, "{\"status\":200,\"message\":\"Success\",\"data\":null}")) {
            assertTrue(client(server.baseUrl()).getAllSekolah().isEmpty());
        }
    }

    @Test
    @DisplayName("GIVEN MBG2 error 500 WHEN getAllSekolah THEN ApiException 503")
    void getAllSekolah_ServerError_Throws503() throws Exception {
        try (FakeServer server = new FakeServer(500, "{}")) {
            ApiException ex = assertThrows(ApiException.class, () -> client(server.baseUrl()).getAllSekolah());
            assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
            assertEquals("Layanan sekolah tidak tersedia", ex.getMessage());
        }
    }

    @Test
    @DisplayName("GIVEN MBG2 mati WHEN getAllSekolah THEN ApiException 503")
    void getAllSekolah_Unreachable_Throws503() throws Exception {
        ApiException ex = assertThrows(ApiException.class, () -> client(FakeServer.deadUrl()).getAllSekolah());
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
    }

    @Test
    @DisplayName("GIVEN sekolah ada WHEN getSekolahById THEN Optional berisi sekolah")
    void getSekolahById_Success() throws Exception {
        try (FakeServer server = new FakeServer(200, ONE_JSON)) {
            Optional<SekolahResponse> result = client(server.baseUrl()).getSekolahById("SKL0001");

            assertTrue(result.isPresent());
            assertEquals("SDN 1", result.get().namaSekolah());
            assertEquals("/api/internal/sekolah/SKL0001", server.lastUri.get());
        }
    }

    @Test
    @DisplayName("GIVEN MBG2 membalas 404 WHEN getSekolahById THEN Optional kosong")
    void getSekolahById_NotFound_ReturnsEmpty() throws Exception {
        try (FakeServer server = new FakeServer(404, "{}")) {
            assertTrue(client(server.baseUrl()).getSekolahById("SKL9999").isEmpty());
        }
    }

    @Test
    @DisplayName("GIVEN MBG2 error 500 WHEN getSekolahById THEN ApiException 503")
    void getSekolahById_ServerError_Throws503() throws Exception {
        try (FakeServer server = new FakeServer(500, "{}")) {
            ApiException ex = assertThrows(ApiException.class, () -> client(server.baseUrl()).getSekolahById("SKL0001"));
            assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
        }
    }

    @Test
    @DisplayName("GIVEN rekap ada WHEN getRekapPenerima THEN jumlah penerima aktif terbaca")
    void getRekapPenerima_Success() throws Exception {
        try (FakeServer server = new FakeServer(200, REKAP_JSON)) {
            Optional<RekapPenerimaResponse> result = client(server.baseUrl()).getRekapPenerima("SKL0001");

            assertTrue(result.isPresent());
            assertEquals(120L, result.get().jumlahPenerimaAktif());
            assertTrue(server.lastUri.get().contains("sekolahId=SKL0001"));
        }
    }

    @Test
    @DisplayName("GIVEN MBG2 membalas 404 WHEN getRekapPenerima THEN Optional kosong")
    void getRekapPenerima_NotFound_ReturnsEmpty() throws Exception {
        try (FakeServer server = new FakeServer(404, "{}")) {
            assertTrue(client(server.baseUrl()).getRekapPenerima("SKL0001").isEmpty());
        }
    }

    @Test
    @DisplayName("GIVEN MBG2 mati WHEN getRekapPenerima THEN ApiException 503")
    void getRekapPenerima_Unreachable_Throws503() throws Exception {
        ApiException ex = assertThrows(ApiException.class, () -> client(FakeServer.deadUrl()).getRekapPenerima("SKL0001"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
    }
}
