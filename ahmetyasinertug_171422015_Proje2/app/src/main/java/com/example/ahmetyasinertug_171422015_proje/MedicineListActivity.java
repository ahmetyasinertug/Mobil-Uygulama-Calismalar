package com.example.ahmetyasinertug_171422015_proje;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.text.TextWatcher;
import android.text.Editable;
import android.view.MenuItem;
import android.os.Environment;
import java.io.File;
import java.io.FileWriter;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.ItemTouchHelper;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * MedicineListActivity - Tüm kayıtlı ilaçları RecyclerView ile listeler.
 * Veritabanı boşsa uygun bir mesaj gösterir.
 */
public class MedicineListActivity extends AppCompatActivity {

    private RecyclerView    recyclerView;
    private MedicineAdapter adapter;
    private DatabaseHelper  dbHelper;
    private TextView        tvEmpty;
    private EditText        etSearch;
    private Spinner         spinnerFilterCategory;
    private FloatingActionButton fabExport;
    
    private List<Medicine>  fullList;
    private List<Medicine>  filteredList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine_list);

        recyclerView = findViewById(R.id.recyclerMedicine);
        tvEmpty      = findViewById(R.id.tvEmpty);
        etSearch     = findViewById(R.id.etSearch);
        spinnerFilterCategory = findViewById(R.id.spinnerFilterCategory);
        fabExport    = findViewById(R.id.fabExport);
        dbHelper     = new DatabaseHelper(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        setupFilterSpinner();
        setupSearch();
        setupSwipeToDelete();
        setupExport();



    }

    private void setupFilterSpinner() {
        String[] categories = getResources().getStringArray(R.array.medicine_categories);
        List<String> list = new ArrayList<>();
        list.add("Tüm Kategoriler");
        list.addAll(Arrays.asList(categories));
        
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, list);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilterCategory.setAdapter(spinnerAdapter);

        spinnerFilterCategory.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                applyFilters();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupSwipeToDelete() {
        ItemTouchHelper.SimpleCallback simpleItemTouchCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int swipeDir) {
                int position = viewHolder.getAdapterPosition();
                Medicine medicine = filteredList.get(position);
                dbHelper.deleteMedicine(medicine.getId());
                filteredList.remove(position);
                fullList.remove(medicine);
                adapter.notifyItemRemoved(position);
                Toast.makeText(MedicineListActivity.this, "İlaç silindi.", Toast.LENGTH_SHORT).show();
                if (filteredList.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    tvEmpty.setVisibility(View.VISIBLE);
                }
            }
        };

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleItemTouchCallback);
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }

    private void setupExport() {
        fabExport.setOnClickListener(v -> {
            try {
                File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File file = new File(dir, "Eczane_Stok_Listesi.csv");
                FileWriter writer = new FileWriter(file);
                
                writer.append("ID,Ad,Barkod,Kategori,Stok,SKT,Aciklama\n");
                for (Medicine m : filteredList) {
                    writer.append(String.valueOf(m.getId())).append(",");
                    writer.append(m.getName() != null ? m.getName().replace(",", " ") : "").append(",");
                    writer.append(m.getBarcode() != null ? m.getBarcode() : "").append(",");
                    writer.append(m.getCategory() != null ? m.getCategory() : "").append(",");
                    writer.append(String.valueOf(m.getStockQuantity())).append(",");
                    writer.append(m.getExpireDate() != null ? m.getExpireDate() : "").append(",");
                    writer.append(m.getDescription() != null ? m.getDescription().replace(",", " ").replace("\n", " ") : "").append("\n");
                }
                writer.flush();
                writer.close();
                Toast.makeText(this, "Liste Dışa Aktarıldı:\n" + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
            } catch (Exception e) {
                Toast.makeText(this, "Dışa aktarma hatası: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Her ekrana dönüşte listeyi güncelle
        loadMedicines();
    }

    /**
     * Veritabanından ilaçları yükler ve RecyclerView'e bağlar.
     */
    private void loadMedicines() {
        fullList = dbHelper.getAllMedicines();
        filteredList = new ArrayList<>();

        if (fullList == null || fullList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);

            filteredList.addAll(fullList);
            adapter = new MedicineAdapter(this, filteredList);
            recyclerView.setAdapter(adapter);
            applyFilters();
        }
    }

    private void applyFilters() {
        if (fullList == null) return;
        
        filteredList.clear();
        String query = etSearch.getText().toString().toLowerCase().trim();
        String selectedCategory = spinnerFilterCategory.getSelectedItem() != null ? spinnerFilterCategory.getSelectedItem().toString() : "Tüm Kategoriler";

        for (Medicine m : fullList) {
            boolean matchesSearch = m.getName().toLowerCase().contains(query) || 
                                    (m.getBarcode() != null && m.getBarcode().contains(query));
            
            boolean matchesCategory = selectedCategory.equals("Tüm Kategoriler") || 
                                      (m.getCategory() != null && m.getCategory().equals(selectedCategory));
            
            if (matchesSearch && matchesCategory) {
                filteredList.add(m);
            }
        }
        
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        
        if (filteredList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}
