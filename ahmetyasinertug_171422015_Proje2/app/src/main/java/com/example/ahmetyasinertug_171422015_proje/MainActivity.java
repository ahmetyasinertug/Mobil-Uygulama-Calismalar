package com.example.ahmetyasinertug_171422015_proje;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * MainActivity - Eczacı ana menü / dashboard ekranı.
 * Giriş yapan kullanıcının adını başlıkta gösterir.
 * Profil sayfasına ve alt sayfalara navigasyon sağlar.
 */
public class MainActivity extends AppCompatActivity {

    private Button btnAddMedicine;
    private Button btnListMedicine;
    private Button btnBarcode;
    private Button btnLogout;
    private Button btnProfile;
    private TextView tvWelcome;
    private TextView tvHeaderTitle;

    private String userName;
    private String userEmail;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Kullanıcı bilgilerini al
        userName  = getIntent().getStringExtra("USER_NAME");
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        userRole  = getIntent().getStringExtra("USER_ROLE");

        if (userName  == null) userName  = "Eczacı";
        if (userEmail == null) userEmail = "";
        if (userRole  == null) userRole  = "ECZANE";

        tvHeaderTitle   = findViewById(R.id.tvHeaderTitle);
        tvWelcome       = findViewById(R.id.tvWelcome);
        btnAddMedicine  = findViewById(R.id.btnAddMedicine);
        btnListMedicine = findViewById(R.id.btnListMedicine);
        btnBarcode      = findViewById(R.id.btnBarcode);
        btnLogout       = findViewById(R.id.btnLogout);
        btnProfile      = findViewById(R.id.btnProfile);

        // Başlıkta kullanıcı adını göster
        tvHeaderTitle.setText("💊 Hoş Geldiniz, " + userName);
        tvWelcome.setText("Eczane Yönetim Paneli");

        // İlaç kayıt ekranına git
        btnAddMedicine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, AddMedicineActivity.class));
            }
        });

        // İlaç listeleme ekranına git
        btnListMedicine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, MedicineListActivity.class));
            }
        });

        // Barkod okutma ekranına git
        btnBarcode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, BarcodeActivity.class));
            }
        });

        // Profilim sayfasına git
        btnProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                intent.putExtra("USER_NAME", userName);
                intent.putExtra("USER_EMAIL", userEmail);
                intent.putExtra("USER_ROLE", userRole);
                startActivity(intent);
            }
        });

        // Çıkış Yap — Rol seçim ekranına dön
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, RoleSelectionActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }
}