package com.example.ahmetyasinertug_171422015_proje;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper - SQLite veritabanı oluşturma ve CRUD işlemleri.
 * Tablolar:
 *   - medicines (id, name, barcode, expire_date, description, stock_quantity, category, prospectus)
 *   - patient_medicines (id, medicine_name, dosage, frequency, notes)
 *   - scan_history (id, barcode, medicine_name, scanned_at)
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // ---- Veritabanı sabitleri ----
    private static final String DB_NAME    = "pharmacy.db";
    private static final int    DB_VERSION = 7;

    // ---- Tablo ve sütun adları ----
    public static final String TABLE_MEDICINES  = "medicines";
    public static final String COL_ID           = "id";
    public static final String COL_NAME         = "name";
    public static final String COL_BARCODE      = "barcode";
    public static final String COL_EXPIRE_DATE  = "expire_date";
    public static final String COL_DESCRIPTION  = "description";
    public static final String COL_STOCK        = "stock_quantity";
    public static final String COL_CATEGORY     = "category";
    public static final String COL_PROSPECTUS   = "prospectus";

    // ---- Hasta İlaç Tablosu ----
    public static final String TABLE_PATIENT_MEDICINES = "patient_medicines";
    public static final String COL_PAT_ID        = "id";
    public static final String COL_PAT_MED_NAME  = "medicine_name";
    public static final String COL_PAT_DOSAGE    = "dosage";
    public static final String COL_PAT_FREQUENCY = "frequency";
    public static final String COL_PAT_NOTES     = "notes";

    // ---- Tarama Geçmişi Tablosu ----
    public static final String TABLE_SCAN_HISTORY   = "scan_history";
    public static final String COL_SCAN_ID          = "id";
    public static final String COL_SCAN_BARCODE     = "barcode";
    public static final String COL_SCAN_MED_NAME    = "medicine_name";
    public static final String COL_SCAN_TIME        = "scanned_at";

    // ---- Kullanıcılar Tablosu ----
    public static final String TABLE_USERS       = "users";
    public static final String COL_USER_ID       = "id";
    public static final String COL_USER_NAME     = "full_name";
    public static final String COL_USER_EMAIL    = "email";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_ROLE     = "role";
    public static final String COL_USER_SECURITY = "security_answer";

    // ---- Eczaneler Tablosu (Yerel Yedek Veri) ----
    public static final String TABLE_PHARMACIES     = "pharmacies";
    public static final String COL_PHARM_ID         = "id";
    public static final String COL_PHARM_NAME       = "name";
    public static final String COL_PHARM_DISTRICT   = "district";
    public static final String COL_PHARM_ADDRESS    = "address";
    public static final String COL_PHARM_PHONE      = "phone";
    public static final String COL_PHARM_CITY       = "city";

    private Context context;

    // ---- CREATE TABLE sorguları ----
    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_MEDICINES + " (" +
            COL_ID          + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_NAME        + " TEXT NOT NULL, " +
            COL_BARCODE     + " TEXT, " +
            COL_EXPIRE_DATE + " TEXT, " +
            COL_DESCRIPTION + " TEXT, " +
            COL_STOCK       + " INTEGER DEFAULT 0, " +
            COL_CATEGORY    + " TEXT, " +
            COL_PROSPECTUS  + " TEXT" +
            ")";

    private static final String CREATE_PATIENT_MEDICINES_TABLE =
            "CREATE TABLE " + TABLE_PATIENT_MEDICINES + " (" +
            COL_PAT_ID        + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_PAT_MED_NAME  + " TEXT NOT NULL, " +
            COL_PAT_DOSAGE    + " TEXT, " +
            COL_PAT_FREQUENCY + " TEXT, " +
            COL_PAT_NOTES     + " TEXT" +
            ")";

    private static final String CREATE_SCAN_HISTORY_TABLE =
            "CREATE TABLE " + TABLE_SCAN_HISTORY + " (" +
            COL_SCAN_ID      + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_SCAN_BARCODE + " TEXT NOT NULL, " +
            COL_SCAN_MED_NAME + " TEXT, " +
            COL_SCAN_TIME    + " TEXT" +
            ")";

    private static final String CREATE_USERS_TABLE =
            "CREATE TABLE " + TABLE_USERS + " (" +
            COL_USER_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_USER_NAME     + " TEXT NOT NULL, " +
            COL_USER_EMAIL    + " TEXT NOT NULL UNIQUE, " +
            COL_USER_PASSWORD + " TEXT NOT NULL, " +
            COL_USER_ROLE     + " TEXT, " +
            COL_USER_SECURITY + " TEXT" +
            ")";

    private static final String CREATE_PHARMACIES_TABLE =
            "CREATE TABLE " + TABLE_PHARMACIES + " (" +
            COL_PHARM_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_PHARM_NAME     + " TEXT NOT NULL, " +
            COL_PHARM_DISTRICT + " TEXT, " +
            COL_PHARM_ADDRESS  + " TEXT, " +
            COL_PHARM_PHONE    + " TEXT, " +
            COL_PHARM_CITY     + " TEXT" +
            ")";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
        db.execSQL(CREATE_PATIENT_MEDICINES_TABLE);
        db.execSQL(CREATE_SCAN_HISTORY_TABLE);
        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_PHARMACIES_TABLE);
        seedSampleMedicines(db);
        seedDefaultUsers(db);
        seedDefaultPharmacies(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_MEDICINES + " ADD COLUMN " + COL_STOCK + " INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_MEDICINES + " ADD COLUMN " + COL_CATEGORY + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_MEDICINES + " ADD COLUMN " + COL_PROSPECTUS + " TEXT");
        }
        if (oldVersion < 3) {
            db.execSQL(CREATE_PATIENT_MEDICINES_TABLE);
        }
        if (oldVersion < 4) {
            db.execSQL(CREATE_SCAN_HISTORY_TABLE);
            seedSampleMedicinesIfNeeded(db);
        }
        if (oldVersion < 5) {
            db.execSQL(CREATE_USERS_TABLE);
            seedDefaultUsers(db);
        }
        if (oldVersion < 6) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COL_USER_SECURITY + " TEXT");
            } catch (Exception e) {
                // Sütun zaten varsa hata oluşabilir, yoksay
            }
            ContentValues cv = new ContentValues();
            cv.put(COL_USER_SECURITY, "boncuk");
            db.update(TABLE_USERS, cv, COL_USER_SECURITY + " IS NULL", null);
        }
        if (oldVersion < 7) {
            db.execSQL(CREATE_PHARMACIES_TABLE);
            seedDefaultPharmacies(db);
        }
    }

    // ÖRNEK İLAÇ VERİLERİ (DEMO SEED DATA)

    /**
     * İlk kurulumda (onCreate) veritabanına örnek ilaç verileri yükler.
     */
    private void seedSampleMedicines(SQLiteDatabase db) {
        insertSampleMedicine(db,
                "Parol 500mg Tablet",
                "8699536090016",
                "12/2027",
                "Ağrı ve ateş düşürücü olarak kullanılan parasetamol içerikli tablet.",
                150,
                "Ağrı Kesici",
                "Etkin Madde: Parasetamol 500 mg\n\n" +
                "Endikasyonları:\n- Hafif ve orta şiddetli ağrılar\n- Baş ağrısı, diş ağrısı\n- Kas ve eklem ağrıları\n- Ateş düşürücü\n\n" +
                "Kullanım Şekli:\nYetişkinler: Günde 3-4 kez, 1-2 tablet. Öğünlerden sonra bol su ile alınız.\n\n" +
                "Uyarılar:\n- Günlük 4 gramı aşmayınız.\n- Karaciğer hastalarında dikkatli kullanılmalıdır.\n- Hamilelik döneminde doktor kontrolünde kullanılmalıdır.");

        insertSampleMedicine(db,
                "Augmentin 1000mg",
                "8699546090026",
                "06/2026",
                "Geniş spektrumlu antibiyotik. Amoksisilin + Klavulanik asit içerir.",
                45,
                "Antibiyotik",
                "Etkin Madde: Amoksisilin 875 mg + Klavulanik Asit 125 mg\n\n" +
                "Endikasyonları:\n- Üst ve alt solunum yolu enfeksiyonları\n- Üriner sistem enfeksiyonları\n- Deri ve yumuşak doku enfeksiyonları\n- Diş enfeksiyonları\n\n" +
                "Kullanım Şekli:\nYetişkinler: Günde 2 kez, 1 tablet. 12 saat ara ile, yemek başlangıcında alınız.\n\n" +
                "Uyarılar:\n- Penisilin alerjisi olanlarda kontrendikedir.\n- Tedavi süresince alkol tüketmeyiniz.\n- Doktor tavsiyesi olmadan tedaviyi kesmeyiniz.");

        insertSampleMedicine(db,
                "Majezik 100mg",
                "8699556090036",
                "09/2027",
                "Non-steroid antiinflamatuar (NSAİİ) ağrı kesici ve iltihap giderici.",
                200,
                "Ağrı Kesici",
                "Etkin Madde: Flurbiprofen 100 mg\n\n" +
                "Endikasyonları:\n- Romatizma, osteoartrit\n- Cerrahi sonrası ağrılar\n- Adet sancısı (dismenore)\n- Diş ağrısı, baş ağrısı\n\n" +
                "Kullanım Şekli:\nYetişkinler: Günde 2-3 kez, 1 tablet. Tok karna alınız.\n\n" +
                "Uyarılar:\n- Mide ülseri olanlarda kullanılmamalıdır.\n- Böbrek yetmezliği olan hastalarda dikkatli olunmalıdır.\n- 18 yaş altında önerilmez.");

        insertSampleMedicine(db,
                "Arveles 25mg",
                "8699566090046",
                "03/2027",
                "Deksketoprofen içerikli güçlü ağrı kesici ve iltihap giderici.",
                8,
                "Ağrı Kesici",
                "Etkin Madde: Deksketoprofen trometamol 25 mg\n\n" +
                "Endikasyonları:\n- Akut ağrı tedavisi\n- Kas-iskelet sistemi ağrıları\n- Diş ağrısı\n- Adet sancısı\n\n" +
                "Kullanım Şekli:\nYetişkinler: Günde 3 kez, 1 tablet. 8 saat ara ile, tok karna alınız.\nMaksimum günlük doz: 75 mg (3 tablet)\n\n" +
                "Uyarılar:\n- Astım, ürtikerli hastalarda dikkatli kullanılmalıdır.\n- Hamileliğin son 3 ayında kontrendikedir.\n- Uzun süreli kullanımdan kaçınılmalıdır.");

        insertSampleMedicine(db,
                "Tylol Hot",
                "8699576090056",
                "01/2028",
                "Soğuk algınlığı ve grip belirtilerine karşı sıcak içecek.",
                120,
                "Soğuk Algınlığı",
                "Etkin Maddeler: Parasetamol 500 mg, Feniramin maleat 25 mg, Fenilefrin HCl 10 mg\n\n" +
                "Endikasyonları:\n- Soğuk algınlığı ve grip belirtileri\n- Burun tıkanıklığı\n- Hapşırma, burun akıntısı\n- Ateş ve vücut ağrıları\n\n" +
                "Kullanım Şekli:\nBir poşetin içeriği bir bardak sıcak suya eklenerek karıştırılır.\nGünde 3 kez uygulanır. Dozlar arası en az 4 saat olmalıdır.\n\n" +
                "Uyarılar:\n- Uyku hali yapabilir, araç kullanırken dikkatli olunuz.\n- Yüksek tansiyon hastalarında dikkatli kullanılmalıdır.\n- Alkol ile birlikte tüketmeyiniz.");

        markSeedingDone();
    }

    /**
     * onUpgrade sırasında (v3 → v4) örnek veriler henüz eklenmemişse ekler.
     */
    private void seedSampleMedicinesIfNeeded(SQLiteDatabase db) {
        SharedPreferences prefs = context.getSharedPreferences("pharmacy_prefs", Context.MODE_PRIVATE);
        boolean seeded = prefs.getBoolean("sample_data_seeded", false);
        if (!seeded) {
            seedSampleMedicines(db);
        }
    }

    private void insertSampleMedicine(SQLiteDatabase db, String name, String barcode,
                                       String expireDate, String description,
                                       int stock, String category, String prospectus) {
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, name);
        cv.put(COL_BARCODE, barcode);
        cv.put(COL_EXPIRE_DATE, expireDate);
        cv.put(COL_DESCRIPTION, description);
        cv.put(COL_STOCK, stock);
        cv.put(COL_CATEGORY, category);
        cv.put(COL_PROSPECTUS, prospectus);
        db.insert(TABLE_MEDICINES, null, cv);
    }

    private void markSeedingDone() {
        SharedPreferences prefs = context.getSharedPreferences("pharmacy_prefs", Context.MODE_PRIVATE);
        prefs.edit().putBoolean("sample_data_seeded", true).apply();
    }

    // ----------------------------------------------------------------
    // CREATE — Yeni ilaç ekle
    // ----------------------------------------------------------------
    public long insertMedicine(Medicine medicine) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME,        medicine.getName());
        cv.put(COL_BARCODE,     medicine.getBarcode());
        cv.put(COL_EXPIRE_DATE, medicine.getExpireDate());
        cv.put(COL_DESCRIPTION, medicine.getDescription());
        cv.put(COL_STOCK,       medicine.getStockQuantity());
        cv.put(COL_CATEGORY,    medicine.getCategory());
        cv.put(COL_PROSPECTUS,  medicine.getProspectus());
        long newId = db.insert(TABLE_MEDICINES, null, cv);
        db.close();
        return newId;
    }

    // ----------------------------------------------------------------
    // READ — Tüm ilaçları getir
    // ----------------------------------------------------------------
    public List<Medicine> getAllMedicines() {
        List<Medicine> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_MEDICINES,
                null,           // tüm sütunlar
                null, null, null, null,
                COL_NAME + " ASC" // isme göre sırala
        );

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Medicine m = cursorToMedicine(cursor);
                list.add(m);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }

    // ----------------------------------------------------------------
    // READ — Barkoda göre ilaç getir
    // ----------------------------------------------------------------
    public Medicine getMedicineByBarcode(String barcode) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_MEDICINES,
                null,
                COL_BARCODE + " = ?",
                new String[]{barcode},
                null, null, null
        );

        Medicine medicine = null;
        if (cursor != null && cursor.moveToFirst()) {
            medicine = cursorToMedicine(cursor);
            cursor.close();
        }
        db.close();
        return medicine;
    }

    // ----------------------------------------------------------------
    // READ — Id'ye göre ilaç getir
    // ----------------------------------------------------------------
    public Medicine getMedicineById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_MEDICINES,
                null,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)},
                null, null, null
        );

        Medicine medicine = null;
        if (cursor != null && cursor.moveToFirst()) {
            medicine = cursorToMedicine(cursor);
            cursor.close();
        }
        db.close();
        return medicine;
    }

    // ----------------------------------------------------------------
    // DELETE — İlaç sil
    // ----------------------------------------------------------------
    public int deleteMedicine(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_MEDICINES, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // ----------------------------------------------------------------
    // UPDATE — Stok Güncelleme
    // ----------------------------------------------------------------
    public int updateStock(int id, int newStock) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_STOCK, newStock);
        int rows = db.update(TABLE_MEDICINES, cv, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // ----------------------------------------------------------------
    // Yardımcı: Cursor'dan Medicine nesnesi oluştur
    // ----------------------------------------------------------------
    private Medicine cursorToMedicine(Cursor cursor) {
        int idIdx   = cursor.getColumnIndexOrThrow(COL_ID);
        int nameIdx = cursor.getColumnIndexOrThrow(COL_NAME);
        int bcIdx   = cursor.getColumnIndexOrThrow(COL_BARCODE);
        int expIdx  = cursor.getColumnIndexOrThrow(COL_EXPIRE_DATE);
        int descIdx = cursor.getColumnIndexOrThrow(COL_DESCRIPTION);
        
        int stockIdx = cursor.getColumnIndex(COL_STOCK);
        int catIdx   = cursor.getColumnIndex(COL_CATEGORY);
        int prosIdx  = cursor.getColumnIndex(COL_PROSPECTUS);

        int stock = (stockIdx != -1 && !cursor.isNull(stockIdx)) ? cursor.getInt(stockIdx) : 0;
        String cat = (catIdx != -1 && !cursor.isNull(catIdx)) ? cursor.getString(catIdx) : "Genel";
        String pros = (prosIdx != -1 && !cursor.isNull(prosIdx)) ? cursor.getString(prosIdx) : "";

        return new Medicine(
                cursor.getInt(idIdx),
                cursor.getString(nameIdx),
                cursor.getString(bcIdx),
                cursor.getString(expIdx),
                cursor.getString(descIdx),
                stock, cat, pros
        );
    }

    // ================================================================
    // TARAMA GEÇMİŞİ (SCAN HISTORY)
    // ================================================================

    /**
     * Yeni bir tarama kaydı ekler.
     * @param barcode      Taranan barkod numarası
     * @param medicineName Bulunan ilacın adı
     * @param scannedAt    Tarama zamanı (HH:mm formatında)
     */
    public long insertScanHistory(String barcode, String medicineName, String scannedAt) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_SCAN_BARCODE, barcode);
        cv.put(COL_SCAN_MED_NAME, medicineName);
        cv.put(COL_SCAN_TIME, scannedAt);
        long id = db.insert(TABLE_SCAN_HISTORY, null, cv);
        db.close();
        return id;
    }

    /**
     * Son N tarama kaydını döner (en yeniden eskiye).
     * @param limit Maksimum kayıt sayısı
     * @return Cursor (id, barcode, medicine_name, scanned_at)
     */
    public Cursor getRecentScans(int limit) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_SCAN_HISTORY,
                null,
                null, null, null, null,
                COL_SCAN_ID + " DESC",
                String.valueOf(limit)
        );
    }

    /**
     * Tüm tarama geçmişini siler.
     */
    public int clearScanHistory() {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_SCAN_HISTORY, null, null);
        db.close();
        return rows;
    }

    /**
     * Tarama geçmişi kayıt sayısını döner.
     */
    public int getScanHistoryCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_SCAN_HISTORY, null);
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    // ----------------------------------------------------------------
    // HASTA İLAÇ — Yeni ilaç ekle
    // ----------------------------------------------------------------
    public long insertPatientMedicine(String name, String dosage, String frequency, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PAT_MED_NAME, name);
        cv.put(COL_PAT_DOSAGE, dosage);
        cv.put(COL_PAT_FREQUENCY, frequency);
        cv.put(COL_PAT_NOTES, notes);
        long newId = db.insert(TABLE_PATIENT_MEDICINES, null, cv);
        db.close();
        return newId;
    }

    // ----------------------------------------------------------------
    // HASTA İLAÇ — Tüm ilaçları getir
    // ----------------------------------------------------------------
    public Cursor getAllPatientMedicines() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_PATIENT_MEDICINES,
                null,
                null, null, null, null,
                COL_PAT_MED_NAME + " ASC"
        );
    }

    // ----------------------------------------------------------------
    // HASTA İLAÇ — İlaç sil
    // ----------------------------------------------------------------
    public int deletePatientMedicine(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_PATIENT_MEDICINES, COL_PAT_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    // ----------------------------------------------------------------
    // HASTA İLAÇ — Toplam sayı
    // ----------------------------------------------------------------
    public int getPatientMedicineCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PATIENT_MEDICINES, null);
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    // ================================================================
    // KULLANICI İŞLEMLERİ (USERS TABLE)
    // ================================================================

    /**
     * Varsayılan demo kullanıcılarını ekler (ilk kurulum / upgrade).
     */
    private void seedDefaultUsers(SQLiteDatabase db) {
        ContentValues cv1 = new ContentValues();
        cv1.put(COL_USER_NAME, "Eczacı Admin");
        cv1.put(COL_USER_EMAIL, "admin@eczane.com");
        cv1.put(COL_USER_PASSWORD, "1234");
        cv1.put(COL_USER_ROLE, "ECZANE");
        cv1.put(COL_USER_SECURITY, "boncuk");
        db.insert(TABLE_USERS, null, cv1);

        ContentValues cv2 = new ContentValues();
        cv2.put(COL_USER_NAME, "Hasta Demo");
        cv2.put(COL_USER_EMAIL, "hasta@demo.com");
        cv2.put(COL_USER_PASSWORD, "1234");
        cv2.put(COL_USER_ROLE, "HASTA");
        cv2.put(COL_USER_SECURITY, "boncuk");
        db.insert(TABLE_USERS, null, cv2);
    }

    /**
     * Yeni kullanıcı kaydı.
     */
    public long registerUser(String name, String email, String password, String role, String securityAnswer) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_NAME, name);
        cv.put(COL_USER_EMAIL, email);
        cv.put(COL_USER_PASSWORD, password);
        cv.put(COL_USER_ROLE, role);
        cv.put(COL_USER_SECURITY, securityAnswer);
        long id = db.insert(TABLE_USERS, null, cv);
        db.close();
        return id;
    }

    /**
     * Güvenlik sorusu cevabını doğrular.
     * E-posta kayıtlı ve güvenlik cevabı doğruysa true döner.
     */
    public boolean verifySecurityAnswer(String email, String answer) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_USER_SECURITY},
                COL_USER_EMAIL + " = ?",
                new String[]{email},
                null, null, null
        );
        boolean verified = false;
        if (cursor != null && cursor.moveToFirst()) {
            String storedAnswer = cursor.getString(0);
            if (storedAnswer != null && storedAnswer.equalsIgnoreCase(answer.trim())) {
                verified = true;
            }
            cursor.close();
        }
        db.close();
        return verified;
    }

    /**
     * Kullanıcının şifresini günceller.
     * @return güncellenen satır sayısı
     */
    public int resetPassword(String email, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_PASSWORD, newPassword);
        int rows = db.update(TABLE_USERS, cv, COL_USER_EMAIL + " = ?", new String[]{email});
        db.close();
        return rows;
    }

    /**
     * E-posta adresinin zaten kayıtlı olup olmadığını kontrol eder.
     */
    public boolean isEmailRegistered(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_USER_ID},
                COL_USER_EMAIL + " = ?",
                new String[]{email},
                null, null, null
        );
        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }

    /**
     * E-posta ve şifre ile giriş doğrulaması yapar.
     * Başarılıysa kullanıcı bilgilerini String[] olarak döner:
     *   [0] = full_name, [1] = email, [2] = role
     * Başarısızsa null döner.
     */
    public String[] loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{COL_USER_NAME, COL_USER_EMAIL, COL_USER_ROLE},
                COL_USER_EMAIL + " = ? AND " + COL_USER_PASSWORD + " = ?",
                new String[]{email, password},
                null, null, null
        );
        String[] user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new String[]{
                    cursor.getString(0),
                    cursor.getString(1),
                    cursor.getString(2)
            };
            cursor.close();
        }
        db.close();
        return user;
    }

    // ================================================================
    // ECZANE VERİLERİ (YEREL YEDEK)
    // ================================================================

    /**
     * Varsayılan nöbetçi eczane verilerini veritabanına yükler.
     * API erişimi olmadığında fallback olarak kullanılır.
     */
    private void seedDefaultPharmacies(SQLiteDatabase db) {
        // İstanbul
        insertPharmacy(db, "Hayat Eczanesi", "Kadıköy", "Moda Cad. No:42, Kadıköy", "0216 345 6789", "İstanbul");
        insertPharmacy(db, "Şifa Eczanesi", "Beşiktaş", "Barbaros Bulvarı No:18, Beşiktaş", "0212 234 5678", "İstanbul");
        insertPharmacy(db, "Güneş Eczanesi", "Üsküdar", "Hakimiyeti Milliye Cad. No:55, Üsküdar", "0216 412 3344", "İstanbul");
        insertPharmacy(db, "Yıldız Eczanesi", "Fatih", "Vatan Cad. No:78, Fatih", "0212 523 1122", "İstanbul");
        insertPharmacy(db, "Merkez Eczanesi", "Bakırköy", "İstanbul Cad. No:31, Bakırköy", "0212 543 7788", "İstanbul");
        // Ankara
        insertPharmacy(db, "Başkent Eczanesi", "Çankaya", "Tunalı Hilmi Cad. No:24, Çankaya", "0312 428 1122", "Ankara");
        insertPharmacy(db, "Anadolu Eczanesi", "Kızılay", "Atatürk Bulvarı No:67, Kızılay", "0312 419 3344", "Ankara");
        insertPharmacy(db, "Umut Eczanesi", "Keçiören", "Fatih Cad. No:12, Keçiören", "0312 356 5566", "Ankara");
        // İzmir
        insertPharmacy(db, "Ege Eczanesi", "Konak", "Cumhuriyet Bulvarı No:88, Konak", "0232 421 7788", "İzmir");
        insertPharmacy(db, "Kordon Eczanesi", "Alsancak", "Kordon Boyu No:15, Alsancak", "0232 463 2233", "İzmir");
        insertPharmacy(db, "Deniz Eczanesi", "Bornova", "Ankara Cad. No:44, Bornova", "0232 388 1100", "İzmir");
        // Bursa
        insertPharmacy(db, "Yeşil Eczanesi", "Osmangazi", "Atatürk Cad. No:56, Osmangazi", "0224 221 4455", "Bursa");
        insertPharmacy(db, "Çekirge Eczanesi", "Çekirge", "1. Murat Cad. No:20, Çekirge", "0224 233 6677", "Bursa");
        // Antalya
        insertPharmacy(db, "Akdeniz Eczanesi", "Muratpaşa", "İsmet Paşa Cad. No:33, Muratpaşa", "0242 241 8899", "Antalya");
        insertPharmacy(db, "Lara Eczanesi", "Lara", "Güzeloba Mah. No:7, Lara", "0242 323 4455", "Antalya");
        // Trabzon
        insertPharmacy(db, "Karadeniz Eczanesi", "Ortahisar", "Maraş Cad. No:19, Ortahisar", "0462 321 5566", "Trabzon");
        // Konya
        insertPharmacy(db, "Selçuklu Eczanesi", "Selçuklu", "Ankara Cad. No:100, Selçuklu", "0332 241 7788", "Konya");
        insertPharmacy(db, "Mevlana Eczanesi", "Meram", "Yeni Meram Cad. No:45, Meram", "0332 350 1122", "Konya");
        // Adana
        insertPharmacy(db, "Seyhan Eczanesi", "Seyhan", "Turgut Özal Bulvarı No:72, Seyhan", "0322 453 3344", "Adana");
        // Gaziantep
        insertPharmacy(db, "Antep Eczanesi", "Şahinbey", "İstasyon Cad. No:38, Şahinbey", "0342 231 5566", "Gaziantep");
    }

    private void insertPharmacy(SQLiteDatabase db, String name, String district,
                                 String address, String phone, String city) {
        ContentValues cv = new ContentValues();
        cv.put(COL_PHARM_NAME, name);
        cv.put(COL_PHARM_DISTRICT, district);
        cv.put(COL_PHARM_ADDRESS, address);
        cv.put(COL_PHARM_PHONE, phone);
        cv.put(COL_PHARM_CITY, city);
        db.insert(TABLE_PHARMACIES, null, cv);
    }

    /**
     * Şehir adına göre eczaneleri veritabanından getirir.
     * API fallback olarak kullanılır.
     * @return List<String[]> — her eleman: [name, district, address, phone]
     */
    public List<String[]> getPharmaciesByCity(String city) {
        List<String[]> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_PHARMACIES,
                new String[]{COL_PHARM_NAME, COL_PHARM_DISTRICT, COL_PHARM_ADDRESS, COL_PHARM_PHONE},
                COL_PHARM_CITY + " LIKE ?",
                new String[]{"%" + city + "%"},
                null, null, COL_PHARM_NAME + " ASC"
        );
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String[] row = new String[]{
                        cursor.getString(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)
                };
                list.add(row);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return list;
    }
}
