package id.ac.ulm.ilkom.habittracker.data;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import id.ac.ulm.ilkom.habittracker.model.Kebiasaan;
import java.util.ArrayList;
import java.util.List;

public class SqliteKebiasaanRepository implements KebiasaanRepository {
    private final DatabaseHelper pembantuDatabase;

    public SqliteKebiasaanRepository(DatabaseHelper pembantuDatabase) {
        this.pembantuDatabase = pembantuDatabase;
    }

    @Override
    public List<Kebiasaan> cariKebiasaan(String kataKunci) {
        List<Kebiasaan> daftarKebiasaan = new ArrayList<>();
        String kataPencarian = kataKunci == null ? "" : kataKunci.trim();
        SQLiteDatabase database = pembantuDatabase.getReadableDatabase();

        String kondisiPencarian = DatabaseHelper.KOLOM_NAMA + " LIKE ?";
        String[] argumenPencarian = new String[]{"%" + kataPencarian + "%"};
        String urutan = DatabaseHelper.KOLOM_ID + " DESC";

        try (Cursor kursor = database.query(
                DatabaseHelper.TABEL_KEBIASAAN,
                null,
                kondisiPencarian,
                argumenPencarian,
                null,
                null,
                urutan)) {
            while (kursor.moveToNext()) {
                long id = kursor.getLong(kursor.getColumnIndexOrThrow(DatabaseHelper.KOLOM_ID));
                String nama = kursor.getString(kursor.getColumnIndexOrThrow(DatabaseHelper.KOLOM_NAMA));
                String catatan = kursor.getString(kursor.getColumnIndexOrThrow(DatabaseHelper.KOLOM_CATATAN));
                boolean selesaiHariIni = kursor.getInt(
                        kursor.getColumnIndexOrThrow(DatabaseHelper.KOLOM_SELESAI_HARI_INI)) == 1;
                int totalHariTercapai = kursor.getInt(
                        kursor.getColumnIndexOrThrow(DatabaseHelper.KOLOM_TOTAL_HARI_TERCAPAI));
                daftarKebiasaan.add(new Kebiasaan(id, nama, catatan, selesaiHariIni, totalHariTercapai));
            }
        }
        return daftarKebiasaan;
    }

    @Override
    public long tambahKebiasaan(Kebiasaan kebiasaan) {
        ContentValues nilai = ubahKeContentValues(kebiasaan);
        return pembantuDatabase.getWritableDatabase()
                .insert(DatabaseHelper.TABEL_KEBIASAAN, null, nilai);
    }

    @Override
    public void perbaruiKebiasaan(Kebiasaan kebiasaan) {
        ContentValues nilai = ubahKeContentValues(kebiasaan);
        String kondisi = DatabaseHelper.KOLOM_ID + " = ?";
        String[] argumen = new String[]{String.valueOf(kebiasaan.getId())};
        pembantuDatabase.getWritableDatabase()
                .update(DatabaseHelper.TABEL_KEBIASAAN, nilai, kondisi, argumen);
    }

    @Override
    public void hapusKebiasaan(long idKebiasaan) {
        String kondisi = DatabaseHelper.KOLOM_ID + " = ?";
        String[] argumen = new String[]{String.valueOf(idKebiasaan)};
        pembantuDatabase.getWritableDatabase()
                .delete(DatabaseHelper.TABEL_KEBIASAAN, kondisi, argumen);
    }

    @Override
    public void resetSemuaKebiasaanHarian() {
        ContentValues nilai = new ContentValues();
        nilai.put(DatabaseHelper.KOLOM_SELESAI_HARI_INI, 0);
        pembantuDatabase.getWritableDatabase()
                .update(DatabaseHelper.TABEL_KEBIASAAN, nilai, null, null);
    }

    private ContentValues ubahKeContentValues(Kebiasaan kebiasaan) {
        ContentValues nilai = new ContentValues();
        nilai.put(DatabaseHelper.KOLOM_NAMA, kebiasaan.getNama());
        nilai.put(DatabaseHelper.KOLOM_CATATAN, kebiasaan.getCatatan());
        nilai.put(DatabaseHelper.KOLOM_SELESAI_HARI_INI, kebiasaan.isSelesaiHariIni() ? 1 : 0);
        nilai.put(DatabaseHelper.KOLOM_TOTAL_HARI_TERCAPAI, kebiasaan.getTotalHariTercapai());
        return nilai;
    }
}
