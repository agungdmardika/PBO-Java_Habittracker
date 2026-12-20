package id.ac.ulm.ilkom.habittracker.data;

import id.ac.ulm.ilkom.habittracker.model.Kebiasaan;
import java.util.List;

public interface KebiasaanRepository {
    List<Kebiasaan> cariKebiasaan(String kataKunci);

    long tambahKebiasaan(Kebiasaan kebiasaan);

    void perbaruiKebiasaan(Kebiasaan kebiasaan);

    void hapusKebiasaan(long idKebiasaan);

    void resetSemuaKebiasaanHarian();
}
