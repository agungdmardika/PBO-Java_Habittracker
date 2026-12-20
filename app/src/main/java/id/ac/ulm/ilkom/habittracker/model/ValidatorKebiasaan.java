package id.ac.ulm.ilkom.habittracker.model;

import java.util.HashMap;
import java.util.Map;

public final class ValidatorKebiasaan {
    public static final String KOLOM_NAMA = "nama";
    public static final String KOLOM_CATATAN = "catatan";

    private static final int BATAS_PANJANG_NAMA = 60;
    private static final int BATAS_PANJANG_CATATAN = 120;

    private ValidatorKebiasaan() {
    }

    public static Map<String, String> periksa(String nama, String catatan) {
        Map<String, String> daftarKesalahan = new HashMap<>();
        String namaBersih = nama == null ? "" : nama.trim();
        String catatanBersih = catatan == null ? "" : catatan.trim();

        if (namaBersih.isEmpty()) {
            daftarKesalahan.put(KOLOM_NAMA, "Nama kebiasaan wajib diisi");
        } else if (namaBersih.length() > BATAS_PANJANG_NAMA) {
            daftarKesalahan.put(KOLOM_NAMA, "Nama kebiasaan maksimal 60 karakter");
        }

        if (catatanBersih.length() > BATAS_PANJANG_CATATAN) {
            daftarKesalahan.put(KOLOM_CATATAN, "Catatan maksimal 120 karakter");
        }

        return daftarKesalahan;
    }
}
