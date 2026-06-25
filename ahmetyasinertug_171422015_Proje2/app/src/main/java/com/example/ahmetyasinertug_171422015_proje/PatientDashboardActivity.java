package com.example.ahmetyasinertug_171422015_proje;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * PatientDashboardActivity - Hasta ana paneli.
 * Giriş yapan hastanın adını başlıkta gösterir.
 * İlaç Takip, Nöbetçi Eczane, Profilim ve Çıkış işlevleri sunar.
 */
public class PatientDashboardActivity extends AppCompatActivity {

    private LinearLayout cardPrescription;
    private LinearLayout cardPharmacy;
    private LinearLayout cardProfile;
    private Button btnLogout;
    private TextView tvHeaderName;
    private TextView tvHeaderSubtitle;

    private String userName;
    private String userEmail;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_dashboard);

        // Kullanıcı bilgilerini al
        userName  = getIntent().getStringExtra("USER_NAME");
        userEmail = getIntent().getStringExtra("USER_EMAIL");
        userRole  = getIntent().getStringExtra("USER_ROLE");

        if (userName  == null) userName  = "Hasta";
        if (userEmail == null) userEmail = "";
        if (userRole  == null) userRole  = "HASTA";

        tvHeaderName     = findViewById(R.id.tvHeaderName);
        tvHeaderSubtitle = findViewById(R.id.tvHeaderSubtitle);
        cardPrescription = findViewById(R.id.cardPrescription);
        cardPharmacy     = findViewById(R.id.cardPharmacy);
        cardProfile      = findViewById(R.id.cardProfile);
        btnLogout        = findViewById(R.id.btnLogout);

        // Başlıkta kullanıcı adını göster
        tvHeaderName.setText(userName);
        tvHeaderSubtitle.setText("Hoş Geldiniz");

        // İlaç Takip Defterim
        cardPrescription.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(PatientDashboardActivity.this, PatientPrescriptionActivity.class));
            }
        });

        // Nöbetçi Eczaneler
        cardPharmacy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(PatientDashboardActivity.this, PharmacyLocatorActivity.class));
            }
        });

        // Profilim
        cardProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PatientDashboardActivity.this, ProfileActivity.class);
                intent.putExtra("USER_NAME", userName);
                intent.putExtra("USER_EMAIL", userEmail);
                intent.putExtra("USER_ROLE", userRole);
                startActivity(intent);
            }
        });

        // Çıkış Yap
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PatientDashboardActivity.this, RoleSelectionActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }
}
