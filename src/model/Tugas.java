package model;

public class Tugas {
    private int id;
    private String nama;
    private boolean selesai;

    public Tugas(int id, String nama, boolean selesai) {
        this.id = id;
        this.nama = nama;
        this.selesai = selesai;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public boolean isSelesai() {
        return selesai;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setSelesai(boolean selesai) {
        this.selesai = selesai;
    }
}
