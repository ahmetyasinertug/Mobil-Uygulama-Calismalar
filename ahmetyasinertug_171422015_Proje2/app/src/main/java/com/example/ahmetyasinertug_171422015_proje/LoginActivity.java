package com.example.ahmetyasinertug_171422015_proje;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

/**
 * LoginActivity - Uygulamanın giriş ekranı.
 * E-posta ve şifre ile DB üzerinden giriş yapılır.
 * Şifremi unuttum (güvenlik sorusu ile) ve Kayıt Ol özellikleri mevcuttur.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private Button   btnLogin;
    private TextView tvForgotPassword;
    private TextView tvBackToSelection;
    private TextView tvRegister;
    private TextView tvLoginTitle;

    private DatabaseHelper dbHelper;
    private String role;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Giriş Yap");
        }

        dbHelper = new DatabaseHelper(this);
        role = getIntent().getStringExtra("ROLE");
        if (role == null) role = "ECZANE";

        etUsername         = findViewById(R.id.etUsername);
        etPassword         = findViewById(R.id.etPassword);
        btnLogin           = findViewById(R.id.btnLogin);
        tvForgotPassword   = findViewById(R.id.tvForgotPassword);
        tvBackToSelection  = findViewById(R.id.tvBackToSelection);
        tvRegister         = findViewById(R.id.tvRegister);
        tvLoginTitle       = findViewById(R.id.tvLoginTitle);

        // Rol bilgisine göre başlık ayarla
        if ("HASTA".equals(role)) {
            tvLoginTitle.setText("Hasta Girişi");
        } else {
            tvLoginTitle.setText("Eczane Yönetim");
        }

        // Giriş butonuna tıklama
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doLogin();
            }
        });

        // Şifremi Unuttum
        tvForgotPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showForgotPasswordStep1();
            }
        });

        // Kayıt Ol sayfasına git
        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                intent.putExtra("ROLE", role);
                startActivity(intent);
            }
        });

        // Giriş tipi seçimine geri dön
        tvBackToSelection.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    /**
     * E-posta ve şifreyi veritabanından doğrular.
     * Başarılı ise kullanıcı adını Intent ile birlikte iletir.
     */
    private void doLogin() {
        String email    = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etUsername.setError("E-posta adresi boş olamaz");
            etUsername.requestFocus();
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            etUsername.setError("Geçerli bir e-posta adresi girin");
            etUsername.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Şifre boş olamaz");
            etPassword.requestFocus();
            return;
        }

        // Veritabanından doğrulama
        String[] user = dbHelper.loginUser(email, password);

        if (user != null) {
            String userName  = user[0];
            String userEmail = user[1];
            String userRole  = user[2];

            Toast.makeText(this, "✅ Hoş geldiniz, " + userName + "!", Toast.LENGTH_SHORT).show();

            Intent intent;
            if ("HASTA".equals(role)) {
                intent = new Intent(LoginActivity.this, PatientDashboardActivity.class);
            } else {
                intent = new Intent(LoginActivity.this, MainActivity.class);
            }

            intent.putExtra("USER_NAME", userName);
            intent.putExtra("USER_EMAIL", userEmail);
            intent.putExtra("USER_ROLE", role);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            Toast.makeText(this, "❌ E-posta veya şifre hatalı!", Toast.LENGTH_SHORT).show();
            etPassword.setText("");
        }
    }

    // ================================================================
    // ŞİFREMİ UNUTTUM — 3 Adımlı Güvenlik Sorusu Doğrulama
    // ================================================================

    /**
     * Adım 1: E-posta adresini gir ve kayıtlı olup olmadığını kontrol et.
     */
    private void showForgotPasswordStep1() {
        final EditText etResetEmail = new EditText(this);
        etResetEmail.setHint("Kayıtlı e-posta adresiniz");
        etResetEmail.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        etResetEmail.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(this)
                .setTitle("🔑 Şifre Sıfırlama — Adım 1/3")
                .setMessage("Kayıt olurken kullandığınız e-posta adresini girin.")
                .setView(etResetEmail)
                .setPositiveButton("İleri", (dialog, which) -> {
                    String resetEmail = etResetEmail.getText().toString().trim();
                    if (TextUtils.isEmpty(resetEmail) || !resetEmail.contains("@")) {
                        Toast.makeText(this, "Geçerli bir e-posta adresi girin", Toast.LENGTH_SHORT).show();
                    } else if (!dbHelper.isEmailRegistered(resetEmail)) {
                        Toast.makeText(this, "❌ Bu e-posta adresi kayıtlı değil!", Toast.LENGTH_SHORT).show();
                    } else {
                        showForgotPasswordStep2(resetEmail);
                    }
                })
                .setNegativeButton("İptal", null)
                .show();
    }

    /**
     * Adım 2: Güvenlik sorusunu cevapla.
     * Soru: "İlk evcil hayvanınızın adı neydi?"
     */
    private void showForgotPasswordStep2(final String email) {
        final EditText etAnswer = new EditText(this);
        etAnswer.setHint("Cevabınızı girin");
        etAnswer.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        etAnswer.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(this)
                .setTitle("🐾 Güvenlik Sorusu — Adım 2/3")
                .setMessage("İlk evcil hayvanınızın adı neydi?")
                .setView(etAnswer)
                .setPositiveButton("Doğrula", (dialog, which) -> {
                    String answer = etAnswer.getText().toString().trim();
                    if (TextUtils.isEmpty(answer)) {
                        Toast.makeText(this, "Lütfen cevabınızı girin", Toast.LENGTH_SHORT).show();
                    } else if (dbHelper.verifySecurityAnswer(email, answer)) {
                        showForgotPasswordStep3(email);
                    } else {
                        Toast.makeText(this, "❌ Güvenlik sorusu cevabı yanlış!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("İptal", null)
                .show();
    }

    /**
     * Adım 3: Yeni şifre belirle.
     */
    private void showForgotPasswordStep3(final String email) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 16);

        final EditText etNewPassword = new EditText(this);
        etNewPassword.setHint("Yeni şifre (en az 4 karakter)");
        etNewPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(etNewPassword);

        final EditText etConfirmPassword = new EditText(this);
        etConfirmPassword.setHint("Yeni şifre tekrar");
        etConfirmPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = 16;
        etConfirmPassword.setLayoutParams(params);
        layout.addView(etConfirmPassword);

        new AlertDialog.Builder(this)
                .setTitle("🔒 Yeni Şifre — Adım 3/3")
                .setMessage("Hesabınız doğrulandı! Yeni şifrenizi belirleyin.")
                .setView(layout)
                .setPositiveButton("Şifreyi Güncelle", (dialog, which) -> {
                    String newPass = etNewPassword.getText().toString().trim();
                    String confirmPass = etConfirmPassword.getText().toString().trim();

                    if (TextUtils.isEmpty(newPass) || newPass.length() < 4) {
                        Toast.makeText(this, "Şifre en az 4 karakter olmalı", Toast.LENGTH_SHORT).show();
                    } else if (!newPass.equals(confirmPass)) {
                        Toast.makeText(this, "Şifreler eşleşmiyor!", Toast.LENGTH_SHORT).show();
                    } else {
                        int result = dbHelper.resetPassword(email, newPass);
                        if (result > 0) {
                            Toast.makeText(this,
                                    "✅ Şifreniz başarıyla güncellendi! Yeni şifrenizle giriş yapabilirsiniz.",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "❌ Şifre güncelleme başarısız!", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("İptal", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
