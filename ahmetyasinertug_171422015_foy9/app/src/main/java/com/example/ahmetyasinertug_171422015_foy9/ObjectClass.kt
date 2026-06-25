package com.example.ahmetyasinertug_171422015_foy9

object HesaplamaUtils {

fun celsiusToFahrenheit(celsius: Double): Double {
    return celsius * 1.8 + 32
}

fun dikdortgenCevresi(uzunluk: Double, genislik: Double): Double {
    return 2 * (uzunluk + genislik)
}

fun faktoriyel(sayi: Long): Long {
    if (sayi < 0) throw IllegalArgumentException("Negatif sayı girilemez")
    if (sayi == 0L || sayi == 1L) return 1L
    var sonuc = 1L
    for (i in 2..sayi) sonuc *= i
    return sonuc
}

fun harfSayisi(kelime: String, harf: Char): Int {
    return kelime.count { it == harf }
}

fun icAcilarToplami(kenarSayisi: Int): Int {
    if (kenarSayisi < 3) throw IllegalArgumentException("En az 3 kenar gerekli")
    return (kenarSayisi - 2) * 180
}

fun maasHesapla(gunSayisi: Int): Double {
    val toplamSaat = gunSayisi * 8
    return if (toplamSaat <= 160) {
        toplamSaat * 10.0
    } else {
        (160 * 10.0) + ((toplamSaat - 160) * 20.0)
    }
}

fun kotaUcretiHesapla(kotaGB: Double): Double {
    return if (kotaGB <= 50.0) {
        100.0
    } else {
        100.0 + (kotaGB - 50.0) * 4.0
    }
}
}