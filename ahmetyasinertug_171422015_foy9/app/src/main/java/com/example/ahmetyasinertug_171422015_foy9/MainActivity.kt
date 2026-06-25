package com.example.ahmetyasinertug_171422015_foy9

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etCelsius = findViewById<EditText>(R.id.etCelsius)
        val btnCelsius = findViewById<Button>(R.id.btnCelsius)
        val tvCelsiusResult = findViewById<TextView>(R.id.tvCelsiusResult)

        val etUzunluk = findViewById<EditText>(R.id.etUzunluk)
        val etGenislik = findViewById<EditText>(R.id.etGenislik)
        val btnDikdortgen = findViewById<Button>(R.id.btnDikdortgen)
        val tvDikdortgenResult = findViewById<TextView>(R.id.tvDikdortgenResult)

        val etFaktoriyel = findViewById<EditText>(R.id.etFaktoriyel)
        val btnFaktoriyel = findViewById<Button>(R.id.btnFaktoriyel)
        val tvFaktoriyelResult = findViewById<TextView>(R.id.tvFaktoriyelResult)

        val etKelime = findViewById<EditText>(R.id.etKelime)
        val etHarf = findViewById<EditText>(R.id.etHarf)
        val btnHarf = findViewById<Button>(R.id.btnHarf)
        val tvHarfResult = findViewById<TextView>(R.id.tvHarfResult)

        val etKenarSayisi = findViewById<EditText>(R.id.etKenarSayisi)
        val btnAci = findViewById<Button>(R.id.btnAci)
        val tvAciResult = findViewById<TextView>(R.id.tvAciResult)

        val etGunSayisi = findViewById<EditText>(R.id.etGunSayisi)
        val btnMaas = findViewById<Button>(R.id.btnMaas)
        val tvMaasResult = findViewById<TextView>(R.id.tvMaasResult)

        val etKota = findViewById<EditText>(R.id.etKota)
        val btnKota = findViewById<Button>(R.id.btnKota)
        val tvKotaResult = findViewById<TextView>(R.id.tvKotaResult)

        btnCelsius.setOnClickListener {
            val input = etCelsius.text.toString()
            if (input.isEmpty()) {
                Toast.makeText(this, "Celsius değeri girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val celsius = input.toDoubleOrNull()
            if (celsius == null) {
                Toast.makeText(this, "Geçerli bir sayı girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val fahrenheit = HesaplamaUtils.celsiusToFahrenheit(celsius)
            tvCelsiusResult.text = "$celsius °C = ${"%.2f".format(fahrenheit)} °F"
            tvCelsiusResult.visibility = View.VISIBLE
        }

        btnDikdortgen.setOnClickListener {
            val uzunlukStr = etUzunluk.text.toString()
            val genislikStr = etGenislik.text.toString()
            if (uzunlukStr.isEmpty() || genislikStr.isEmpty()) {
                Toast.makeText(this, "Uzunluk ve genişlik girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val uzunluk = uzunlukStr.toDoubleOrNull()
            val genislik = genislikStr.toDoubleOrNull()
            if (uzunluk == null || genislik == null) {
                Toast.makeText(this, "Geçerli sayılar girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val cevre = HesaplamaUtils.dikdortgenCevresi(uzunluk, genislik)
            tvDikdortgenResult.text = "Uzunluk: $uzunluk, Genişlik: $genislik\nÇevre = ${"%.2f".format(cevre)}"
            tvDikdortgenResult.visibility = View.VISIBLE
        }

        btnFaktoriyel.setOnClickListener {
            val input = etFaktoriyel.text.toString()
            if (input.isEmpty()) {
                Toast.makeText(this, "Bir sayı girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val sayi = input.toLongOrNull()
            if (sayi == null || sayi < 0) {
                Toast.makeText(this, "0 veya pozitif tam sayı girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            try {
                val sonuc = HesaplamaUtils.faktoriyel(sayi)
                tvFaktoriyelResult.text = "$sayi! = $sonuc"
                tvFaktoriyelResult.visibility = View.VISIBLE
            } catch (e: IllegalArgumentException) {
                Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
            }
        }

        btnHarf.setOnClickListener {
            val kelime = etKelime.text.toString()
            val harfStr = etHarf.text.toString()
            if (kelime.isEmpty()) {
                Toast.makeText(this, "Bir kelime girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (harfStr.isEmpty()) {
                Toast.makeText(this, "Bir harf girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val harf = harfStr[0]
            val adet = HesaplamaUtils.harfSayisi(kelime, harf)
            tvHarfResult.text = "\"$kelime\" kelimesinde '$harf' harfi $adet kez geçiyor"
            tvHarfResult.visibility = View.VISIBLE
        }

        btnAci.setOnClickListener {
            val input = etKenarSayisi.text.toString()
            if (input.isEmpty()) {
                Toast.makeText(this, "Kenar sayısı girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val kenarSayisi = input.toIntOrNull()
            if (kenarSayisi == null || kenarSayisi < 3) {
                Toast.makeText(this, "En az 3 kenar gerekli", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            try {
                val toplam = HesaplamaUtils.icAcilarToplami(kenarSayisi)
                tvAciResult.text = "$kenarSayisi kenarlı çokgenin iç açılar toplamı = $toplam°"
                tvAciResult.visibility = View.VISIBLE
            } catch (e: IllegalArgumentException) {
                Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
            }
        }

        btnMaas.setOnClickListener {
            val input = etGunSayisi.text.toString()
            if (input.isEmpty()) {
                Toast.makeText(this, "Gün sayısı girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val gunSayisi = input.toIntOrNull()
            if (gunSayisi == null || gunSayisi < 0) {
                Toast.makeText(this, "Geçerli bir gün sayısı girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val maas = HesaplamaUtils.maasHesapla(gunSayisi)
            tvMaasResult.text = "$gunSayisi gün çalışma = ${"%.2f".format(maas)} ₺"
            tvMaasResult.visibility = View.VISIBLE
        }

        btnKota.setOnClickListener {
            val input = etKota.text.toString()
            if (input.isEmpty()) {
                Toast.makeText(this, "Kota miktarı girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val kotaGB = input.toDoubleOrNull()
            if (kotaGB == null || kotaGB < 0) {
                Toast.makeText(this, "Geçerli bir kota değeri girin", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val ucret = HesaplamaUtils.kotaUcretiHesapla(kotaGB)
            tvKotaResult.text = "${"%.1f".format(kotaGB)} GB kota ücreti = ${"%.2f".format(ucret)} ₺"
            tvKotaResult.visibility = View.VISIBLE
        }
    }
}