package com.example.ahmetyasinertug_171422015_proje;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * ProfileActivity - Kullanıcı profil ekranı.
 * Eczacı ve hasta rolleri için ortak kullanılır.
 * Giriş yapan kullanıcının ad, e-posta ve rol bilgilerini gösterir.
 */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileIcon;
    private TextView tvProfileName;
    private TextView tvProfileRole;
    private TextView tvProfileNameDetail;
    private TextView tvProfileEmail;
    private TextView tvProfileRoleBadge;
    private Button   btnProfileLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);




        tvProfileIcon       = findViewById(R.id.tvProfileIcon);
        tvProfileName       = findViewById(R.id.tvProfileName);
        tvProfileRole       = findViewById(R.id.tvProfileRole);
        tvProfileNameDetail = findViewById(R.id.tvProfileNameDetail);
        tvProfileEmail      = findViewById(R.id.tvProfileEmail);
        tvProfileRoleBadge  = findViewById(R.id.tvProfileRoleBadge);
        btnProfileLogout    = findViewById(R.id.btnProfileLogout);

        // Intent'ten kullanıcı bilgilerini al
        String name  = getIntent().getStringExtra("USER_NAME");
        String email = getIntent().getStringExtra("USER_EMAIL");
        String role  = getIntent().getStringExtra("USER_ROLE");

        if (name  == null) name  = "Kullanıcı";
        if (email == null) email = "-";
        if (role  == null) role  = "ECZANE";

        // Başlık alanını doldur
        tvProfileName.setText(name);

        if ("HASTA".equals(role)) {
            tvProfileRole.setText("Hasta Hesabı");
            tvProfileIcon.setText("🧑‍⚕");
        } else {
            tvProfileRole.setText("Eczacı Hesabı");
            tvProfileIcon.setText("💊");
        }

        // Detay kartını doldur
        tvProfileNameDetail.setText(name);
        tvProfileEmail.setText(email);
        tvProfileRoleBadge.setText("HASTA".equals(role) ? "  Hasta  " : "  Eczacı  ");

        // Çıkış Yap
        btnProfileLogout.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, RoleSelectionActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
