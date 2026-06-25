package com.example.ahmetyasinertug_171422015_foy3;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        List<OgrenciNotu> ogrenciNotlari = new ArrayList<>();
        ogrenciNotlari.add(new OgrenciNotu("Programlama-1", 50, 50, 50));
        ogrenciNotlari.add(new OgrenciNotu("Bilgisayar Ağları", 60, 80, 70));
        ogrenciNotlari.add(new OgrenciNotu("Yapay Zeka", 80, 50, 65));

        ViewPager2 viewPager = findViewById(R.id.viewPager);
        ViewPagerAdapter adapter = new ViewPagerAdapter(this, ogrenciNotlari);
        viewPager.setAdapter(adapter);
    }
}