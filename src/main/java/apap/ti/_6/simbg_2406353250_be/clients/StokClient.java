package apap.ti._6.simbg_2406353250_be.clients;

import apap.ti._6.simbg_2406353250_be.dto.responses.stok.StokItem;

import java.util.Map;

// Client ke endpoint internal SIMBG4. Hasil dipetakan berdasarkan bahanBakuId.
// Jika SIMBG4 tidak tersedia, implementasi melempar ApiException 503.
public interface StokClient {
    Map<String, StokItem> getStokByDapur(String dapurId);
}
