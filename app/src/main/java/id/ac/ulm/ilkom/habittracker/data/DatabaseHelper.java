package id.ac.ulm.ilkom.habittracker.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String NAMA_DATABASE = "habit_tracker.db";
    public static final String TABEL_KEBIASAAN = "kebiasaan";
    public static final String KOLOM_ID = "id";
    public static final String KOLOM_NAMA = "nama";
    public static final String KOLOM_CATATAN = "catatan";
    public static final String KOLOM_SELESAI_HARI_INI = "selesai_hari_ini";
    public static final String KOLOM_TOTAL_HARI_TERCAPAI = "total_hari_tercapai";

    private static final int VERSI_DATABASE = 1;

    public DatabaseHelper(Context konteks) {
        super(konteks.getApplicationContext(), NAMA_DATABASE, null, VERSI_DATABASE);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        String perintahBuatTabel = "CREATE TABLE " + TABEL_KEBIASAAN + " ("
                + KOLOM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + KOLOM_NAMA + " TEXT NOT NULL, "
                + KOLOM_CATATAN + " TEXT, "
                + KOLOM_SELESAI_HARI_INI + " INTEGER NOT NULL DEFAULT 0, "
                + KOLOM_TOTAL_HARI_TERCAPAI + " INTEGER NOT NULL DEFAULT 0 CHECK ("
                + KOLOM_TOTAL_HARI_TERCAPAI + " >= 0))";
        database.execSQL(perintahBuatTabel);
        isiDataKebiasaanAwal(database);
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int versiLama, int versiBaru) {
    }

    private void isiDataKebiasaanAwal(SQLiteDatabase database) {
        Object[][] daftarAwal = {
                {"Membaca Buku", "15 menit sebelum tidur", 1, 4},
                {"Olahraga Pagi", "Jogging ringan 20 menit", 0, 2},
                {"Minum Air 8 Gelas", "Minimal 2 liter sehari", 1, 7},
                {"Belajar PBO Java", "Latihan kode 30 menit", 0, 3}
        };

        for (Object[] baris : daftarAwal) {
            ContentValues nilai = new ContentValues();
            nilai.put(KOLOM_NAMA, (String) baris[0]);
            nilai.put(KOLOM_CATATAN, (String) baris[1]);
            nilai.put(KOLOM_SELESAI_HARI_INI, (Integer) baris[2]);
            nilai.put(KOLOM_TOTAL_HARI_TERCAPAI, (Integer) baris[3]);
            database.insert(TABEL_KEBIASAAN, null, nilai);
        }
    }
}
