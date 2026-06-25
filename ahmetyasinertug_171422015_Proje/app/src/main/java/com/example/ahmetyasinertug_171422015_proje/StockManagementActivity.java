package com.example.ahmetyasinertug_171422015_proje;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StockManagementActivity extends AppCompatActivity {

    private RecyclerView recyclerMedicines;
    private MedicineAdapter medicineAdapter;
    private DatabaseHelper dbHelper;
    private TextView tvEmptyState;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_management);

        dbHelper = new DatabaseHelper(this);
        
        recyclerMedicines = findViewById(R.id.recyclerMedicines);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        
        recyclerMedicines.setLayoutManager(new LinearLayoutManager(this));

        loadMedicines();
    }

    private void loadMedicines() {
        List<Medicine> medicineList = dbHelper.getAllMedicines();
        
        if (medicineList.isEmpty()) {
            tvEmptyState.setVisibility(TextView.VISIBLE);
            recyclerMedicines.setVisibility(TextView.GONE);
        } else {
            tvEmptyState.setVisibility(TextView.GONE);
            recyclerMedicines.setVisibility(TextView.VISIBLE);
            
            medicineAdapter = new MedicineAdapter(this, medicineList);
            recyclerMedicines.setAdapter(medicineAdapter);
        }
    }
}
