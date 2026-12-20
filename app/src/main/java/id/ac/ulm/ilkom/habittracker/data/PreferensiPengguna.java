package id.ac.ulm.ilkom.habittracker.data;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferensiPengguna {
    private static final String NAMA_BERKAS = "pengaturan_habit_tracker";
    private static final String KUNCI_NAMA_PENGGUNA = "nama_pengguna";
    private static final String KUNCI_PENCARIAN_TERAKHIR = "pencarian_terakhir";

    private final SharedPreferences penyimpananPreferensi;

    public PreferensiPengguna(Context konteks) {
        penyimpananPreferensi = konteks.getApplicationContext()
                .getSharedPreferences(NAMA_BERKAS, Context.MODE_PRIVATE);
    }

    public String ambilNamaPengguna() {
        return penyimpananPreferensi.getString(KUNCI_NAMA_PENGGUNA, "");
    }

    public void simpanNamaPengguna(String namaPengguna) {
        penyimpananPreferensi.edit().putString(KUNCI_NAMA_PENGGUNA, namaPengguna).apply();
    }

    public String ambilPencarianTerakhir() {
        return penyimpananPreferensi.getString(KUNCI_PENCARIAN_TERAKHIR, "");
    }

    public void simpanPencarianTerakhir(String kataKunci) {
        penyimpananPreferensi.edit().putString(KUNCI_PENCARIAN_TERAKHIR, kataKunci).apply();
    }
}
