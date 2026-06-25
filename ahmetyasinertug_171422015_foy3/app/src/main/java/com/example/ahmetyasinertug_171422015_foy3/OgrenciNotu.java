package com.example.ahmetyasinertug_171422015_foy3;

public class OgrenciNotu {
    private String dersAdi;
    private int vizeNotu;
    private int finalNotu;
    private int ortalama;

    public OgrenciNotu(String dersAdi, int vizeNotu, int finalNotu, int ortalama) {
        this.dersAdi = dersAdi;
        this.vizeNotu = vizeNotu;
        this.finalNotu = finalNotu;
        this.ortalama = ortalama;
    }

    public String getDersAdi() {
        return dersAdi;
    }

    public void setDersAdi(String dersAdi) {
        this.dersAdi = dersAdi;
    }

    public int getVizeNotu() {
        return vizeNotu;
    }

    public void setVizeNotu(int vizeNotu) {
        this.vizeNotu = vizeNotu;
    }

    public int getFinalNotu() {
        return finalNotu;
    }

    public void setFinalNotu(int finalNotu) {
        this.finalNotu = finalNotu;
    }

    public int getOrtalama() {
        return ortalama;
    }

    public void setOrtalama(int ortalama) {
        this.ortalama = ortalama;
    }
}
