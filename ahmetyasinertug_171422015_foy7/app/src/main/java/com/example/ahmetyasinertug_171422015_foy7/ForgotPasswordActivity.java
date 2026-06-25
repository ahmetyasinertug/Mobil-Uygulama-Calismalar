package com.example.ahmetyasinertug_171422015_foy7;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail;
    private Button btnGetPassword;
    private TextView tvWantToLogin, tvCreateAccount;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        mAuth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.etEmail);
        btnGetPassword = findViewById(R.id.btnGetPassword);
        tvWantToLogin = findViewById(R.id.tvWantToLogin);
        tvCreateAccount = findViewById(R.id.tvCreateAccount);

        tvWantToLogin.setOnClickListener(v -> finish());

        tvCreateAccount.setOnClickListener(v -> {
            startActivity(new Intent(ForgotPasswordActivity.this, RegistrationActivity.class));
            finish();
        });

        btnGetPassword.setOnClickListener(v -> sendPasswordResetEmail());
    }

    private void sendPasswordResetEmail() {
        String email = etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Lütfen email adresinizi giriniz");
            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Lütfen geçerli bir email adresi giriniz");
            etEmail.requestFocus();
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(ForgotPasswordActivity.this, "Şifre sıfırlama linki email adresinize gönderildi.", Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        Toast.makeText(ForgotPasswordActivity.this, "Hata: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}
