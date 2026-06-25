package com.example.ahmetyasinertug_171422015_proje;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * AddMedicineActivity - Yeni ilaç kaydı ekleme ekranı.
 * Alanlar: İlaç Adı, Barkod, Son Kullanma Tarihi, Açıklama
 * Veriler SQLite'a kaydedilir.
 */
public class AddMedicineActivity extends AppCompatActivity {

    private EditText etMedicineName;
    private EditText etBarcode;
    private EditText etExpireDate;
    private EditText etDescription;
    private Spinner  spinnerCategory;
    private EditText etStockQuantity;
    private EditText etProspectus;
    private Button   btnSave;
    private Button   btnClear;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        // View bağlantıları
        etMedicineName  = findViewById(R.id.etMedicineName);
        etBarcode       = findViewById(R.id.etBarcode);
        etExpireDate    = findViewById(R.id.etExpireDate);
        etDescription   = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        etStockQuantity = findViewById(R.id.etStockQuantity);
        etProspectus    = findViewById(R.id.etProspectus);
        btnSave         = findViewById(R.id.btnSave);
        btnClear        = findViewById(R.id.btnClear);

        dbHelper = new DatabaseHelper(this);

        // Kaydet butonu
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveMedicine();
            }
        });

        // Temizle butonu
        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearFields();
            }
        });

        // Geri butonu (ActionBar)


    }

    /**
     * Form verilerini okur, doğrular ve veritabanına kaydeder.
     */
    private void saveMedicine() {
        String name        = etMedicineName.getText().toString().trim();
        String barcode     = etBarcode.getText().toString().trim();
        String expireDate  = etExpireDate.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category    = spinnerCategory.getSelectedItem().toString();
        String stockStr    = etStockQuantity.getText().toString().trim();
        String prospectus  = etProspectus.getText().toString().trim();

        // Zorunlu alan kontrolü
        if (TextUtils.isEmpty(name)) {
            etMedicineName.setError("İlaç adı zorunludur");
            etMedicineName.requestFocus();
            return;
        }

        // Stok miktarını çevir
        int stock = 0;
        if (!TextUtils.isEmpty(stockStr)) {
            try {
                stock = Integer.parseInt(stockStr);
            } catch (NumberFormatException e) {
                stock = 0;
            }
        }

        // Medicine nesnesi oluştur ve kaydet
        Medicine medicine = new Medicine(name, barcode, expireDate, description, stock, category, prospectus);
        long result = dbHelper.insertMedicine(medicine);

        if (result != -1) {
            Toast.makeText(this, "✅ İlaç başarıyla kaydedildi!", Toast.LENGTH_SHORT).show();
            clearFields();
        } else {
            Toast.makeText(this, "❌ Kayıt sırasında hata oluştu.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Tüm form alanlarını temizler.
     */
    private void clearFields() {
        etMedicineName.setText("");
        etBarcode.setText("");
        etExpireDate.setText("");
        etDescription.setText("");
        etStockQuantity.setText("");
        etProspectus.setText("");
        spinnerCategory.setSelection(0);
        etMedicineName.requestFocus();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}