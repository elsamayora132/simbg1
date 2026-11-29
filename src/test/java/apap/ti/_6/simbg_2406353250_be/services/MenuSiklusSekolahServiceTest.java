package apap.ti._6.simbg_2406353250_be.services;

import apap.ti._6.simbg_2406353250_be.clients.PemetaanSekolahClient;
import apap.ti._6.simbg_2406353250_be.clients.SekolahClient;
import apap.ti._6.simbg_2406353250_be.clients.StokClient;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.CreateMenuSiklusRequest;
import apap.ti._6.simbg_2406353250_be.dto.requests.menusiklus.UpdateSekolahTujuanRequest;
import apap.ti._6.simbg_2406353250_be.dto.responses.menusiklus.MenuSiklusResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.RekapPenerimaResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.sekolah.SekolahTujuanResponse;
import apap.ti._6.simbg_2406353250_be.dto.responses.stok.StokItem;
import apap.ti._6.simbg_2406353250_be.exceptions.ApiException;
import apap.ti._6.simbg_2406353250_be.models.BahanBaku;
import apap.ti._6.simbg_2406353250_be.models.KelompokSasaran;
import apap.ti._6.simbg_2406353250_be.models.MenuSiklus;
import apap.ti._6.simbg_2406353250_be.models.Resep;
import apap.ti._6.simbg_2406353250_be.models.ResepBahan;
import apap.ti._6.simbg_2406353250_be.repo.KelompokSasaranRepository;
import apap.ti._6.simbg_2406353250_be.repo.MenuSiklusRepository;
import apap.ti._6.simbg_2406353250_be.repo.ResepRepository;
import apap.ti._6.simbg_2406353250_be.security.CurrentUser;
import apap.ti._6.simbg_2406353250_be.services.menusiklus.MenuSiklusServiceImpl;
import apap.ti._6.simbg_2406353250_be.utils.IdGeneratorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Menguji fitur TK: sekolah tujuan, rekap penerima, nama sekolah pada menu, dan stok layak
@ExtendWith(MockitoExtension.class)
class MenuSiklusSekolahServiceTest {

    @Mock private MenuSiklusRepository menuSiklusRepository;
    @Mock private KelompokSasaranRepository kelompokSasaranRepository;
    @Mock private ResepRepository resepRepository;
    @Mock private IdGeneratorService idGeneratorService;
    @Mock private SekolahClient sekolahClient;
    @Mock private PemetaanSekolahClient pemetaanClient;
    @Mock private StokClient stokClient;
    @Mock private CurrentUser currentUser;

    @InjectMocks
    private MenuSiklusServiceImpl service;

    private KelompokSasaran ks;
    private BahanBaku bahan;
    private Resep resep;
    private MenuSiklus menu;

    private static SekolahResponse sekolah(String id, String nama, String status) {
        return new SekolahResponse(id, nama, "SD", status);
    }

    @BeforeEach
    void setUp() {
        ks = KelompokSasaran.builder().id("KLS01").nama("PAUD/TK").build();
        bahan = BahanBaku.builder().id("BHN0001").nama("Daging Ayam").satuan("GRAM")
                .hargaPerSatuan(100.0).dapurId("DPR0001").build();
        resep = Resep.builder().id("RSP0001").kelompokSasaran(ks).namaMenu("Nasi Ayam")
                .status("Layak").biayaPerPorsi(10000.0).dapurId("DPR0001")
                .listOfResepBahan(new ArrayList<>()).build();
        resep.getListOfResepBahan().add(ResepBahan.builder()
                .id("RSB0001").resep(resep).bahan(bahan).jumlah(50.0).build());
        menu = MenuSiklus.builder().id("MNS0001").kelompokSasaran(ks).resep(resep)
                .tanggal(LocalDate.now().plusDays(1)).targetPenerima(100)
                .status("Draft").dapurId("DPR0001").build();

        lenient().when(currentUser.canAccess(any())).thenReturn(true);
        lenient().when(currentUser.id()).thenReturn("USR0001");
    }

    // ===== GET /api/menu/sekolah =====

