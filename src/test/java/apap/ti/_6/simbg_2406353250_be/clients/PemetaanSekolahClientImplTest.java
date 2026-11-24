package apap.ti._6.simbg_2406353250_be.clients;

import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PemetaanSekolahClientImplTest {

    private PemetaanSekolahClientImpl client(String baseUrl) {
        return new PemetaanSekolahClientImpl(RestClient.builder(), baseUrl, "kunci-test");
    }

    @Test
    @DisplayName("GIVEN data berupa array WHEN getSekolahIdByDapur THEN semua id terbaca (sekolahId atau id)")
    void getSekolahIdByDapur_Array() throws Exception {
        String body = "{\"status\":200,\"message\":\"Success\",\"data\":[{\"sekolahId\":\"SKL0001\"},{\"id\":\"SKL0002\"}]}";
        try (FakeServer server = new FakeServer(200, body)) {
            Set<String> result = client(server.baseUrl()).getSekolahIdByDapur("DPR0001");

            assertEquals(Set.of("SKL0001", "SKL0002"), result);
            assertEquals("kunci-test", server.lastApiKey.get());
            assertTrue(server.lastUri.get().contains("dapurId=DPR0001"));
        }
    }

    @Test
    @DisplayName("GIVEN data berupa objek WHEN isDipetakan THEN true jika sekolah sama")
    void isDipetakan_ObjectData_True() throws Exception {
        String body = "{\"status\":200,\"message\":\"Success\",\"data\":{\"sekolahId\":\"SKL0001\"}}";
        try (FakeServer server = new FakeServer(200, body)) {
            assertTrue(client(server.baseUrl()).isDipetakan("DPR0001", "SKL0001"));
            assertTrue(server.lastUri.get().contains("sekolahId=SKL0001"));
        }
    }

    @Test
    @DisplayName("GIVEN data berisi sekolah lain WHEN isDipetakan THEN false")
    void isDipetakan_OtherSchool_False() throws Exception {
        String body = "{\"status\":200,\"message\":\"Success\",\"data\":[{\"sekolahId\":\"SKL0002\"}]}";
        try (FakeServer server = new FakeServer(200, body)) {
            assertFalse(client(server.baseUrl()).isDipetakan("DPR0001", "SKL0001"));
        }
    }

    @Test
    @DisplayName("GIVEN data null WHEN getSekolahIdByDapur THEN set kosong")
    void getSekolahIdByDapur_NullData_Empty() throws Exception {
        try (FakeServer server = new FakeServer(200, "{\"status\":200,\"message\":\"Success\",\"data\":null}")) {
            assertTrue(client(server.baseUrl()).getSekolahIdByDapur("DPR0001").isEmpty());
        }
    }

    @Test
    @DisplayName("GIVEN MBG3 membalas 404 WHEN isDipetakan THEN false")
    void isDipetakan_NotFound_False() throws Exception {
        try (FakeServer server = new FakeServer(404, "{}")) {
            assertFalse(client(server.baseUrl()).isDipetakan("DPR0001", "SKL0001"));
        }
    }

    @Test
    @DisplayName("GIVEN MBG3 error 500 WHEN getSekolahIdByDapur THEN ApiException 503")
    void getSekolahIdByDapur_ServerError_Throws503() throws Exception {
        try (FakeServer server = new FakeServer(500, "{}")) {
            ApiException ex = assertThrows(ApiException.class, () -> client(server.baseUrl()).getSekolahIdByDapur("DPR0001"));
            assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
        }
    }

    @Test
    @DisplayName("GIVEN MBG3 mati WHEN isDipetakan THEN ApiException 503")
    void isDipetakan_Unreachable_Throws503() throws Exception {
        ApiException ex = assertThrows(ApiException.class,
                () -> client(FakeServer.deadUrl()).isDipetakan("DPR0001", "SKL0001"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
    }
}
