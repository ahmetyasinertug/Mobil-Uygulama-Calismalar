package com.example.ahmetyasinertug_171422015_proje;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class RoleSelectionActivity extends AppCompatActivity {

    private Button btnEczaneGirisi;
    private Button btnHastaGirisi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        btnEczaneGirisi = findViewById(R.id.btnEczaneGirisi);
        btnHastaGirisi = findViewById(R.id.btnHastaGirisi);

        btnEczaneGirisi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RoleSelectionActivity.this, LoginActivity.class);
                intent.putExtra("ROLE", "ECZANE");
                startActivity(intent);
            }
        });

        btnHastaGirisi.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RoleSelectionActivity.this, LoginActivity.class);
                intent.putExtra("ROLE", "HASTA");
                startActivity(intent);
            }
        });
    }
}
