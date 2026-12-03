package apap.ti._6.simbg_2406353250_be.clients;

import tools.jackson.databind.JsonNode;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.ExternalResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.HashSet;
import java.util.Set;

// CATATAN: bentuk respons SIMBG3 belum tertulis rinci di dokumen. Parsing dibuat longgar:
// data boleh berupa array atau objek, dan id sekolah dibaca dari field "sekolahId" atau "id".
// Sesuaikan dengan pemegang MBG3 jika berbeda.
@Component
public class PemetaanSekolahClientImpl implements PemetaanSekolahClient {

    private final RestClient restClient;

    public PemetaanSekolahClientImpl(RestClient.Builder builder,
                                     @Value("${mbg3.base-url}") String baseUrl,
                                     @Value("${api.key}") String apiKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);
        this.restClient = builder
                .baseUrl(baseUrl)
                .defaultHeader("X-API-KEY", apiKey)
                .requestFactory(factory)
                .build();
    }

    @Override
    public Set<String> getSekolahIdByDapur(String dapurId) {
        return ambil("/api/internal/pemetaan-sekolah?dapurId={dapurId}", dapurId, null);
    }

    @Override
    public boolean isDipetakan(String dapurId, String sekolahId) {
        return ambil("/api/internal/pemetaan-sekolah?dapurId={dapurId}&sekolahId={sekolahId}",
                dapurId, sekolahId).contains(sekolahId);
    }

    private Set<String> ambil(String uri, String dapurId, String sekolahId) {
        try {
            ExternalResponse<JsonNode> res = (sekolahId == null
                    ? restClient.get().uri(uri, dapurId)
                    : restClient.get().uri(uri, dapurId, sekolahId))
                    .retrieve()
                    .body(new ParameterizedTypeReference<ExternalResponse<JsonNode>>() {});
            Set<String> hasil = new HashSet<>();
            if (res != null && res.data() != null) {
                JsonNode data = res.data();
                if (data.isArray()) {
                    data.forEach(n -> tambah(hasil, n));
                } else {
                    tambah(hasil, data);
                }
            }
            return hasil;
        } catch (HttpClientErrorException.NotFound e) {
            return new HashSet<>();
        } catch (RestClientException e) {
            throw new ApiException("Layanan pemetaan sekolah tidak tersedia", 503);
        }
    }

    private void tambah(Set<String> hasil, JsonNode node) {
        JsonNode id = node.hasNonNull("sekolahId") ? node.get("sekolahId") : node.get("id");
        if (id != null && !id.isNull()) {
            hasil.add(id.asText());
        }
    }
}
