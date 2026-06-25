package com.example.ahmetyasinertug_171422015_foy_5;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {


    private static final String DATABASE_NAME = "islemler.db";
    private static final int DATABASE_VERSION = 1;

    // Tablo ve sütun isimleri
    public static final String TABLE_NAME       = "islemler";
    public static final String COL_ID           = "id";
    public static final String COL_KISI_ADI     = "kisi_adi";
    public static final String COL_ACIKLAMA     = "aciklama";
    public static final String COL_ISLEM_TIPI   = "islem_tipi";
    public static final String COL_MIKTAR       = "miktar";
    public static final String COL_TARIH        = "tarih";


    private static final String SQL_CREATE_TABLE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (" +
            COL_ID         + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_KISI_ADI   + " TEXT NOT NULL, "                     +
            COL_ACIKLAMA   + " TEXT NOT NULL, "                     +
            COL_ISLEM_TIPI + " TEXT NOT NULL, "                     +
            COL_MIKTAR     + " REAL NOT NULL, "                     +
            COL_TARIH      + " TEXT NOT NULL"                       +
            ");";

    private static final String SQL_DROP_TABLE =
            "DROP TABLE IF EXISTS " + TABLE_NAME + ";";

    private static final String SQL_SELECT_ALL =
            "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC;";

    private static final String SQL_SELECT_BY_ID =
            "SELECT * FROM " + TABLE_NAME + " WHERE " + COL_ID + " = ?;";

    private static final String SQL_TOPLAM_GIRIS =
            "SELECT SUM(" + COL_MIKTAR + ") FROM " + TABLE_NAME +
            " WHERE " + COL_ISLEM_TIPI + " = 'Para Girişi';";

    private static final String SQL_TOPLAM_CIKIS =
            "SELECT SUM(" + COL_MIKTAR + ") FROM " + TABLE_NAME +
            " WHERE " + COL_ISLEM_TIPI + " = 'Para Çıkışı';";

    // ---------------------------------------------------------------

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Uygulama ilk kurulduğunda tabloyu oluştur
        db.execSQL(SQL_CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Veritabanı versiyonu yükseldiğinde eski tabloyu sil, yenisini oluştur
        db.execSQL(SQL_DROP_TABLE);
        onCreate(db);
    }

    public long islemEkle(String kisiAdi, String aciklama,
                          String islemTipi, double miktar, String tarih) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_KISI_ADI,   kisiAdi);
        values.put(COL_ACIKLAMA,   aciklama);
        values.put(COL_ISLEM_TIPI, islemTipi);
        values.put(COL_MIKTAR,     miktar);
        values.put(COL_TARIH,      tarih);

        long sonuc = db.insert(TABLE_NAME, null, values);
        db.close();
        return sonuc;
    }

    public int islemGuncelle(int id, String kisiAdi, String aciklama,
                             String islemTipi, double miktar, String tarih) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_KISI_ADI,   kisiAdi);
        values.put(COL_ACIKLAMA,   aciklama);
        values.put(COL_ISLEM_TIPI, islemTipi);
        values.put(COL_MIKTAR,     miktar);
        values.put(COL_TARIH,      tarih);

        int sonuc = db.update(TABLE_NAME, values, COL_ID + " = ?",
                              new String[]{String.valueOf(id)});
        db.close();
        return sonuc;
    }


    public int islemSil(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int sonuc = db.delete(TABLE_NAME, COL_ID + " = ?",
                              new String[]{String.valueOf(id)});
        db.close();
        return sonuc;
    }


    public ArrayList<Islem> tumIslemleriGetir() {
        ArrayList<Islem> liste = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(SQL_SELECT_ALL, null);

        if (cursor.moveToFirst()) {
            do {
                int    id        = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                String kisiAdi   = cursor.getString(cursor.getColumnIndexOrThrow(COL_KISI_ADI));
                String aciklama  = cursor.getString(cursor.getColumnIndexOrThrow(COL_ACIKLAMA));
                String islemTipi = cursor.getString(cursor.getColumnIndexOrThrow(COL_ISLEM_TIPI));
                double miktar    = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_MIKTAR));
                String tarih     = cursor.getString(cursor.getColumnIndexOrThrow(COL_TARIH));

                Islem islem = new Islem(id, kisiAdi, aciklama, islemTipi, miktar, tarih);
                liste.add(islem);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return liste;
    }

    public Islem islemGetirById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(SQL_SELECT_BY_ID, new String[]{String.valueOf(id)});

        Islem islem = null;
        if (cursor.moveToFirst()) {
            String kisiAdi   = cursor.getString(cursor.getColumnIndexOrThrow(COL_KISI_ADI));
            String aciklama  = cursor.getString(cursor.getColumnIndexOrThrow(COL_ACIKLAMA));
            String islemTipi = cursor.getString(cursor.getColumnIndexOrThrow(COL_ISLEM_TIPI));
            double miktar    = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_MIKTAR));
            String tarih     = cursor.getString(cursor.getColumnIndexOrThrow(COL_TARIH));
            islem = new Islem(id, kisiAdi, aciklama, islemTipi, miktar, tarih);
        }

        cursor.close();
        db.close();
        return islem;
    }


    public double netBakiyeHesapla() {
        SQLiteDatabase db = this.getReadableDatabase();

        double giris = 0;
        Cursor cursorGiris = db.rawQuery(SQL_TOPLAM_GIRIS, null);
        if (cursorGiris.moveToFirst() && !cursorGiris.isNull(0)) {
            giris = cursorGiris.getDouble(0);
        }
        cursorGiris.close();

        double cikis = 0;
        Cursor cursorCikis = db.rawQuery(SQL_TOPLAM_CIKIS, null);
        if (cursorCikis.moveToFirst() && !cursorCikis.isNull(0)) {
            cikis = cursorCikis.getDouble(0);
        }
        cursorCikis.close();

        db.close();
        return giris - cikis;
    }
}
