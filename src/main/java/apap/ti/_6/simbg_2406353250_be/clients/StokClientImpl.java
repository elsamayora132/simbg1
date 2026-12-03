package apap.ti._6.simbg_2406353250_be.clients;

import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.ExternalResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.stok.StokItem;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class StokClientImpl implements StokClient {

    private final RestClient restClient;

    public StokClientImpl(RestClient.Builder builder,
                          @Value("${mbg4.base-url}") String baseUrl,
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
    public Map<String, StokItem> getStokByDapur(String dapurId) {
        try {
            ExternalResponse<List<StokItem>> res = restClient.get()
                    .uri("/api/internal/persediaan?dapurId={dapurId}", dapurId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<ExternalResponse<List<StokItem>>>() {});
            Map<String, StokItem> hasil = new HashMap<>();
            if (res != null && res.data() != null) {
                res.data().forEach(s -> hasil.put(s.bahanBakuId(), s));
            }
            return hasil;
        } catch (RestClientException | IllegalArgumentException e) {
            throw new ApiException("Layanan stok tidak tersedia", 503);
        }
    }
}
