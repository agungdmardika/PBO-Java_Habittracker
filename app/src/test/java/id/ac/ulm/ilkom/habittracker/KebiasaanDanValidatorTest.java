package id.ac.ulm.ilkom.habittracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import id.ac.ulm.ilkom.habittracker.model.Kebiasaan;
import id.ac.ulm.ilkom.habittracker.model.ValidatorKebiasaan;
import java.util.Map;
import org.junit.Test;

public class KebiasaanDanValidatorTest {

    @Test
    public void tandaiDanBatalkanMengubahStatusSertaTotal() {
        Kebiasaan kebiasaan = new Kebiasaan("Membaca Buku", "15 menit");
        kebiasaan.tandaiSelesai();
        kebiasaan.tandaiSelesai();
        assertTrue(kebiasaan.isSelesaiHariIni());
        assertEquals(1, kebiasaan.getTotalHariTercapai());

        kebiasaan.batalkanSelesai();
        kebiasaan.batalkanSelesai();
        assertFalse(kebiasaan.isSelesaiHariIni());
        assertEquals(0, kebiasaan.getTotalHariTercapai());
    }

    @Test
    public void ubahStatusHariIniDanResetHarian() {
        Kebiasaan kebiasaan = new Kebiasaan(1, "Olahraga Pagi", "Jogging", false, 2);
        kebiasaan.ubahStatusHariIni();
        assertTrue(kebiasaan.isSelesaiHariIni());
        assertEquals(3, kebiasaan.getTotalHariTercapai());

        kebiasaan.resetHarian();
        assertFalse(kebiasaan.isSelesaiHariIni());
        assertEquals(3, kebiasaan.getTotalHariTercapai());

        kebiasaan.ubahStatusHariIni();
        assertTrue(kebiasaan.isSelesaiHariIni());
        assertEquals(4, kebiasaan.getTotalHariTercapai());

        kebiasaan.ubahStatusHariIni();
        assertFalse(kebiasaan.isSelesaiHariIni());
        assertEquals(3, kebiasaan.getTotalHariTercapai());
    }

    @Test(expected = IllegalArgumentException.class)
    public void namaKosongDitolak() {
        new Kebiasaan("   ", "Catatan");
    }

    @Test(expected = IllegalArgumentException.class)
    public void totalHariNegatifDitolak() {
        new Kebiasaan(1, "Minum Air", "2 liter", false, -1);
    }

    @Test
    public void catatanNullMenjadiTeksKosong() {
        Kebiasaan kebiasaan = new Kebiasaan("Meditasi", null);
        assertEquals("", kebiasaan.getCatatan());
    }

    @Test
    public void salinMembuatSalinanTerpisahYangTidakIkutBerubah() {
        Kebiasaan asli = new Kebiasaan(5, "Membaca Buku", "15 menit", false, 3);
        Kebiasaan salinan = asli.salin();
        asli.tandaiSelesai();
        assertFalse(salinan.isSelesaiHariIni());
        assertEquals(3, salinan.getTotalHariTercapai());
        assertEquals(asli.getId(), salinan.getId());
    }

    @Test
    public void validatorMenerimaInputValidDanMenolakInputSalah() {
        assertTrue(ValidatorKebiasaan.periksa("Membaca Buku", "15 menit sebelum tidur").isEmpty());

        String namaTerlaluPanjang = "A".repeat(61);
        String catatanTerlaluPanjang = "B".repeat(121);
        Map<String, String> kesalahanKosong = ValidatorKebiasaan.periksa("   ", catatanTerlaluPanjang);
        assertEquals(2, kesalahanKosong.size());
        assertTrue(kesalahanKosong.containsKey(ValidatorKebiasaan.KOLOM_NAMA));
        assertTrue(kesalahanKosong.containsKey(ValidatorKebiasaan.KOLOM_CATATAN));

        Map<String, String> kesalahanPanjang = ValidatorKebiasaan.periksa(namaTerlaluPanjang, "");
        assertEquals(1, kesalahanPanjang.size());
        assertTrue(kesalahanPanjang.containsKey(ValidatorKebiasaan.KOLOM_NAMA));
    }
}