    @Test
    @DisplayName("ADMIN tanpa dapurId: hanya sekolah Aktif, tanpa memanggil pemetaan")
    void daftarSekolah_GlobalTanpaDapur() {
        when(currentUser.isGlobal()).thenReturn(true);
        when(sekolahClient.getAllSekolah()).thenReturn(List.of(
                sekolah("SKL0001", "SDN 1", "Aktif"), sekolah("SKL0002", "SDN 2", "Nonaktif")));

        List<SekolahResponse> result = service.getDaftarSekolahAktif(null);

        assertEquals(1, result.size());
        assertEquals("SKL0001", result.get(0).id());
        verify(pemetaanClient, never()).getSekolahIdByDapur(any());
    }

    @Test
    @DisplayName("ADMIN dengan dapurId: difilter sesuai pemetaan MBG3")
    void daftarSekolah_GlobalDenganDapur() {
        when(currentUser.isGlobal()).thenReturn(true);
        when(sekolahClient.getAllSekolah()).thenReturn(List.of(
                sekolah("SKL0001", "SDN 1", "Aktif"), sekolah("SKL0002", "SDN 2", "Aktif")));
        when(pemetaanClient.getSekolahIdByDapur("DPR0001")).thenReturn(Set.of("SKL0002"));

        List<SekolahResponse> result = service.getDaftarSekolahAktif(" DPR0001 ");

        assertEquals(1, result.size());
        assertEquals("SKL0002", result.get(0).id());
    }

    @Test
    @DisplayName("ADMIN dengan dapurId kosong: dianggap tanpa dapur")
    void daftarSekolah_GlobalDapurKosong() {
        when(currentUser.isGlobal()).thenReturn(true);
        when(sekolahClient.getAllSekolah()).thenReturn(List.of(sekolah("SKL0001", "SDN 1", "Aktif")));

        assertEquals(1, service.getDaftarSekolahAktif("  ").size());
        verify(pemetaanClient, never()).getSekolahIdByDapur(any());
    }

    @Test
    @DisplayName("AHLI_GIZI: memakai dapurId dari token")
    void daftarSekolah_NonGlobalPakaiDapurToken() {
        when(currentUser.isGlobal()).thenReturn(false);
        when(currentUser.resolveDapurId(null)).thenReturn("DPR0001");
        when(sekolahClient.getAllSekolah()).thenReturn(List.of(
                sekolah("SKL0001", "SDN 1", "Aktif"), sekolah("SKL0002", "SDN 2", "Aktif")));
        when(pemetaanClient.getSekolahIdByDapur("DPR0001")).thenReturn(Set.of("SKL0001"));

        List<SekolahResponse> result = service.getDaftarSekolahAktif("DPR9999");

        assertEquals(1, result.size());
        assertEquals("SKL0001", result.get(0).id());
    }

    // ===== GET rekap penerima =====

