package apap.ti._6.simbg_2406353250_be.controllers;

import apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.CreateBahanBakuRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.bahanbaku.UpdateBahanBakuRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.AjukanMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.CreateMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.ReviewMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.UpdateSekolahTujuanRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resep.CreateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resep.UpdateResepRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.resepbahan.UpdateResepBahanRequest;
import apap.ti._6.simbg_2406353250_be.services.bahanbaku.BahanBakuService;
import apap.ti._6.simbg_2406353250_be.services.home.HomeService;
import apap.ti._6.simbg_2406353250_be.services.internal.InternalService;
import apap.ti._6.simbg_2406353250_be.services.kelompoksasaran.KelompokSasaranService;
import apap.ti._6.simbg_2406353250_be.services.menusiklus.MenuSiklusService;
import apap.ti._6.simbg_2406353250_be.services.resep.ResepService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

// Controller hanya mendelegasikan ke service, jadi diuji sebagai unit test biasa tanpa Spring context
class ControllersTest {

    @Test
    @DisplayName("BahanBakuController mendelegasikan semua endpoint ke service")
    void bahanBakuController() {
        BahanBakuService s = mock(BahanBakuService.class);
        BahanBakuController c = new BahanBakuController(s);
        UpdateBahanBakuRequest upd = mock(UpdateBahanBakuRequest.class);
        when(upd.getId()).thenReturn("BHN0001");

        assertNotNull(c.getAllBahanBaku());
        assertNotNull(c.getBahanBakuById("BHN0001"));
        assertNotNull(c.createBahanBaku(mock(CreateBahanBakuRequest.class)));
        assertNotNull(c.updateBahanBaku(upd));
        assertNotNull(c.deleteBahanBaku("BHN0001"));

        verify(s).getAllBahanBaku();
        verify(s).getBahanBakuById("BHN0001");
        verify(s).updateBahanBaku("BHN0001", upd);
        verify(s).softDeleteBahanBaku("BHN0001");
    }

    @Test
    @DisplayName("HomeController dan KelompokSasaranController mendelegasikan ke service")
    void homeDanKelompok() {
        HomeService h = mock(HomeService.class);
        KelompokSasaranService k = mock(KelompokSasaranService.class);

        assertNotNull(new HomeController(h).getDashboardSummary());
        KelompokSasaranController kc = new KelompokSasaranController(k);
        assertNotNull(kc.getAllKelompokSasaran());
        assertNotNull(kc.getKelompokSasaranById("KLS01"));

        verify(h).getDashboardSummary();
        verify(k).getAllKelompokSasaran();
        verify(k).getKelompokSasaranById("KLS01");
    }

    @Test
    @DisplayName("InternalController mendelegasikan semua endpoint internal ke service")
    void internalController() {
        InternalService s = mock(InternalService.class);
        InternalController c = new InternalController(s);
        LocalDate tgl = LocalDate.of(2026, 12, 1);

        assertNotNull(c.getNamaMenu("MNS0001"));
        assertNotNull(c.getDaftarBahanBaku(null));
        assertNotNull(c.getDaftarMenuSiklus("SKL0001", tgl, "Disetujui"));
        assertNotNull(c.getKebutuhanBahan("MNS0001"));

        verify(s).getNamaMenu("MNS0001");
        verify(s).getDaftarBahanBaku(null);
        verify(s).getDaftarMenuSiklus("SKL0001", tgl, "Disetujui");
        verify(s).getKebutuhanBahan("MNS0001");
    }

    @Test
    @DisplayName("ResepController mendelegasikan semua endpoint ke service")
    void resepController() {
        ResepService s = mock(ResepService.class);
        ResepController c = new ResepController(s);
        CreateResepRequest create = mock(CreateResepRequest.class);
        UpdateResepRequest upd = mock(UpdateResepRequest.class);
        UpdateResepBahanRequest bahan = mock(UpdateResepBahanRequest.class);
        when(upd.getId()).thenReturn("RSP0001");
        when(bahan.getId()).thenReturn("RSP0001");

        assertNotNull(c.getAllResep());
        assertNotNull(c.getResepById("RSP0001"));
        assertNotNull(c.createResep(create));
        assertNotNull(c.updateResep(upd));
        assertNotNull(c.updateResepBahan(bahan));
        assertNotNull(c.deleteResep("RSP0001"));

        verify(s).getAllResep();
        verify(s).getResepById("RSP0001");
        verify(s).createResep(create);
        verify(s).updateResep("RSP0001", upd);
        verify(s).updateResepBahan("RSP0001", bahan);
        verify(s).softDeleteResep("RSP0001");
    }

    @Test
    @DisplayName("MenuSiklusController mendelegasikan semua endpoint ke service")
    void menuSiklusController() {
        MenuSiklusService s = mock(MenuSiklusService.class);
        MenuSiklusController c = new MenuSiklusController(s);
        CreateMenuSiklusRequest create = mock(CreateMenuSiklusRequest.class);
        ReviewMenuSiklusRequest review = mock(ReviewMenuSiklusRequest.class);
        UpdateSekolahTujuanRequest tujuan = mock(UpdateSekolahTujuanRequest.class);
        AjukanMenuSiklusRequest ajukan = mock(AjukanMenuSiklusRequest.class);
        when(ajukan.getId()).thenReturn("MNS0001");
        when(review.getId()).thenReturn("MNS0001");

        assertNotNull(c.getAllMenuSiklus());
        assertNotNull(c.getStatistik("bulan", "2026"));
        assertNotNull(c.getMenuSiklusById("MNS0001"));
        assertNotNull(c.createMenuSiklus(create));
        assertNotNull(c.ajukan(ajukan));
        assertNotNull(c.review(review));
        assertNotNull(c.deleteMenuSiklus("MNS0001"));
        assertNotNull(c.getDaftarSekolah("DPR0001"));
        assertNotNull(c.getRekapPenerima("SKL0001"));
        assertNotNull(c.updateSekolahTujuan("MNS0001", tujuan));

        verify(s).getAllMenuSiklus();
        verify(s).getStatistik("bulan", "2026");
        verify(s).getMenuSiklusById("MNS0001");
        verify(s).createMenuSiklus(create);
        verify(s).ajukanMenuSiklus("MNS0001");
        verify(s).reviewMenuSiklus("MNS0001", review);
        verify(s).softDeleteMenuSiklus("MNS0001");
        verify(s).getDaftarSekolahAktif("DPR0001");
        verify(s).getRekapPenerima("SKL0001");
        verify(s).updateSekolahTujuan("MNS0001", tujuan);
    }
}