package com.example.ahmetyasinertug_171422015_proje;

/**
 * Medicine - Veritabanındaki ilaç kaydını temsil eden model sınıfı.
 * Her ilaç: id, isim, barkod, son kullanma tarihi, açıklama, stok, kategori ve prospektüs içerir.
 */
public class Medicine {

    private int id;
    private String name;       // İlaç adı
    private String barcode;    // Barkod numarası
    private String expireDate; // Son kullanma tarihi (gg/aa/yyyy)
    private String description;// Açıklama
    private int stockQuantity; // Stok miktarı
    private String category;   // Kategori (Ağrı Kesici vb.)
    private String prospectus; // Prospektüs/Kullanım talimatı

    // ---- Constructors ----

    public Medicine() {}

    public Medicine(int id, String name, String barcode, String expireDate, String description, int stockQuantity, String category, String prospectus) {
        this.id = id;
        this.name = name;
        this.barcode = barcode;
        this.expireDate = expireDate;
        this.description = description;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.prospectus = prospectus;
    }

    public Medicine(String name, String barcode, String expireDate, String description, int stockQuantity, String category, String prospectus) {
        this.name = name;
        this.barcode = barcode;
        this.expireDate = expireDate;
        this.description = description;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.prospectus = prospectus;
    }

    // Geriye dönük uyumluluk için eski constructor (gerekirse)
    public Medicine(String name, String barcode, String expireDate, String description) {
        this.name = name;
        this.barcode = barcode;
        this.expireDate = expireDate;
        this.description = description;
        this.stockQuantity = 0;
        this.category = "Genel";
        this.prospectus = "";
    }

    // ---- Getters & Setters ----

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }

    public String getExpireDate() { return expireDate; }
    public void setExpireDate(String expireDate) { this.expireDate = expireDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getProspectus() { return prospectus; }
    public void setProspectus(String prospectus) { this.prospectus = prospectus; }

    @Override
    public String toString() {
        return "Medicine{id=" + id + ", name='" + name + "', barcode='" + barcode + "', stock=" + stockQuantity + "}";
    }
}
