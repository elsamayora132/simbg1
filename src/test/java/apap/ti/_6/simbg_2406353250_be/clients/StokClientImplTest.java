package apap.ti._6.simbg_2406353250_be.clients;

import apap.ti._6.simbg_2406353250_be.dto.responses.stok.StokItem;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StokClientImplTest {

    private StokClientImpl client(String baseUrl) {
        return new StokClientImpl(RestClient.builder(), baseUrl, "kunci-test");
    }

    @Test
    @DisplayName("GIVEN MBG4 membalas daftar stok WHEN getStokByDapur THEN dipetakan per bahanBakuId")
    void getStokByDapur_Success() throws Exception {
        String body = "{\"status\":200,\"message\":\"Success\",\"data\":["
                + "{\"bahanBakuId\":\"BHN0001\",\"stokLayak\":50.5,\"kondisiStok\":\"AMAN\",\"lain\":1},"
                + "{\"bahanBakuId\":\"BHN0002\",\"stokLayak\":2.0,\"kondisiStok\":\"STOK_RENDAH\"}]}";
        try (FakeServer server = new FakeServer(200, body)) {
            Map<String, StokItem> result = client(server.baseUrl()).getStokByDapur("DPR0001");

            assertEquals(2, result.size());
            assertEquals(50.5, result.get("BHN0001").stokLayak());
            assertEquals("STOK_RENDAH", result.get("BHN0002").kondisiStok());
            assertEquals("kunci-test", server.lastApiKey.get());
            assertTrue(server.lastUri.get().contains("dapurId=DPR0001"));
        }
    }

    @Test
    @DisplayName("GIVEN data null WHEN getStokByDapur THEN map kosong")
    void getStokByDapur_NullData_Empty() throws Exception {
        try (FakeServer server = new FakeServer(200, "{\"status\":200,\"message\":\"Success\",\"data\":null}")) {
            assertTrue(client(server.baseUrl()).getStokByDapur("DPR0001").isEmpty());
        }
    }

    @Test
    @DisplayName("GIVEN MBG4 error 500 WHEN getStokByDapur THEN ApiException 503")
    void getStokByDapur_ServerError_Throws503() throws Exception {
        try (FakeServer server = new FakeServer(500, "{}")) {
            ApiException ex = assertThrows(ApiException.class, () -> client(server.baseUrl()).getStokByDapur("DPR0001"));
            assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
        }
    }

    @Test
    @DisplayName("GIVEN MBG4 mati WHEN getStokByDapur THEN ApiException 503")
    void getStokByDapur_Unreachable_Throws503() throws Exception {
        ApiException ex = assertThrows(ApiException.class, () -> client(FakeServer.deadUrl()).getStokByDapur("DPR0001"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
    }
}
