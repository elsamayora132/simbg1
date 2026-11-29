package apap.ti._6.simbg_2406353250_be.clients;

import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.ExternalResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.RekapPenerimaResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahResponse;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

@Component
public class SekolahClientImpl implements SekolahClient {

    private final RestClient restClient;

    public SekolahClientImpl(RestClient.Builder builder,
                             @Value("${mbg2.base-url}") String baseUrl,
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
    public List<SekolahResponse> getAllSekolah() {
        return panggil(() -> {
            ExternalResponse<List<SekolahResponse>> res = restClient.get()
                    .uri("/api/internal/sekolah")
                    .retrieve()
                    .body(new ParameterizedTypeReference<ExternalResponse<List<SekolahResponse>>>() {});
            return (res == null || res.data() == null) ? List.<SekolahResponse>of() : res.data();
        });
    }

    @Override
    public Optional<SekolahResponse> getSekolahById(String sekolahId) {
        return panggilNullable(() -> {
            ExternalResponse<SekolahResponse> res = restClient.get()
                    .uri("/api/internal/sekolah/{sekolahId}", sekolahId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<ExternalResponse<SekolahResponse>>() {});
            return res == null ? null : res.data();
        });
    }

    @Override
    public Optional<RekapPenerimaResponse> getRekapPenerima(String sekolahId) {
        return panggilNullable(() -> {
            ExternalResponse<RekapPenerimaResponse> res = restClient.get()
                    .uri("/api/internal/penerima/rekap?sekolahId={id}", sekolahId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<ExternalResponse<RekapPenerimaResponse>>() {});
            return res == null ? null : res.data();
        });
    }

    // 404 dari SIMBG2 berarti data tidak ada; error lain berarti layanan tidak tersedia (503)
    private <T> Optional<T> panggilNullable(Supplier<T> call) {
        try {
            return Optional.ofNullable(call.get());
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException | IllegalArgumentException e) {
            throw new ApiException("Layanan sekolah tidak tersedia", 503);
        }
    }

    private <T> T panggil(Supplier<T> call) {
        try {
            return call.get();
        } catch (RestClientException | IllegalArgumentException e) {
            throw new ApiException("Layanan sekolah tidak tersedia", 503);
        }
    }
}