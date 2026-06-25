package com.example.ahmetyasinertug_171422015_proje;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * RegisterActivity - Yeni kullanıcı kayıt ekranı.
 * Ad soyad, e-posta, şifre ve güvenlik sorusu ile kayıt olunur.
 * Veriler SQLite veritabanındaki users tablosuna kaydedilir.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText etRegName;
    private EditText etRegEmail;
    private EditText etRegPassword;
    private EditText etRegPasswordConfirm;
    private EditText etSecurityAnswer;
    private Button   btnRegister;
    private TextView tvBackToLogin;

    private DatabaseHelper dbHelper;
    private String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);
        role = getIntent().getStringExtra("ROLE");
        if (role == null) role = "ECZANE";

        etRegName            = findViewById(R.id.etRegName);
        etRegEmail           = findViewById(R.id.etRegEmail);
        etRegPassword        = findViewById(R.id.etRegPassword);
        etRegPasswordConfirm = findViewById(R.id.etRegPasswordConfirm);
        etSecurityAnswer     = findViewById(R.id.etSecurityAnswer);
        btnRegister          = findViewById(R.id.btnRegister);
        tvBackToLogin        = findViewById(R.id.tvBackToLogin);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doRegister();
            }
        });

        tvBackToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void doRegister() {
        String name           = etRegName.getText().toString().trim();
        String email          = etRegEmail.getText().toString().trim();
        String password       = etRegPassword.getText().toString().trim();
        String confirm        = etRegPasswordConfirm.getText().toString().trim();
        String securityAnswer = etSecurityAnswer.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etRegName.setError("Ad soyad boş olamaz");
            etRegName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etRegEmail.setError("E-posta adresi boş olamaz");
            etRegEmail.requestFocus();
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            etRegEmail.setError("Geçerli bir e-posta adresi girin");
            etRegEmail.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etRegPassword.setError("Şifre boş olamaz");
            etRegPassword.requestFocus();
            return;
        }

        if (password.length() < 4) {
            etRegPassword.setError("Şifre en az 4 karakter olmalı");
            etRegPassword.requestFocus();
            return;
        }

        if (!password.equals(confirm)) {
            etRegPasswordConfirm.setError("Şifreler eşleşmiyor");
            etRegPasswordConfirm.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(securityAnswer)) {
            etSecurityAnswer.setError("Güvenlik sorusu cevabı boş olamaz");
            etSecurityAnswer.requestFocus();
            return;
        }

        // E-posta zaten kayıtlı mı kontrol et
        if (dbHelper.isEmailRegistered(email)) {
            etRegEmail.setError("Bu e-posta adresi zaten kayıtlı");
            etRegEmail.requestFocus();
            return;
        }

        long result = dbHelper.registerUser(name, email, password, role, securityAnswer);
        if (result != -1) {
            Toast.makeText(this, "✅ Kayıt başarılı! Giriş yapabilirsiniz.", Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this, "❌ Kayıt başarısız. Tekrar deneyin.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
