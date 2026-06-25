package com.example.ahmetyasinertug_171422015_proje;

import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class PatientPrescriptionActivity extends AppCompatActivity {

    private ListView lvPatientMedicines;
    private TextView tvMedicineCount;
    private TextView tvEmptyState;
    private Button fabAddMedicine;

    private DatabaseHelper dbHelper;
    private List<int[]> medicineIds;
    private List<String[]> medicineData;
    private PatientMedicineAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_prescription);




        lvPatientMedicines = findViewById(R.id.lvPatientMedicines);
        tvMedicineCount = findViewById(R.id.tvMedicineCount);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        fabAddMedicine = findViewById(R.id.fabAddMedicine);

        dbHelper = new DatabaseHelper(this);
        medicineIds = new ArrayList<>();
        medicineData = new ArrayList<>();

        adapter = new PatientMedicineAdapter();
        lvPatientMedicines.setAdapter(adapter);

        fabAddMedicine.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddMedicineDialog();
            }
        });

        loadMedicines();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMedicines();
    }

    private void loadMedicines() {
        medicineIds.clear();
        medicineData.clear();

        Cursor cursor = dbHelper.getAllPatientMedicines();
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PAT_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PAT_MED_NAME));
                String dosage = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PAT_DOSAGE));
                String frequency = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PAT_FREQUENCY));
                String notes = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PAT_NOTES));

                medicineIds.add(new int[]{id});
                medicineData.add(new String[]{
                        name != null ? name : "",
                        dosage != null ? dosage : "",
                        frequency != null ? frequency : "",
                        notes != null ? notes : ""
                });
            } while (cursor.moveToNext());
            cursor.close();
        }

        adapter.notifyDataSetChanged();
        updateUI();
    }

    private void updateUI() {
        int count = medicineData.size();
        if (count == 0) {
            tvMedicineCount.setText("Henüz ilaç eklenmedi");
            tvEmptyState.setVisibility(View.VISIBLE);
            lvPatientMedicines.setVisibility(View.GONE);
        } else {
            tvMedicineCount.setText(count + " ilaç kayıtlı");
            tvEmptyState.setVisibility(View.GONE);
            lvPatientMedicines.setVisibility(View.VISIBLE);
        }
    }

    private void showAddMedicineDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_patient_medicine, null);

        final EditText etName = dialogView.findViewById(R.id.etPatMedName);
        final EditText etDosage = dialogView.findViewById(R.id.etPatMedDosage);
        final EditText etFrequency = dialogView.findViewById(R.id.etPatMedFrequency);
        final EditText etNotes = dialogView.findViewById(R.id.etPatMedNotes);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Kaydet", null)
                .setNegativeButton("İptal", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            Button saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            saveButton.setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                String dosage = etDosage.getText().toString().trim();
                String frequency = etFrequency.getText().toString().trim();
                String notes = etNotes.getText().toString().trim();

                if (TextUtils.isEmpty(name)) {
                    etName.setError("İlaç adı zorunlu");
                    etName.requestFocus();
                    return;
                }

                long result = dbHelper.insertPatientMedicine(name, dosage, frequency, notes);
                if (result != -1) {
                    Toast.makeText(PatientPrescriptionActivity.this,
                            "İlaç başarıyla eklendi", Toast.LENGTH_SHORT).show();
                    loadMedicines();
                    dialog.dismiss();
                } else {
                    Toast.makeText(PatientPrescriptionActivity.this,
                            "Ekleme başarısız", Toast.LENGTH_SHORT).show();
                }
            });
        });

        dialog.show();
    }

    private void deleteMedicine(int id, String name) {
        new AlertDialog.Builder(this)
                .setTitle("İlaç Sil")
                .setMessage("\"" + name + "\" ilacını silmek istediğinize emin misiniz?")
                .setPositiveButton("Sil", (dialog, which) -> {
                    dbHelper.deletePatientMedicine(id);
                    Toast.makeText(this, "İlaç silindi", Toast.LENGTH_SHORT).show();
                    loadMedicines();
                })
                .setNegativeButton("İptal", null)
                .show();
    }

    private class PatientMedicineAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return medicineData.size();
        }

        @Override
        public Object getItem(int position) {
            return medicineData.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(PatientPrescriptionActivity.this)
                        .inflate(R.layout.item_patient_medicine, parent, false);
            }

            String[] data = medicineData.get(position);
            final int medId = medicineIds.get(position)[0];

            TextView tvName = convertView.findViewById(R.id.tvPatMedName);
            TextView tvDosage = convertView.findViewById(R.id.tvPatMedDosage);
            TextView tvFrequency = convertView.findViewById(R.id.tvPatMedFrequency);
            TextView tvNotes = convertView.findViewById(R.id.tvPatMedNotes);
            ImageButton btnDelete = convertView.findViewById(R.id.btnDeletePatMed);

            tvName.setText(data[0]);
            tvDosage.setText(!data[1].isEmpty() ? "💊 " + data[1] : "Dozaj belirtilmedi");
            tvFrequency.setText(!data[2].isEmpty() ? "🕐 " + data[2] : "Sıklık belirtilmedi");

            if (!data[3].isEmpty()) {
                tvNotes.setVisibility(View.VISIBLE);
                tvNotes.setText("📝 " + data[3]);
            } else {
                tvNotes.setVisibility(View.GONE);
            }

            btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    deleteMedicine(medId, data[0]);
                }
            });

            return convertView;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
