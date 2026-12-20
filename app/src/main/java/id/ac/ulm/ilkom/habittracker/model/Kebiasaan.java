package id.ac.ulm.ilkom.habittracker.model;

import java.util.Objects;

public class Kebiasaan {
    private final long id;
    private final String nama;
    private final String catatan;
    private boolean selesaiHariIni;
    private int totalHariTercapai;

    public Kebiasaan(long id, String nama, String catatan, boolean selesaiHariIni, int totalHariTercapai) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kebiasaan wajib diisi");
        }
        if (totalHariTercapai < 0) {
            throw new IllegalArgumentException("Total hari tercapai tidak boleh negatif");
        }
        this.id = id;
        this.nama = nama.trim();
        this.catatan = catatan == null ? "" : catatan.trim();
        this.selesaiHariIni = selesaiHariIni;
        this.totalHariTercapai = totalHariTercapai;
    }

    public Kebiasaan(String nama, String catatan) {
        this(0, nama, catatan, false, 0);
    }

    public void tandaiSelesai() {
        if (!selesaiHariIni) {
            selesaiHariIni = true;
            totalHariTercapai++;
        }
    }

    public void batalkanSelesai() {
        if (selesaiHariIni) {
            selesaiHariIni = false;
            if (totalHariTercapai > 0) {
                totalHariTercapai--;
            }
        }
    }

    public void ubahStatusHariIni() {
        if (selesaiHariIni) {
            batalkanSelesai();
        } else {
            tandaiSelesai();
        }
    }

    public void resetHarian() {
        selesaiHariIni = false;
    }

    public Kebiasaan salin() {
        return new Kebiasaan(id, nama, catatan, selesaiHariIni, totalHariTercapai);
    }

    public long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getCatatan() {
        return catatan;
    }

    public boolean isSelesaiHariIni() {
        return selesaiHariIni;
    }

    public int getTotalHariTercapai() {
        return totalHariTercapai;
    }

    @Override
    public boolean equals(Object objekLain) {
        return objekLain instanceof Kebiasaan && ((Kebiasaan) objekLain).id == id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
