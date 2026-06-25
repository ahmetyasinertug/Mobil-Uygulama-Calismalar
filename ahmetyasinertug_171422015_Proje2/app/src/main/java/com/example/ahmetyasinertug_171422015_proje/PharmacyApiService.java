package com.example.ahmetyasinertug_171422015_proje;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;

/**
 * PharmacyApiService - CollectAPI nöbetçi eczane servisi arayüzü.
 * Base URL: https://api.collectapi.com/
 * Endpoint: health/dutyPharmacy
 */
public interface PharmacyApiService {

    @GET("health/dutyPharmacy")
    Call<PharmacyResponse> getDutyPharmacies(
            @Header("authorization") String apiKey,
            @Header("content-type") String contentType,
            @Query("il") String city
    );
}
