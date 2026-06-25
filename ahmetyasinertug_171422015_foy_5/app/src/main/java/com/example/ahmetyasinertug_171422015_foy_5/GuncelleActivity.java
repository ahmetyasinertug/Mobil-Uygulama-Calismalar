package com.example.ahmetyasinertug_171422015_foy_5;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class GuncelleActivity extends AppCompatActivity {

    private Spinner           spinnerIslemTipi;
    private TextInputEditText etKisiAdi, etAciklama, etMiktar, etTarih;
    private MaterialButton    btnGuncelle;
    private DatabaseHelper    dbHelper;
    private int               mevcutIslemId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_guncelle);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper         = new DatabaseHelper(this);
        spinnerIslemTipi = findViewById(R.id.spinnerIslemTipi);
        etKisiAdi        = findViewById(R.id.etKisiAdi);
        etAciklama       = findViewById(R.id.etAciklama);
        etMiktar         = findViewById(R.id.etMiktar);
        etTarih          = findViewById(R.id.etTarih);
        btnGuncelle      = findViewById(R.id.btnGuncelle);

        // Spinner ayarları
        String[] islemTipleri = {"Para Girişi", "Para Çıkışı"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, islemTipleri);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerIslemTipi.setAdapter(spinnerAdapter);

        // Intent'ten gelen id ile veritabanından kaydı al
        // SQL: SELECT * FROM islemler WHERE id=?;
        mevcutIslemId = getIntent().getIntExtra("islem_id", -1);
        Islem mevcutIslem = dbHelper.islemGetirById(mevcutIslemId);

        if (mevcutIslem != null) {
            etKisiAdi.setText(mevcutIslem.getKisiAdi());
            etAciklama.setText(mevcutIslem.getAciklama());
            etMiktar.setText(String.valueOf(mevcutIslem.getMiktar()));
            etTarih.setText(mevcutIslem.getTarih());

            // Spinner'da doğru işlem tipini seç
            if (mevcutIslem.getIslemTipi().equals("Para Çıkışı")) {
                spinnerIslemTipi.setSelection(1);
            } else {
                spinnerIslemTipi.setSelection(0);
            }
        }

        btnGuncelle.setOnClickListener(v -> {
            if (validasyonKontrol()) {
                String kisiAdi   = etKisiAdi.getText().toString().trim();
                String aciklama  = etAciklama.getText().toString().trim();
                String islemTipi = spinnerIslemTipi.getSelectedItem().toString();
                double miktar    = Double.parseDouble(etMiktar.getText().toString().trim());
                String tarih     = etTarih.getText().toString().trim();

                // SQL: UPDATE islemler
                //      SET kisi_adi=?, aciklama=?, islem_tipi=?, miktar=?, tarih=?
                //      WHERE id=?;
                int sonuc = dbHelper.islemGuncelle(mevcutIslemId,
                        kisiAdi, aciklama, islemTipi, miktar, tarih);

                if (sonuc > 0) {
                    Toast.makeText(this, "İşlem başarıyla güncellendi!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Güncelleme sırasında hata oluştu!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private boolean validasyonKontrol() {
        boolean gecerli = true;

        if (etKisiAdi.getText().toString().trim().isEmpty()) {
            etKisiAdi.setError("Kişi adı boş bırakılamaz!");
            gecerli = false;
        }

        if (etAciklama.getText().toString().trim().isEmpty()) {
            etAciklama.setError("Açıklama boş bırakılamaz!");
            gecerli = false;
        }

        if (etMiktar.getText().toString().trim().isEmpty()) {
            etMiktar.setError("Miktar boş bırakılamaz!");
            gecerli = false;
        } else {
            try {
                double miktar = Double.parseDouble(etMiktar.getText().toString().trim());
                if (miktar <= 0) {
                    etMiktar.setError("Miktar sıfırdan büyük olmalıdır!");
                    gecerli = false;
                }
            } catch (NumberFormatException e) {
                etMiktar.setError("Geçerli bir miktar giriniz!");
                gecerli = false;
            }
        }

        if (etTarih.getText().toString().trim().isEmpty()) {
            etTarih.setError("Tarih boş bırakılamaz!");
            gecerli = false;
        }

        return gecerli;
    }
}
