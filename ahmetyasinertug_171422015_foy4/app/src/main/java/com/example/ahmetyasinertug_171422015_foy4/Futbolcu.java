package com.example.ahmetyasinertug_171422015_foy4;
import java.io.Serializable;

public class Futbolcu implements Serializable {
    private String ad;
    private String soyad;
    private String uyruk;
    private String takim;
    private int yas;
    private int beceri;

    public Futbolcu(String ad, String soyad, String uyruk,
                    String takim, int yas, int beceri) {
        this.ad = ad;
        this.soyad = soyad;
        this.uyruk = uyruk;
        this.takim = takim;
        this.yas = yas;
        this.beceri = beceri;
    }

    public String getAd()      { return ad; }
    public String getSoyad()   { return soyad; }
    public String getUyruk()   { return uyruk; }
    public String getTakim()   { return takim; }
    public int getYas()        { return yas; }
    public int getBeceri()     { return beceri; }

    // Tam ad için
    public String getTamAd()   { return ad + " " + soyad; }
}