    @Test
    @DisplayName("Format sekolahId salah: 400 dan MBG2 tidak dipanggil")
    void rekap_FormatSalah() {
        ApiException ex = assertThrows(ApiException.class, () -> service.getRekapPenerima("SKL12"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
        verifyNoInteractions(sekolahClient);
    }

    @Test
    @DisplayName("sekolahId null: 400")
    void rekap_Null() {
        ApiException ex = assertThrows(ApiException.class, () -> service.getRekapPenerima(null));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    @DisplayName("Sekolah tidak ditemukan: 404")
    void rekap_TidakDitemukan() {
        when(sekolahClient.getRekapPenerima("SKL0001")).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class, () -> service.getRekapPenerima("SKL0001"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    @DisplayName("Rekap ditemukan: jumlah penerima aktif dikembalikan")
    void rekap_Berhasil() {
        when(sekolahClient.getRekapPenerima("SKL0001"))
                .thenReturn(Optional.of(new RekapPenerimaResponse("SKL0001", 120L)));

        assertEquals(120L, service.getRekapPenerima("SKL0001").jumlahPenerimaAktif());
    }

    // ===== PUT sekolah-tujuan =====

    @Test
    @DisplayName("Draft + sekolah Aktif + dipetakan: sekolah tujuan tersimpan")
    void sekolahTujuan_Berhasil() {
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(sekolahClient.getSekolahById("SKL0001")).thenReturn(Optional.of(sekolah("SKL0001", "SDN 1", "Aktif")));
        when(pemetaanClient.isDipetakan("DPR0001", "SKL0001")).thenReturn(true);

        SekolahTujuanResponse result = service.updateSekolahTujuan("MNS0001", new UpdateSekolahTujuanRequest("SKL0001"));

        assertEquals("MNS0001", result.id());
        assertEquals("SKL0001", result.sekolahId());
        assertEquals("SKL0001", menu.getSekolahId());
        verify(menuSiklusRepository).save(menu);
    }

    @Test
    @DisplayName("Menu berstatus Review juga boleh diubah")
    void sekolahTujuan_ReviewBoleh() {
        menu.setStatus("Review");
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(sekolahClient.getSekolahById("SKL0001")).thenReturn(Optional.of(sekolah("SKL0001", "SDN 1", "Aktif")));
        when(pemetaanClient.isDipetakan("DPR0001", "SKL0001")).thenReturn(true);

        assertEquals("SKL0001", service.updateSekolahTujuan("MNS0001", new UpdateSekolahTujuanRequest("SKL0001")).sekolahId());
    }

    @Test
    @DisplayName("Menu Disetujui: 409 dan MBG2 tidak dipanggil")
    void sekolahTujuan_StatusTidakBoleh() {
        menu.setStatus("Disetujui");
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));

        ApiException ex = assertThrows(ApiException.class,
                () -> service.updateSekolahTujuan("MNS0001", new UpdateSekolahTujuanRequest("SKL0001")));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verifyNoInteractions(sekolahClient);
    }

    @Test
    @DisplayName("Menu tidak ditemukan: 404")
    void sekolahTujuan_MenuTidakAda() {
        when(menuSiklusRepository.findById("MNS9999")).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class,
                () -> service.updateSekolahTujuan("MNS9999", new UpdateSekolahTujuanRequest("SKL0001")));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    @DisplayName("Sekolah tidak ditemukan: 404 dan tidak disimpan")
    void sekolahTujuan_SekolahTidakAda() {
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(sekolahClient.getSekolahById("SKL0001")).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class,
                () -> service.updateSekolahTujuan("MNS0001", new UpdateSekolahTujuanRequest("SKL0001")));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
        verify(menuSiklusRepository, never()).save(any());
    }

    @Test
    @DisplayName("Sekolah Nonaktif: 409 dan tidak disimpan")
    void sekolahTujuan_SekolahNonaktif() {
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(sekolahClient.getSekolahById("SKL0001")).thenReturn(Optional.of(sekolah("SKL0001", "SDN 1", "Nonaktif")));

        ApiException ex = assertThrows(ApiException.class,
                () -> service.updateSekolahTujuan("MNS0001", new UpdateSekolahTujuanRequest("SKL0001")));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(menuSiklusRepository, never()).save(any());
    }

    @Test
    @DisplayName("Sekolah tidak dipetakan ke dapur menu: 409 dan tidak disimpan")
    void sekolahTujuan_TidakDipetakan() {
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(sekolahClient.getSekolahById("SKL0001")).thenReturn(Optional.of(sekolah("SKL0001", "SDN 1", "Aktif")));
        when(pemetaanClient.isDipetakan("DPR0001", "SKL0001")).thenReturn(false);

        ApiException ex = assertThrows(ApiException.class,
                () -> service.updateSekolahTujuan("MNS0001", new UpdateSekolahTujuanRequest("SKL0001")));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(menuSiklusRepository, never()).save(any());
    }

    // ===== POST create dengan sekolahId =====

    private CreateMenuSiklusRequest request(String sekolahId) {
        return CreateMenuSiklusRequest.builder()
                .kelompokSasaranId("KLS01").resepId("RSP0001")
                .tanggal(LocalDate.now().plusDays(3)).targetPenerima(100)
                .sekolahId(sekolahId).build();
    }

    private void stubCreateDasar() {
        when(currentUser.resolveDapurId(any())).thenReturn("DPR0001");
        when(kelompokSasaranRepository.findById("KLS01")).thenReturn(Optional.of(ks));
        when(resepRepository.findByIdAndDeletedAtIsNull("RSP0001")).thenReturn(Optional.of(resep));
    }

    @Test
    @DisplayName("Create dengan sekolah valid: sekolahId tersimpan dan namaSekolah terisi")
    void create_DenganSekolah() {
        stubCreateDasar();
        when(sekolahClient.getSekolahById("SKL0001")).thenReturn(Optional.of(sekolah("SKL0001", "SDN 1", "Aktif")));
        when(pemetaanClient.isDipetakan("DPR0001", "SKL0001")).thenReturn(true);
        when(idGeneratorService.generateMenuSiklusId()).thenReturn("MNS0002");
        when(menuSiklusRepository.save(any(MenuSiklus.class))).thenAnswer(i -> i.getArgument(0));

        MenuSiklusResponse result = service.createMenuSiklus(request("SKL0001"));

        assertEquals("SKL0001", result.getSekolahId());
        assertEquals("SDN 1", result.getNamaSekolah());
        assertEquals("DPR0001", result.getDapurId());
        assertEquals("Draft", result.getStatus());
    }

    @Test
    @DisplayName("Create tanpa sekolahId: tersimpan tanpa sekolah dan MBG2/MBG3 tidak dipanggil")
    void create_TanpaSekolah() {
        stubCreateDasar();
        when(idGeneratorService.generateMenuSiklusId()).thenReturn("MNS0002");
        when(menuSiklusRepository.save(any(MenuSiklus.class))).thenAnswer(i -> i.getArgument(0));

        MenuSiklusResponse result = service.createMenuSiklus(request(null));

        assertNull(result.getSekolahId());
        assertEquals("-", result.getNamaSekolah());
        verifyNoInteractions(sekolahClient, pemetaanClient);
    }

    @Test
    @DisplayName("Create dengan sekolahId kosong: dianggap tanpa sekolah")
    void create_SekolahIdKosong() {
        stubCreateDasar();
        when(idGeneratorService.generateMenuSiklusId()).thenReturn("MNS0002");
        when(menuSiklusRepository.save(any(MenuSiklus.class))).thenAnswer(i -> i.getArgument(0));

        assertNull(service.createMenuSiklus(request("  ")).getSekolahId());
        verifyNoInteractions(sekolahClient);
    }

    @Test
    @DisplayName("Create dengan sekolah Nonaktif: 409 dan tidak disimpan")
    void create_SekolahNonaktif() {
        stubCreateDasar();
        when(sekolahClient.getSekolahById("SKL0001")).thenReturn(Optional.of(sekolah("SKL0001", "SDN 1", "Nonaktif")));

        ApiException ex = assertThrows(ApiException.class, () -> service.createMenuSiklus(request("SKL0001")));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(menuSiklusRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create dengan sekolah yang tidak ada: 404")
    void create_SekolahTidakAda() {
        stubCreateDasar();
        when(sekolahClient.getSekolahById("SKL0001")).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class, () -> service.createMenuSiklus(request("SKL0001")));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatus());
    }

    @Test
    @DisplayName("Create dengan sekolah tidak dipetakan ke dapur: 409")
    void create_TidakDipetakan() {
        stubCreateDasar();
        when(sekolahClient.getSekolahById("SKL0001")).thenReturn(Optional.of(sekolah("SKL0001", "SDN 1", "Aktif")));
        when(pemetaanClient.isDipetakan("DPR0001", "SKL0001")).thenReturn(false);

        ApiException ex = assertThrows(ApiException.class, () -> service.createMenuSiklus(request("SKL0001")));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(menuSiklusRepository, never()).save(any());
    }

    @Test
    @DisplayName("Create dengan resep milik dapur lain: 400")
    void create_ResepBukanDapurIni() {
        resep.setDapurId("DPR0002");
        stubCreateDasar();

        ApiException ex = assertThrows(ApiException.class, () -> service.createMenuSiklus(request(null)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());
    }

    @Test
    @DisplayName("MBG2 mati saat create: 503 diteruskan dan tidak disimpan")
    void create_MBG2Mati() {
        stubCreateDasar();
        when(sekolahClient.getSekolahById("SKL0001"))
                .thenThrow(new ApiException("Layanan sekolah tidak tersedia", 503));

        ApiException ex = assertThrows(ApiException.class, () -> service.createMenuSiklus(request("SKL0001")));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
        verify(menuSiklusRepository, never()).save(any());
    }

    // ===== GET list/detail: nama sekolah =====

    @Test
    @DisplayName("List: MBG2 dipanggil satu kali; sekolah tak dikenal -> '-'")
    void list_NamaSekolah() {
        MenuSiklus m2 = MenuSiklus.builder().id("MNS0002").kelompokSasaran(ks).resep(resep)
                .tanggal(LocalDate.now().plusDays(2)).targetPenerima(10).status("Draft")
                .dapurId("DPR0001").sekolahId("SKL9999").build();
        menu.setSekolahId("SKL0001");
        MenuSiklus m3 = MenuSiklus.builder().id("MNS0003").kelompokSasaran(ks).resep(resep)
                .tanggal(LocalDate.now().plusDays(3)).targetPenerima(10).status("Draft")
                .dapurId("DPR0001").build();
        when(menuSiklusRepository.findByDeletedAtIsNull()).thenReturn(List.of(menu, m2, m3));
        when(sekolahClient.getAllSekolah()).thenReturn(List.of(sekolah("SKL0001", "SDN 1", "Nonaktif")));

        List<MenuSiklusResponse> result = service.getAllMenuSiklus();

        assertEquals(3, result.size());
        // terurut tanggal terbaru dulu: m3, m2, menu
        assertEquals("-", result.get(0).getNamaSekolah());
        assertEquals("-", result.get(1).getNamaSekolah());
        assertEquals("SDN 1", result.get(2).getNamaSekolah());
        verify(sekolahClient, times(1)).getAllSekolah();
    }

    @Test
    @DisplayName("List tanpa satu pun sekolah: MBG2 tidak dipanggil")
    void list_TanpaSekolah_TidakMemanggilMBG2() {
        when(menuSiklusRepository.findByDeletedAtIsNull()).thenReturn(List.of(menu));

        assertEquals("-", service.getAllMenuSiklus().get(0).getNamaSekolah());
        verifyNoInteractions(sekolahClient);
    }

    @Test
    @DisplayName("List: menu milik dapur lain tidak ditampilkan")
    void list_FilterDapur() {
        when(currentUser.canAccess("DPR0001")).thenReturn(false);
        when(menuSiklusRepository.findByDeletedAtIsNull()).thenReturn(List.of(menu));

        assertTrue(service.getAllMenuSiklus().isEmpty());
    }

    @Test
    @DisplayName("Detail: nama sekolah diambil dari MBG2")
    void detail_NamaSekolah() {
        menu.setSekolahId("SKL0001");
        when(currentUser.isGlobal()).thenReturn(true);
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(sekolahClient.getSekolahById("SKL0001")).thenReturn(Optional.of(sekolah("SKL0001", "SDN 1", "Aktif")));

        assertEquals("SDN 1", service.getMenuSiklusById("MNS0001").getNamaSekolah());
    }

    @Test
    @DisplayName("Detail: sekolah tidak ditemukan -> '-'")
    void detail_SekolahTidakDitemukan() {
        menu.setSekolahId("SKL0001");
        when(currentUser.isGlobal()).thenReturn(true);
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(sekolahClient.getSekolahById("SKL0001")).thenReturn(Optional.empty());

        assertEquals("-", service.getMenuSiklusById("MNS0001").getNamaSekolah());
    }

    @Test
    @DisplayName("Detail: MBG2 mati tidak menggagalkan, nama sekolah '-'")
    void detail_MBG2Mati_TetapTampil() {
        menu.setSekolahId("SKL0001");
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(sekolahClient.getSekolahById("SKL0001")).thenThrow(new ApiException("Layanan sekolah tidak tersedia", 503));

        MenuSiklusResponse result = service.getMenuSiklusById("MNS0001");

        assertEquals("MNS0001", result.getId());
        assertEquals("-", result.getNamaSekolah());
    }

    @Test
    @DisplayName("List: MBG2 mati tidak menggagalkan, nama sekolah '-'")
    void list_MBG2Mati_TetapTampil() {
        menu.setSekolahId("SKL0001");
        when(menuSiklusRepository.findByDeletedAtIsNull()).thenReturn(List.of(menu));
        when(sekolahClient.getAllSekolah()).thenThrow(new ApiException("Layanan sekolah tidak tersedia", 503));

        List<MenuSiklusResponse> hasil = service.getAllMenuSiklus();

        assertEquals(1, hasil.size());
        assertEquals("-", hasil.get(0).getNamaSekolah());
    }

    @Test
    @DisplayName("Ajukan: MBG2 mati tidak menggagalkan, nama sekolah '-'")
    void ajukan_MBG2Mati_TetapBerhasil() {
        menu.setSekolahId("SKL0001");
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(menuSiklusRepository.save(any(MenuSiklus.class))).thenAnswer(i -> i.getArgument(0));
        when(sekolahClient.getSekolahById("SKL0001")).thenThrow(new ApiException("Layanan sekolah tidak tersedia", 503));

        MenuSiklusResponse result = service.ajukanMenuSiklus("MNS0001");

        assertEquals("Review", result.getStatus());
        assertEquals("-", result.getNamaSekolah());
    }

    // ===== Detail: stok layak =====

    @Test
    @DisplayName("Detail untuk AHLI_GIZI: stokLayak dan kondisiStok dari MBG4")
    void detail_StokLayak() {
        when(currentUser.isGlobal()).thenReturn(false);
        when(currentUser.resolveDapurId(null)).thenReturn("DPR0001");
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(stokClient.getStokByDapur("DPR0001"))
                .thenReturn(Map.of("BHN0001", new StokItem("BHN0001", 80.0, "AMAN")));

        MenuSiklusResponse result = service.getMenuSiklusById("MNS0001");

        assertEquals(80.0, result.getListOfBahan().get(0).getStokLayak());
        assertEquals("AMAN", result.getListOfBahan().get(0).getKondisiStok());
    }

    @Test
    @DisplayName("Detail: bahan tanpa data stok dibiarkan kosong")
    void detail_StokTidakAdaUntukBahan() {
        when(currentUser.isGlobal()).thenReturn(false);
        when(currentUser.resolveDapurId(null)).thenReturn("DPR0001");
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(stokClient.getStokByDapur("DPR0001")).thenReturn(Map.of());

        assertNull(service.getMenuSiklusById("MNS0001").getListOfBahan().get(0).getStokLayak());
    }

    @Test
    @DisplayName("Detail: MBG4 mati -> detail tetap tampil tanpa stok")
    void detail_MBG4Mati() {
        when(currentUser.isGlobal()).thenReturn(false);
        when(currentUser.resolveDapurId(null)).thenReturn("DPR0001");
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));
        when(stokClient.getStokByDapur("DPR0001")).thenThrow(new ApiException("Layanan stok tidak tersedia", 503));

        MenuSiklusResponse result = service.getMenuSiklusById("MNS0001");

        assertEquals("MNS0001", result.getId());
        assertNull(result.getListOfBahan().get(0).getStokLayak());
        assertNull(result.getListOfBahan().get(0).getKondisiStok());
    }

    @Test
    @DisplayName("Detail untuk ADMIN/KOORDINATOR: MBG4 tidak dipanggil")
    void detail_GlobalTanpaStok() {
        when(currentUser.isGlobal()).thenReturn(true);
        when(menuSiklusRepository.findById("MNS0001")).thenReturn(Optional.of(menu));

        service.getMenuSiklusById("MNS0001");

        verifyNoInteractions(stokClient);
    }
}
