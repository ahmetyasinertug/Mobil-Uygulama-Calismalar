package com.example.ahmetyasinertug_171422015_proje;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * PharmacyLocatorActivity - CollectAPI üzerinden nöbetçi eczane sorgulama.
 *
 * API: https://api.collectapi.com/health/dutyPharmacy
 * İl parametresi ile nöbetçi eczaneler sorgulanır.
 * API erişimi başarısız olursa yerel veritabanından sonuç döner.
 */
public class PharmacyLocatorActivity extends AppCompatActivity {

    private static final String BASE_URL = "https://api.collectapi.com/";
    private static final String API_KEY  = "apikey 1T75HkjcPWPVvH9eVTDYcs:1qrX5NclsQkWkFjvOcChVl";

    private EditText etSearchLocation;
    private Button btnSearch;
    private ListView lvPharmacies;
    private TextView tvResultCount;
    private TextView tvEmptyState;
    private ProgressBar progressBar;

    private List<PharmacyResponse.PharmacyItem> pharmacyList;
    private PharmacyAdapter adapter;
    private PharmacyApiService apiService;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pharmacy_locator);

        etSearchLocation = findViewById(R.id.etSearchLocation);
        btnSearch = findViewById(R.id.btnSearch);
        lvPharmacies = findViewById(R.id.lvPharmacies);
        tvResultCount = findViewById(R.id.tvResultCount);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        progressBar = findViewById(R.id.progressBar);

        pharmacyList = new ArrayList<>();
        adapter = new PharmacyAdapter();
        lvPharmacies.setAdapter(adapter);
        dbHelper = new DatabaseHelper(this);

        // Retrofit client oluştur
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(PharmacyApiService.class);

        btnSearch.setOnClickListener(v -> searchPharmacies());
    }

    /**
     * Girilen şehir adı ile CollectAPI'den nöbetçi eczaneleri sorgular.
     * API hatası durumunda veritabanındaki kayıtlardan sonuç döner.
     */
    private void searchPharmacies() {
        String query = etSearchLocation.getText().toString().trim();
        if (TextUtils.isEmpty(query)) {
            Toast.makeText(this, getString(R.string.error_empty_city), Toast.LENGTH_SHORT).show();
            return;
        }

        String cityName = capitalizeCity(query);

        // Yükleniyor göster
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);
        lvPharmacies.setVisibility(View.GONE);
        tvResultCount.setText("");
        btnSearch.setEnabled(false);

        Call<PharmacyResponse> call = apiService.getDutyPharmacies(
                API_KEY,
                "application/json",
                cityName
        );

        call.enqueue(new Callback<PharmacyResponse>() {
            @Override
            public void onResponse(Call<PharmacyResponse> call, Response<PharmacyResponse> response) {
                progressBar.setVisibility(View.GONE);
                btnSearch.setEnabled(true);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<PharmacyResponse.PharmacyItem> results = response.body().getResult();

                    if (results != null && !results.isEmpty()) {
                        pharmacyList.clear();
                        pharmacyList.addAll(results);
                        adapter.notifyDataSetChanged();

                        tvEmptyState.setVisibility(View.GONE);
                        lvPharmacies.setVisibility(View.VISIBLE);
                        tvResultCount.setText(getString(R.string.result_count_found, pharmacyList.size(), cityName));

                        Toast.makeText(PharmacyLocatorActivity.this,
                                getString(R.string.toast_found, pharmacyList.size()), Toast.LENGTH_SHORT).show();
                    } else {
                        showEmptyState(cityName);
                    }
                } else {
                    // API yanıt hatası — yerel veriye düş
                    loadFromLocalDatabase(cityName);
                }
            }

            @Override
            public void onFailure(Call<PharmacyResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                btnSearch.setEnabled(true);
                // Bağlantı hatası — yerel veriye düş
                loadFromLocalDatabase(cityName);
            }
        });
    }

    /**
     * API erişimi başarısız olduğunda veritabanındaki eczane verilerini yükler.
     */
    private void loadFromLocalDatabase(String cityName) {
        List<String[]> localData = dbHelper.getPharmaciesByCity(cityName);

        if (localData != null && !localData.isEmpty()) {
            pharmacyList.clear();
            for (String[] data : localData) {
                PharmacyResponse.PharmacyItem item = new PharmacyResponse.PharmacyItem();
                item.setName(data[0]);
                item.setDistrict(data[1]);
                item.setAddress(data[2]);
                item.setPhone(data[3]);
                pharmacyList.add(item);
            }
            adapter.notifyDataSetChanged();

            tvEmptyState.setVisibility(View.GONE);
            lvPharmacies.setVisibility(View.VISIBLE);
            tvResultCount.setText(getString(R.string.result_count_found_local, pharmacyList.size(), cityName));

            Toast.makeText(this, getString(R.string.toast_local_fallback),
                    Toast.LENGTH_LONG).show();
        } else {
            showEmptyState(cityName);
            Toast.makeText(this, getString(R.string.toast_no_internet_local),
                    Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Sonuç bulunamadığında boş durum mesajını gösterir.
     */
    private void showEmptyState(String cityName) {
        pharmacyList.clear();
        adapter.notifyDataSetChanged();
        tvEmptyState.setText(getString(R.string.empty_state_not_found, cityName));
        tvEmptyState.setVisibility(View.VISIBLE);
        lvPharmacies.setVisibility(View.GONE);
        tvResultCount.setText("");
    }

    /**
     * Şehir adının ilk harfini büyük yapar.
     */
    private String capitalizeCity(String city) {
        if (city == null || city.isEmpty()) return city;
        return city.substring(0, 1).toUpperCase(new java.util.Locale("tr", "TR"))
                + city.substring(1).toLowerCase(new java.util.Locale("tr", "TR"));
    }

    // ================================================================
    // ADAPTER — Nöbetçi Eczane Listesi
    // ================================================================

    private class PharmacyAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return pharmacyList.size();
        }

        @Override
        public Object getItem(int position) {
            return pharmacyList.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(PharmacyLocatorActivity.this)
                        .inflate(R.layout.item_pharmacy, parent, false);
            }

            PharmacyResponse.PharmacyItem pharmacy = pharmacyList.get(position);

            TextView tvName = convertView.findViewById(R.id.tvPharmacyName);
            TextView tvDistrict = convertView.findViewById(R.id.tvPharmacyDistrict);
            TextView tvAddress = convertView.findViewById(R.id.tvPharmacyAddress);
            TextView tvPhone = convertView.findViewById(R.id.tvPharmacyPhone);

            tvName.setText(pharmacy.getName() != null ? pharmacy.getName() : PharmacyLocatorActivity.this.getString(R.string.pharmacy_name_unknown));
            tvDistrict.setText(pharmacy.getDistrict() != null ? PharmacyLocatorActivity.this.getString(R.string.pharmacy_district_format, pharmacy.getDistrict()) : "");
            tvAddress.setText(pharmacy.getAddress() != null ? pharmacy.getAddress() : PharmacyLocatorActivity.this.getString(R.string.pharmacy_address_unknown));
            tvPhone.setText(pharmacy.getPhone() != null ? PharmacyLocatorActivity.this.getString(R.string.pharmacy_phone_format, pharmacy.getPhone()) : PharmacyLocatorActivity.this.getString(R.string.pharmacy_phone_unknown));

            return convertView;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}