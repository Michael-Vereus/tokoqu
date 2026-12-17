package com.mika.toko.karyawan;

import com.google.gson.annotations.SerializedName;

public class Karyawan {
    private String kode, alamat, telp, pendidikan;
    @SerializedName("name")
    private String nama;
    private int umur;

    public Karyawan(){}
    public Karyawan(String kode, String nama, String alamat, String telp, String pendidikan, int umur){
        this.kode = kode;
        this.nama = nama;
        this.alamat = alamat;
        this.telp = telp;
        this.pendidikan = pendidikan;
        this.umur = umur;
    }

    public String getNama() {
        return nama;
    }

    public String getKode() {
        return kode;
    }

    public int getUmur() {
        return umur;
    }

    public String getAlamat() {
        return alamat;
    }

    public String getPendidikan() {
        return pendidikan;
    }

    public String getTelp() {
        return telp;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public void setTelp(String telp) {
        this.telp = telp;
    }

    public void setPendidikan(String pendidikan) {
        this.pendidikan = pendidikan;
    }

    public void setUmur(int umur) {
        this.umur = umur;
    }
}
