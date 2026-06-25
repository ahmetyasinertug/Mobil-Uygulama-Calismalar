package com.example.ahmetyasinertug_171422015_foy_5;

public class Islem {

    private int    id;
    private String kisiAdi;
    private String aciklama;
    private String islemTipi; // "Para Girişi" veya "Para Çıkışı"
    private double miktar;
    private String tarih;

    // Veritabanından okurken id, DB tarafından atanır
    public Islem(int id, String kisiAdi, String aciklama,
                 String islemTipi, double miktar, String tarih) {
        this.id        = id;
        this.kisiAdi   = kisiAdi;
        this.aciklama  = aciklama;
        this.islemTipi = islemTipi;
        this.miktar    = miktar;
        this.tarih     = tarih;
    }

    public int    getId()        { return id; }
    public String getKisiAdi()   { return kisiAdi; }
    public void   setKisiAdi(String kisiAdi)     { this.kisiAdi   = kisiAdi; }
    public String getAciklama()  { return aciklama; }
    public void   setAciklama(String aciklama)   { this.aciklama  = aciklama; }
    public String getIslemTipi() { return islemTipi; }
    public void   setIslemTipi(String islemTipi) { this.islemTipi = islemTipi; }
    public double getMiktar()    { return miktar; }
    public void   setMiktar(double miktar)       { this.miktar    = miktar; }
    public String getTarih()     { return tarih; }
    public void   setTarih(String tarih)         { this.tarih     = tarih; }
}
