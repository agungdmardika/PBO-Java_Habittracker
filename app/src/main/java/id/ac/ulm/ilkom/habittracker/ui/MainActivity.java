package id.ac.ulm.ilkom.habittracker.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.snackbar.Snackbar;
import id.ac.ulm.ilkom.habittracker.R;
import id.ac.ulm.ilkom.habittracker.data.DatabaseHelper;
import id.ac.ulm.ilkom.habittracker.data.KebiasaanRepository;
import id.ac.ulm.ilkom.habittracker.data.PreferensiPengguna;
import id.ac.ulm.ilkom.habittracker.data.SqliteKebiasaanRepository;
import id.ac.ulm.ilkom.habittracker.model.Kebiasaan;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private static final String TAG_LOG = "HABIT";

    private final ExecutorService pekerjaLatar = Executors.newSingleThreadExecutor();
    private final Handler pengirimUtama = new Handler(Looper.getMainLooper());

    private KebiasaanRepository repository;
    private PreferensiPengguna preferensiPengguna;
    private KebiasaanAdapter adapterKebiasaan;
    private MaterialToolbar toolbarUtama;
    private EditText kolomCariKebiasaan;
    private LinearProgressIndicator indikatorProgres;
    private TextView teksRingkasanProgres;
    private TextView teksDaftarKosong;
    private RecyclerView daftarKebiasaan;
    private Snackbar snackbarAktif;

    private final ActivityResultLauncher<Intent> peluncurTambahKebiasaan = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            hasil -> {
                if (hasil.getResultCode() == RESULT_OK) {
                    muatDaftarKebiasaan();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG_LOG, "onCreate");
        setContentView(R.layout.activity_main);

        repository = new SqliteKebiasaanRepository(new DatabaseHelper(this));
        preferensiPengguna = new PreferensiPengguna(this);

        siapkanToolbar();
        siapkanDaftarKebiasaan();
        siapkanPencarianDanTombol();
        tampilkanSapaan();
        muatDaftarKebiasaan();
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG_LOG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG_LOG, "onResume");
    }

    @Override
    protected void onPause() {
        Log.d(TAG_LOG, "onPause");
        super.onPause();
    }

    @Override
    protected void onStop() {
        Log.d(TAG_LOG, "onStop");
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        Log.d(TAG_LOG, "onDestroy");
        pekerjaLatar.shutdown();
        super.onDestroy();
    }

    private void siapkanToolbar() {
        toolbarUtama = findViewById(R.id.toolbarUtama);
        toolbarUtama.inflateMenu(R.menu.menu_main);
        toolbarUtama.setOnMenuItemClickListener(itemMenu -> {
            tampilkanDialogNamaPengguna();
            return true;
        });
    }

    private void siapkanDaftarKebiasaan() {
        indikatorProgres = findViewById(R.id.indikatorProgres);
        teksRingkasanProgres = findViewById(R.id.teksRingkasanProgres);
        teksDaftarKosong = findViewById(R.id.teksDaftarKosong);

        adapterKebiasaan = new KebiasaanAdapter(new KebiasaanAdapter.PendengarInteraksiKebiasaan() {
            @Override
            public void saatDiklik(Kebiasaan kebiasaan) {
                ubahStatusKebiasaan(kebiasaan);
            }

            @Override
            public void saatDitekanLama(Kebiasaan kebiasaan) {
                konfirmasiHapusKebiasaan(kebiasaan);
            }
        });

        daftarKebiasaan = findViewById(R.id.daftarKebiasaan);
        daftarKebiasaan.setLayoutManager(new LinearLayoutManager(this));
        daftarKebiasaan.setAdapter(adapterKebiasaan);
    }

    private void siapkanPencarianDanTombol() {
        kolomCariKebiasaan = findViewById(R.id.kolomCariKebiasaan);
        kolomCariKebiasaan.setText(preferensiPengguna.ambilPencarianTerakhir());
        kolomCariKebiasaan.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence teks, int awal, int jumlah, int sesudah) {
            }

            @Override
            public void onTextChanged(CharSequence teks, int awal, int sebelum, int jumlah) {
            }

            @Override
            public void afterTextChanged(Editable teksTerbaru) {
                preferensiPengguna.simpanPencarianTerakhir(teksTerbaru.toString());
                muatDaftarKebiasaan();
            }
        });

        findViewById(R.id.tombolResetHarian).setOnClickListener(tampilan -> resetStatusHarian());

        ExtendedFloatingActionButton tombolTambah = findViewById(R.id.tombolTambahKebiasaan);
        tombolTambah.setOnClickListener(tampilan -> {
            Intent intentTambah = new Intent(this, TambahKebiasaanActivity.class);
            peluncurTambahKebiasaan.launch(intentTambah);
        });
    }

    private void tampilkanSapaan() {
        String namaPengguna = preferensiPengguna.ambilNamaPengguna();
        String sapaan = namaPengguna.isEmpty()
                ? getString(R.string.sapaan_tamu)
                : getString(R.string.sapaan_pengguna, namaPengguna);
        toolbarUtama.setSubtitle(sapaan);
    }

    private void muatDaftarKebiasaan() {
        tutupSnackbarAktif();
        String kataKunci = kolomCariKebiasaan.getText().toString();
        pekerjaLatar.execute(() -> {
            List<Kebiasaan> hasilPencarian = repository.cariKebiasaan(kataKunci);
            pengirimUtama.post(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                adapterKebiasaan.perbaruiDaftar(hasilPencarian);
                perbaruiTeksRingkasan(hasilPencarian);
                teksDaftarKosong.setVisibility(hasilPencarian.isEmpty() ? View.VISIBLE : View.GONE);
            });
        });
    }

    private void perbaruiTeksRingkasan(List<Kebiasaan> daftar) {
        int jumlahSelesai = 0;
        for (Kebiasaan kebiasaan : daftar) {
            if (kebiasaan.isSelesaiHariIni()) {
                jumlahSelesai++;
            }
        }
        teksRingkasanProgres.setText(getString(R.string.ringkasan_progres, jumlahSelesai, daftar.size()));
    }

    private void ubahStatusKebiasaan(Kebiasaan kebiasaan) {
        kebiasaan.ubahStatusHariIni();
        adapterKebiasaan.perbaruiSatuItem(kebiasaan);
        perbaruiTeksRingkasan(adapterKebiasaan.ambilDaftarSaatIni());
        Kebiasaan salinanUntukSimpan = kebiasaan.salin();
        pekerjaLatar.execute(() -> repository.perbaruiKebiasaan(salinanUntukSimpan));

        String pesan = kebiasaan.isSelesaiHariIni()
                ? getString(R.string.pesan_selesai, kebiasaan.getNama())
                : getString(R.string.pesan_batal_selesai, kebiasaan.getNama());

        snackbarAktif = Snackbar.make(daftarKebiasaan, pesan, Snackbar.LENGTH_LONG)
                .setAction(R.string.batal, tampilan -> {
                    kebiasaan.ubahStatusHariIni();
                    adapterKebiasaan.perbaruiSatuItem(kebiasaan);
                    perbaruiTeksRingkasan(adapterKebiasaan.ambilDaftarSaatIni());
                    Kebiasaan salinanBatal = kebiasaan.salin();
                    pekerjaLatar.execute(() -> repository.perbaruiKebiasaan(salinanBatal));
                });
        snackbarAktif.show();
    }

    private void resetStatusHarian() {
        tutupSnackbarAktif();
        indikatorProgres.setVisibility(View.VISIBLE);
        pekerjaLatar.execute(() -> {
            repository.resetSemuaKebiasaanHarian();
            pengirimUtama.post(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                indikatorProgres.setVisibility(View.GONE);
                Snackbar.make(daftarKebiasaan, R.string.pesan_reset_selesai, Snackbar.LENGTH_LONG).show();
                muatDaftarKebiasaan();
            });
        });
    }

    private void konfirmasiHapusKebiasaan(Kebiasaan kebiasaan) {
        tutupSnackbarAktif();
        new AlertDialog.Builder(this)
                .setTitle(R.string.judul_hapus_kebiasaan)
                .setMessage(getString(R.string.konfirmasi_hapus_kebiasaan, kebiasaan.getNama()))
                .setPositiveButton(R.string.hapus, (dialog, tombol) -> hapusKebiasaan(kebiasaan))
                .setNegativeButton(R.string.batal, null)
                .show();
    }

    private void hapusKebiasaan(Kebiasaan kebiasaan) {
        pekerjaLatar.execute(() -> {
            repository.hapusKebiasaan(kebiasaan.getId());
            pengirimUtama.post(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                Snackbar.make(
                        daftarKebiasaan,
                        getString(R.string.pesan_dihapus, kebiasaan.getNama()),
                        Snackbar.LENGTH_SHORT).show();
                muatDaftarKebiasaan();
            });
        });
    }

    private void tutupSnackbarAktif() {
        if (snackbarAktif != null && snackbarAktif.isShown()) {
            snackbarAktif.dismiss();
        }
        snackbarAktif = null;
    }

    private void tampilkanDialogNamaPengguna() {
        EditText kolomNama = new EditText(this);
        kolomNama.setText(preferensiPengguna.ambilNamaPengguna());
        new AlertDialog.Builder(this)
                .setTitle(R.string.ubah_nama_pengguna)
                .setView(kolomNama)
                .setPositiveButton(R.string.simpan, (dialog, tombol) -> {
                    preferensiPengguna.simpanNamaPengguna(kolomNama.getText().toString().trim());
                    tampilkanSapaan();
                })
                .setNegativeButton(R.string.batal, null)
                .show();
    }
}
