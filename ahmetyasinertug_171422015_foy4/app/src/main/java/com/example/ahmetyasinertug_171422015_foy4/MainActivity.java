package com.example.ahmetyasinertug_171422015_foy4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText etAd, etSoyad, etUyruk, etTakim, etYas, etBeceri;
    Button btnListele;
    static ArrayList<Futbolcu> futbolcuListesi = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etAd      = findViewById(R.id.etAd);
        etSoyad   = findViewById(R.id.etSoyad);
        etUyruk   = findViewById(R.id.etUyruk);
        etTakim   = findViewById(R.id.etTakim);
        etYas     = findViewById(R.id.etYas);
        etBeceri  = findViewById(R.id.etBeceri);
        btnListele = findViewById(R.id.btnListele);

        btnListele.setOnClickListener(v -> {
            if (validate()) {
                Futbolcu yeni = new Futbolcu(
                        etAd.getText().toString().trim(),
                        etSoyad.getText().toString().trim(),
                        etUyruk.getText().toString().trim(),
                        etTakim.getText().toString().trim(),
                        Integer.parseInt(etYas.getText().toString()),
                        Integer.parseInt(etBeceri.getText().toString())
                );
                futbolcuListesi.add(yeni);

                Intent intent = new Intent(this, ListActivity.class);
                intent.putExtra("liste", futbolcuListesi);
                startActivity(intent);
            }
        });
    }

    private boolean validate() {
        if (etAd.getText().toString().trim().isEmpty()) {
            etAd.setError("Ad bos olamaz"); return false;
        }
        if (etSoyad.getText().toString().trim().isEmpty()) {
            etSoyad.setError("Soyad bos olamaz"); return false;
        }
        if (etUyruk.getText().toString().trim().isEmpty()) {
            etUyruk.setError("Uyruk bos olamaz"); return false;
        }
        if (etTakim.getText().toString().trim().isEmpty()) {
            etTakim.setError("Takim bos olamaz"); return false;
        }
        if (etYas.getText().toString().trim().isEmpty()) {
            etYas.setError("Yas bos olamaz"); return false;
        }
        int yas = Integer.parseInt(etYas.getText().toString());
        if (yas < 15 || yas > 50) {
            etYas.setError("Yas 15-50 arasinda olmali"); return false;
        }
        if (etBeceri.getText().toString().trim().isEmpty()) {
            etBeceri.setError("Beceri bos olamaz"); return false;
        }
        int beceri = Integer.parseInt(etBeceri.getText().toString());
        if (beceri < 0 || beceri > 100) {
            etBeceri.setError("Beceri 0-100 arasinda olmali"); return false;
        }
        return true;
    }
}