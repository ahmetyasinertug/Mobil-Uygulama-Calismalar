package com.example.ahmetyasinertug_171422015_proje;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * MedicineAdapter - İlaç listesini RecyclerView ile gösteren adapter.
 * Her satırda: İsim, Barkod, Son Kullanma Tarihi, Açıklama + Sil butonu
 */
public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder> {

    private Context       context;
    private List<Medicine> medicineList;
    private DatabaseHelper dbHelper;

    public MedicineAdapter(Context context, List<Medicine> medicineList) {
        this.context     = context;
        this.medicineList = medicineList;
        this.dbHelper    = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public MedicineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_medicine, parent, false);
        return new MedicineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicineViewHolder holder, int position) {
        Medicine medicine = medicineList.get(position);

        holder.tvName.setText(medicine.getName() != null ? medicine.getName() : "-");
        holder.tvBarcode.setText("Barkod: " + (medicine.getBarcode() != null && !medicine.getBarcode().isEmpty()
                ? medicine.getBarcode() : "Yok"));
        holder.tvDescription.setText(medicine.getDescription() != null && !medicine.getDescription().isEmpty()
                ? medicine.getDescription() : "Açıklama yok");
                
        // Kategori
        holder.tvCategory.setText(medicine.getCategory() != null ? medicine.getCategory() : "Genel");

        // Stok Durumu
        int stock = medicine.getStockQuantity();
        if (stock < 10) {
            holder.tvStock.setTextColor(Color.RED);
            holder.tvStock.setText("Stok: " + stock + " ⚠️ (Kritik)");
        } else {
            holder.tvStock.setTextColor(Color.parseColor("#3F51B5"));
            holder.tvStock.setText("Stok: " + stock);
        }

        // SKT Kontrolü
        holder.tvExpireDate.setText("SKT: " + (medicine.getExpireDate() != null && !medicine.getExpireDate().isEmpty()
                ? medicine.getExpireDate() : "Belirtilmemiş"));
        holder.tvExpireDate.setTextColor(Color.parseColor("#E05000")); // Varsayılan renk

        try {
            if (medicine.getExpireDate() != null && !medicine.getExpireDate().isEmpty()) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                Date expDate = sdf.parse(medicine.getExpireDate());
                long diffInMillies = expDate.getTime() - new Date().getTime();
                long diffDays = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);
                if (diffDays <= 30) {
                    holder.tvExpireDate.setTextColor(Color.RED);
                    holder.tvExpireDate.setText("SKT: " + medicine.getExpireDate() + " (⚠️ SKT Yaklaştı)");
                }
            }
        } catch (Exception e) {
            // Hatalı format
        }

        // Satış Butonu
        holder.btnSell.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int adapterPos = holder.getAdapterPosition();
                if (adapterPos == RecyclerView.NO_ID) return;
                
                Medicine m = medicineList.get(adapterPos);
                int s = m.getStockQuantity();
                if (s > 0) {
                    s--;
                    m.setStockQuantity(s);
                    dbHelper.updateStock(m.getId(), s);
                    notifyItemChanged(adapterPos);
                    Toast.makeText(context, "1 Adet Satıldı. Kalan: " + s, Toast.LENGTH_SHORT).show();

                    // Stok 10'un altına düştüğünde sahte bildirim gönder (sadece uygulama açıkken)
                    if (s < 10) {
                        sendLowStockNotification(m.getName(), s);
                    }
                } else {
                    Toast.makeText(context, "Stok zaten 0!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Sil butonu
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int adapterPos = holder.getAdapterPosition();
                if (adapterPos == RecyclerView.NO_ID) return;
                showDeleteConfirmation(adapterPos);
            }
        });
    }

    /**
     * Silme onay diyalogu gösterir.
     */
    private void showDeleteConfirmation(int position) {
        new AlertDialog.Builder(context)
                .setTitle("İlaç Sil")
                .setMessage("Bu ilacı silmek istediğinize emin misiniz?")
                .setPositiveButton("Evet", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Medicine medicine = medicineList.get(position);
                        dbHelper.deleteMedicine(medicine.getId());
                        medicineList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, medicineList.size());
                        Toast.makeText(context, "İlaç silindi.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hayır", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return medicineList != null ? medicineList.size() : 0;
    }

    private void sendLowStockNotification(String medicineName, int stock) {
        new AlertDialog.Builder(context)
                .setTitle("⚠️ Kritik Stok Uyarısı")
                .setMessage(medicineName + " adlı ilacın stoku 10'un altına düştü!\n\nKalan Stok: " + stock)
                .setPositiveButton("Tamam", null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }

    // ---- ViewHolder ----
    static class MedicineViewHolder extends RecyclerView.ViewHolder {
        TextView    tvName;
        TextView    tvCategory;
        TextView    tvBarcode;
        TextView    tvExpireDate;
        TextView    tvStock;
        TextView    tvDescription;
        ImageButton btnDelete;
        Button      btnSell;

        public MedicineViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName        = itemView.findViewById(R.id.tvItemName);
            tvCategory    = itemView.findViewById(R.id.tvItemCategory);
            tvBarcode     = itemView.findViewById(R.id.tvItemBarcode);
            tvExpireDate  = itemView.findViewById(R.id.tvItemExpireDate);
            tvStock       = itemView.findViewById(R.id.tvItemStock);
            tvDescription = itemView.findViewById(R.id.tvItemDescription);
            btnDelete     = itemView.findViewById(R.id.btnDelete);
            btnSell       = itemView.findViewById(R.id.btnSell);
        }
    }
}
