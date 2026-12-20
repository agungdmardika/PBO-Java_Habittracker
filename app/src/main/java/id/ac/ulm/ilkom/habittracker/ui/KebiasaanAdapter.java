package id.ac.ulm.ilkom.habittracker.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import id.ac.ulm.ilkom.habittracker.R;
import id.ac.ulm.ilkom.habittracker.model.Kebiasaan;
import java.util.ArrayList;
import java.util.List;

public class KebiasaanAdapter extends RecyclerView.Adapter<KebiasaanAdapter.KebiasaanViewHolder> {

    public interface PendengarInteraksiKebiasaan {
        void saatDiklik(Kebiasaan kebiasaan);

        void saatDitekanLama(Kebiasaan kebiasaan);
    }

    private final List<Kebiasaan> daftarKebiasaan = new ArrayList<>();
    private final PendengarInteraksiKebiasaan pendengar;

    public KebiasaanAdapter(PendengarInteraksiKebiasaan pendengar) {
        this.pendengar = pendengar;
    }

    public void perbaruiDaftar(List<Kebiasaan> daftarBaru) {
        daftarKebiasaan.clear();
        daftarKebiasaan.addAll(daftarBaru);
        notifyDataSetChanged();
    }

    public void perbaruiSatuItem(Kebiasaan kebiasaan) {
        int posisi = daftarKebiasaan.indexOf(kebiasaan);
        if (posisi >= 0) {
            daftarKebiasaan.set(posisi, kebiasaan);
            notifyItemChanged(posisi);
        }
    }

    public List<Kebiasaan> ambilDaftarSaatIni() {
        return new ArrayList<>(daftarKebiasaan);
    }

    @NonNull
    @Override
    public KebiasaanViewHolder onCreateViewHolder(@NonNull ViewGroup induk, int tipeTampilan) {
        View tampilanKartu = LayoutInflater.from(induk.getContext())
                .inflate(R.layout.item_kebiasaan, induk, false);
        return new KebiasaanViewHolder(tampilanKartu);
    }

    @Override
    public void onBindViewHolder(@NonNull KebiasaanViewHolder pemegang, int posisi) {
        Kebiasaan kebiasaan = daftarKebiasaan.get(posisi);
        pemegang.teksNama.setText(kebiasaan.getNama());

        if (kebiasaan.getCatatan().isEmpty()) {
            pemegang.teksCatatan.setVisibility(View.GONE);
        } else {
            pemegang.teksCatatan.setVisibility(View.VISIBLE);
            pemegang.teksCatatan.setText(kebiasaan.getCatatan());
        }

        if (kebiasaan.isSelesaiHariIni()) {
            int warnaSelesai = ContextCompat.getColor(
                    pemegang.itemView.getContext(), R.color.hijau_selesai);
            pemegang.teksIndikatorCentang.setText("[v]");
            pemegang.teksIndikatorCentang.setTextColor(warnaSelesai);
            pemegang.teksStatus.setText(pemegang.itemView.getContext().getString(
                    R.string.status_selesai, kebiasaan.getTotalHariTercapai()));
            pemegang.teksStatus.setTextColor(warnaSelesai);
        } else {
            int warnaBelumSelesai = ContextCompat.getColor(
                    pemegang.itemView.getContext(), R.color.abu_belum_selesai);
            pemegang.teksIndikatorCentang.setText("[ ]");
            pemegang.teksIndikatorCentang.setTextColor(warnaBelumSelesai);
            pemegang.teksStatus.setText(pemegang.itemView.getContext().getString(
                    R.string.status_belum_selesai, kebiasaan.getTotalHariTercapai()));
            pemegang.teksStatus.setTextColor(warnaBelumSelesai);
        }

        pemegang.itemView.setOnClickListener(tampilan -> pendengar.saatDiklik(kebiasaan));
        pemegang.itemView.setOnLongClickListener(tampilan -> {
            pendengar.saatDitekanLama(kebiasaan);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return daftarKebiasaan.size();
    }

    static class KebiasaanViewHolder extends RecyclerView.ViewHolder {
        final TextView teksIndikatorCentang;
        final TextView teksNama;
        final TextView teksCatatan;
        final TextView teksStatus;

        KebiasaanViewHolder(View tampilanKartu) {
            super(tampilanKartu);
            teksIndikatorCentang = tampilanKartu.findViewById(R.id.teksIndikatorCentang);
            teksNama = tampilanKartu.findViewById(R.id.teksNamaKebiasaan);
            teksCatatan = tampilanKartu.findViewById(R.id.teksCatatanKebiasaan);
            teksStatus = tampilanKartu.findViewById(R.id.teksStatusKebiasaan);
        }
    }
}
