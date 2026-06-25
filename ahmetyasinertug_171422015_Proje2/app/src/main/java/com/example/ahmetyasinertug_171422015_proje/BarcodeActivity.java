package com.example.ahmetyasinertug_171422015_proje;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * BarcodeActivity - Profesyonel barkod tarama ve ilaç sorgulama ekranı.
 *
 * Özellikler:
 *   - Manuel barkod girişi ile arama
 *   - ZXing kamera entegrasyonu ile gerçek barkod tarama
 *   - Zengin sonuç kartı: ilaç adı, kategori badge, stok durumu (renk kodlu),
 *     son kullanma tarihi, açıklama, prospektüs görüntüleme
 *   - Tarama geçmişi (son 10 kayıt) — RecyclerView ile listeleme
 *   - Geçmişten tıklayarak tekrar sorgulama
 *   - Örnek barkod hızlı erişim kutusu (demo amaçlı)
 *   - Slide-up ve fade-in animasyonları
 */
public class BarcodeActivity extends AppCompatActivity
        implements ScanHistoryAdapter.OnHistoryItemClickListener {

    // ---- UI Bileşenleri ----
    private EditText     etBarcodeInput;
    private Button       btnSearch;
    private Button       btnScanCamera;
    private LinearLayout layoutResult;
    private TextView     tvResultName;
    private TextView     tvResultBarcode;
    private TextView     tvResultExpireDate;
    private TextView     tvResultDescription;
    private TextView     tvResultCategory;
    private TextView     tvResultStock;
    private Button       btnViewProspectus;
    private LinearLayout layoutNotFound;
    private TextView     tvNotFoundDetail;
    private TextView     tvScanCount;

    // ---- Tarama Geçmişi ----
    private LinearLayout         layoutHistory;
    private RecyclerView         recyclerHistory;
    private ScanHistoryAdapter   historyAdapter;
    private Button               btnClearHistory;

    // ---- Veritabanı ----
    private DatabaseHelper dbHelper;

    // ---- Sonuçtaki ilacın prospektüsünü geçici tutar ----
    private String currentProspectus = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_barcode);

        initViews();
        dbHelper = new DatabaseHelper(this);

        layoutResult.setVisibility(View.GONE);
        layoutNotFound.setVisibility(View.GONE);

        // Arama butonu
        btnSearch.setOnClickListener(v -> searchByBarcode());

        // Kamera ile tarama butonu
        btnScanCamera.setOnClickListener(v -> startCameraScan());

        // Prospektüs butonu
        btnViewProspectus.setOnClickListener(v -> showProspectusDialog());

        // Geçmişi temizle butonu
        btnClearHistory.setOnClickListener(v -> clearHistory());




        // Tarama geçmişini yükle
        setupHistoryRecycler();
        loadScanHistory();
        updateScanCount();
    }

    /**
     * Tüm view referanslarını bağlar.
     */
    private void initViews() {
        etBarcodeInput      = findViewById(R.id.etBarcodeInput);
        btnSearch           = findViewById(R.id.btnSearch);
        btnScanCamera       = findViewById(R.id.btnScanCamera);
        layoutResult        = findViewById(R.id.layoutResult);
        tvResultName        = findViewById(R.id.tvResultName);
        tvResultBarcode     = findViewById(R.id.tvResultBarcode);
        tvResultExpireDate  = findViewById(R.id.tvResultExpireDate);
        tvResultDescription = findViewById(R.id.tvResultDescription);
        tvResultCategory    = findViewById(R.id.tvResultCategory);
        tvResultStock       = findViewById(R.id.tvResultStock);
        btnViewProspectus   = findViewById(R.id.btnViewProspectus);
        layoutNotFound      = findViewById(R.id.layoutNotFound);
        tvNotFoundDetail    = findViewById(R.id.tvNotFoundDetail);
        tvScanCount         = findViewById(R.id.tvScanCount);
        layoutHistory       = findViewById(R.id.layoutHistory);
        recyclerHistory     = findViewById(R.id.recyclerHistory);
        btnClearHistory     = findViewById(R.id.btnClearHistory);
    }

    // ================================================================
    // KAMERA TARAMA (ZXing)
    // ================================================================

    /**
     * ZXing kütüphanesi ile kamera taramasını başlatır.
     * Desteklenen formatlar: EAN-13, EAN-8, UPC-A, UPC-E, Code 128, QR Code vb.
     */
    private void startCameraScan() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.ALL_CODE_TYPES);
        integrator.setPrompt("Barkodu kamera alanına ortalayın");
        integrator.setCameraId(0);
        integrator.setBeepEnabled(true);
        integrator.setBarcodeImageEnabled(true);
        integrator.setOrientationLocked(true);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() == null) {
                Toast.makeText(this, "Tarama iptal edildi", Toast.LENGTH_SHORT).show();
            } else {
                etBarcodeInput.setText(result.getContents());
                searchByBarcode();
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    // ================================================================
    // BARKOD ARAMA
    // ================================================================

    /**
     * EditText'teki barkod numarasını veritabanında arar.
     * Bulunursa zengin sonuç kartını animasyonla gösterir.
     * Bulunamazsa hata mesajı gösterir.
     * Her arama tarama geçmişine kaydedilir.
     */
    private void searchByBarcode() {
        String barcode = etBarcodeInput.getText().toString().trim();

        if (TextUtils.isEmpty(barcode)) {
            etBarcodeInput.setError("Barkod numarası girin");
            etBarcodeInput.requestFocus();
            return;
        }

        Medicine medicine = dbHelper.getMedicineByBarcode(barcode);

        if (medicine != null) {
            showMedicineResult(medicine);
            saveScanToHistory(barcode, medicine.getName());
        } else {
            showNotFound(barcode);
        }
    }

    /**
     * Bulunan ilacın tüm bilgilerini sonuç kartında gösterir.
     */
    private void showMedicineResult(Medicine medicine) {
        layoutNotFound.setVisibility(View.GONE);
        layoutResult.setVisibility(View.VISIBLE);

        // İlaç Adı
        tvResultName.setText(medicine.getName() != null ? medicine.getName() : "-");

        // Barkod
        tvResultBarcode.setText(medicine.getBarcode() != null ? medicine.getBarcode() : "-");

        // Son Kullanma Tarihi
        String expDate = medicine.getExpireDate();
        if (expDate != null && !expDate.isEmpty()) {
            tvResultExpireDate.setText(expDate);
            tvResultExpireDate.setTextColor(Color.parseColor("#E65100"));
        } else {
            tvResultExpireDate.setText("Belirtilmemiş");
            tvResultExpireDate.setTextColor(Color.parseColor("#999999"));
        }

        // Açıklama
        tvResultDescription.setText(
                medicine.getDescription() != null && !medicine.getDescription().isEmpty()
                        ? medicine.getDescription() : "Açıklama yok");

        // Kategori Badge
        String category = medicine.getCategory() != null ? medicine.getCategory() : "Genel";
        tvResultCategory.setText("🏷  " + category);

        // Stok Durumu (Renk Kodlu)
        int stock = medicine.getStockQuantity();
        applyStockIndicator(stock);

        // Prospektüs kaydı
        currentProspectus = medicine.getProspectus() != null ? medicine.getProspectus() : "";
        btnViewProspectus.setVisibility(
                currentProspectus.isEmpty() ? View.GONE : View.VISIBLE);

        // Animasyon
        animateSlideUp(layoutResult);

        Toast.makeText(this, "✅ İlaç bulundu: " + medicine.getName(), Toast.LENGTH_SHORT).show();
    }

    /**
     * Stok miktarına göre renk ve metin belirler:
     *   > 50   → Yeşil (Stokta)
     *   10-50  → Turuncu (Azalıyor)
     *   < 10   → Kırmızı (Kritik!)
     */
    private void applyStockIndicator(int stock) {
        String stockText;
        String bgColor;
        String textColor;

        if (stock > 50) {
            stockText = "📊 Stok: " + stock + " (Yeterli)";
            bgColor   = "#E8F5E9";
            textColor = "#2E7D32";
        } else if (stock >= 10) {
            stockText = "📊 Stok: " + stock + " (Azalıyor)";
            bgColor   = "#FFF3E0";
            textColor = "#E65100";
        } else {
            stockText = "📊 Stok: " + stock + " (Kritik!)";
            bgColor   = "#FFEBEE";
            textColor = "#C62828";
        }

        tvResultStock.setText(stockText);
        tvResultStock.setTextColor(Color.parseColor(textColor));

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dpToPx(20));
        bg.setColor(Color.parseColor(bgColor));
        bg.setPadding(dpToPx(12), dpToPx(4), dpToPx(12), dpToPx(4));
        tvResultStock.setBackground(bg);
    }

    /**
     * İlaç bulunamadığında gösterilecek mesaj alanı.
     */
    private void showNotFound(String barcode) {
        layoutResult.setVisibility(View.GONE);
        layoutNotFound.setVisibility(View.VISIBLE);
        tvNotFoundDetail.setText(
                "\"" + barcode + "\" barkoduna ait ilaç kaydı bulunamadı.\n" +
                "Lütfen barkod numarasını kontrol edin veya ilacı kayıt ekranından ekleyin.");

        animateFadeIn(layoutNotFound);

        Toast.makeText(this, "❌ Barkod bulunamadı: " + barcode, Toast.LENGTH_SHORT).show();
    }

    // ================================================================
    // PROSPEKTÜS DİALOG
    // ================================================================

    /**
     * Bulunan ilacın prospektüs/kullanım talimatını AlertDialog ile gösterir.
     */
    private void showProspectusDialog() {
        if (currentProspectus == null || currentProspectus.isEmpty()) {
            Toast.makeText(this, "Prospektüs bilgisi bulunamadı.", Toast.LENGTH_SHORT).show();
            return;
        }

        String medicineName = tvResultName.getText().toString();

        new AlertDialog.Builder(this)
                .setTitle("📋 " + medicineName + " — Prospektüs")
                .setMessage(currentProspectus)
                .setPositiveButton("Tamam", null)
                .setIcon(android.R.drawable.ic_dialog_info)
                .show();
    }

    // ================================================================
    // TARAMA GEÇMİŞİ
    // ================================================================

    /**
     * Tarama geçmişi RecyclerView'ını hazırlar.
     */
    private void setupHistoryRecycler() {
        recyclerHistory.setLayoutManager(new LinearLayoutManager(this));
        recyclerHistory.setNestedScrollingEnabled(false);
    }

    /**
     * Başarılı bir taramayı veritabanı geçmişine kaydeder.
     */
    private void saveScanToHistory(String barcode, String medicineName) {
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
        dbHelper.insertScanHistory(barcode, medicineName, time);
        loadScanHistory();
        updateScanCount();
    }

    /**
     * Son 10 tarama kaydını RecyclerView'a yükler.
     */
    private void loadScanHistory() {
        Cursor cursor = dbHelper.getRecentScans(10);

        if (cursor != null && cursor.getCount() > 0) {
            layoutHistory.setVisibility(View.VISIBLE);

            if (historyAdapter == null) {
                historyAdapter = new ScanHistoryAdapter(cursor, this);
                recyclerHistory.setAdapter(historyAdapter);
            } else {
                historyAdapter.swapCursor(cursor);
            }
        } else {
            layoutHistory.setVisibility(View.GONE);
        }
    }

    /**
     * Başlıktaki toplam tarama sayacını günceller.
     */
    private void updateScanCount() {
        int count = dbHelper.getScanHistoryCount();
        tvScanCount.setText("Toplam " + count + " tarama yapıldı");
    }

    /**
     * Tüm tarama geçmişini siler ve arayüzü günceller.
     */
    private void clearHistory() {
        new AlertDialog.Builder(this)
                .setTitle("Geçmişi Temizle")
                .setMessage("Tüm tarama geçmişi silinecek. Emin misiniz?")
                .setPositiveButton("Evet, Sil", (dialog, which) -> {
                    dbHelper.clearScanHistory();
                    loadScanHistory();
                    updateScanCount();
                    Toast.makeText(this, "Tarama geçmişi temizlendi.", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("İptal", null)
                .show();
    }

    /**
     * Tarama geçmişinden bir öğeye tıklandığında tetiklenir.
     * Barkodu EditText'e yazar ve otomatik arar.
     */
    @Override
    public void onHistoryItemClick(String barcode) {
        etBarcodeInput.setText(barcode);
        searchByBarcode();
    }


    // ================================================================
    // ANİMASYONLAR
    // ================================================================

    /**
     * View'ı aşağıdan yukarıya kaydırarak gösterir (slide-up).
     */
    private void animateSlideUp(View view) {
        TranslateAnimation slide = new TranslateAnimation(
                Animation.RELATIVE_TO_SELF, 0f,
                Animation.RELATIVE_TO_SELF, 0f,
                Animation.RELATIVE_TO_SELF, 0.3f,
                Animation.RELATIVE_TO_SELF, 0f);
        slide.setDuration(400);
        slide.setInterpolator(new AccelerateDecelerateInterpolator());

        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(400);

        view.startAnimation(slide);
        view.startAnimation(fade);
    }

    /**
     * View'ı fade-in efekti ile gösterir.
     */
    private void animateFadeIn(View view) {
        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(350);
        view.startAnimation(fade);
    }

    // ================================================================
    // YARDIMCILAR
    // ================================================================

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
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
