package id.ac.ulm.ilkom.habittracker.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import id.ac.ulm.ilkom.habittracker.R;
import id.ac.ulm.ilkom.habittracker.data.DatabaseHelper;
import id.ac.ulm.ilkom.habittracker.data.KebiasaanRepository;
import id.ac.ulm.ilkom.habittracker.data.SqliteKebiasaanRepository;
import id.ac.ulm.ilkom.habittracker.model.Kebiasaan;
import id.ac.ulm.ilkom.habittracker.model.ValidatorKebiasaan;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TambahKebiasaanActivity extends AppCompatActivity {
    private final ExecutorService pekerjaLatar = Executors.newSingleThreadExecutor();
    private final Handler pengirimUtama = new Handler(Looper.getMainLooper());

    private KebiasaanRepository repository;
    private View tombolSimpanKebiasaan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_kebiasaan);

        MaterialToolbar toolbarTambah = findViewById(R.id.toolbarTambah);
        toolbarTambah.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbarTambah.setNavigationOnClickListener(tampilan -> finish());

        repository = new SqliteKebiasaanRepository(new DatabaseHelper(this));
        tombolSimpanKebiasaan = findViewById(R.id.tombolSimpanKebiasaan);
        tombolSimpanKebiasaan.setOnClickListener(tampilan -> simpanKebiasaanBaru());
    }

    @Override
    protected void onDestroy() {
        pekerjaLatar.shutdown();
        super.onDestroy();
    }

    private void simpanKebiasaanBaru() {
        String nama = ambilTeks(R.id.inputNamaKebiasaan);
        String catatan = ambilTeks(R.id.inputCatatanKebiasaan);

        Map<String, String> daftarKesalahan = ValidatorKebiasaan.periksa(nama, catatan);
        tampilkanKesalahan(R.id.wadahNamaKebiasaan, daftarKesalahan.get(ValidatorKebiasaan.KOLOM_NAMA));
        tampilkanKesalahan(R.id.wadahCatatanKebiasaan, daftarKesalahan.get(ValidatorKebiasaan.KOLOM_CATATAN));
        if (!daftarKesalahan.isEmpty()) {
            return;
        }

        tombolSimpanKebiasaan.setEnabled(false);
        Kebiasaan kebiasaanBaru = new Kebiasaan(nama, catatan);
        pekerjaLatar.execute(() -> {
            long idTersimpan = repository.tambahKebiasaan(kebiasaanBaru);
            pengirimUtama.post(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (idTersimpan != -1) {
                    setResult(RESULT_OK);
                    finish();
                } else {
                    tombolSimpanKebiasaan.setEnabled(true);
                    Toast.makeText(this, R.string.pesan_gagal_simpan, Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private String ambilTeks(int idKolom) {
        TextInputEditText kolomInput = findViewById(idKolom);
        return kolomInput.getText() == null ? "" : kolomInput.getText().toString().trim();
    }

    private void tampilkanKesalahan(int idWadah, String pesanKesalahan) {
        TextInputLayout wadahInput = findViewById(idWadah);
        wadahInput.setError(pesanKesalahan);
    }
}
