package com.example.ahmetyasinertug_171422015_foy_5;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements IslemAdapter.OnIslemLongClickListener {

    private RecyclerView    recyclerView;
    private IslemAdapter    adapter;
    private TextView        tvToplam;
    private DatabaseHelper  dbHelper;
    private ArrayList<Islem> islemListesi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper     = new DatabaseHelper(this);
        islemListesi = new ArrayList<>();

        recyclerView = findViewById(R.id.recyclerView);
        tvToplam     = findViewById(R.id.tvToplam);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));

        adapter = new IslemAdapter(islemListesi, this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fabEkle = findViewById(R.id.fabEkle);
        fabEkle.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EkleActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Veritabanından tüm kayıtları yükle
        islemListesi.clear();
        islemListesi.addAll(dbHelper.tumIslemleriGetir());
        adapter.notifyDataSetChanged();
        toplamGuncelle();
    }

    private void toplamGuncelle() {
        // Net bakiyeyi veritabanından hesapla
        double toplam = dbHelper.netBakiyeHesapla();
        tvToplam.setText(String.format("%.2f TL", toplam));
    }

    @Override
    public void onIslemLongClick(Islem islem, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(islem.getKisiAdi());
        builder.setMessage("Bu işlem için ne yapmak istiyorsunuz?");

        builder.setPositiveButton("Güncelle", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent intent = new Intent(MainActivity.this, GuncelleActivity.class);
                intent.putExtra("islem_id", islem.getId());
                startActivity(intent);
            }
        });

        builder.setNegativeButton("Sil", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                // SQL: DELETE FROM islemler WHERE id=?
                dbHelper.islemSil(islem.getId());
                islemListesi.remove(position);
                adapter.notifyItemRemoved(position);
                adapter.notifyItemRangeChanged(position, islemListesi.size());
                toplamGuncelle();
            }
        });

        builder.setNeutralButton("İptal", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });

        builder.show();
    }
}