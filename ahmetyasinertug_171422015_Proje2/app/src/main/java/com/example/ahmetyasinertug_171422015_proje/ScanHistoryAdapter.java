package com.example.ahmetyasinertug_171422015_proje;

import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * ScanHistoryAdapter - Barkod tarama geçmişi için RecyclerView adapter'ı.
 * Her öğede ilaç adı, barkod numarası ve tarama zamanı gösterilir.
 * Öğeye tıklandığında callback ile barkod numarası geri bildirilir.
 */
public class ScanHistoryAdapter extends RecyclerView.Adapter<ScanHistoryAdapter.ViewHolder> {

    private Cursor cursor;
    private final OnHistoryItemClickListener listener;

    /**
     * Tarama geçmişi öğesine tıklandığında tetiklenen callback arayüzü.
     */
    public interface OnHistoryItemClickListener {
        void onHistoryItemClick(String barcode);
    }

    public ScanHistoryAdapter(Cursor cursor, OnHistoryItemClickListener listener) {
        this.cursor = cursor;
        this.listener = listener;
    }

    /**
     * Adapter'ın veri kaynağını (cursor) günceller ve listeyi yeniler.
     */
    public void swapCursor(Cursor newCursor) {
        if (this.cursor != null && !this.cursor.isClosed()) {
            this.cursor.close();
        }
        this.cursor = newCursor;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_scan_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) return;

        int nameIdx    = cursor.getColumnIndex("medicine_name");
        int barcodeIdx = cursor.getColumnIndex("barcode");
        int timeIdx    = cursor.getColumnIndex("scanned_at");

        String medicineName = (nameIdx != -1) ? cursor.getString(nameIdx) : "-";
        String barcode      = (barcodeIdx != -1) ? cursor.getString(barcodeIdx) : "-";
        String scannedAt    = (timeIdx != -1) ? cursor.getString(timeIdx) : "";

        holder.tvMedicineName.setText(medicineName);
        holder.tvBarcode.setText("Barkod: " + barcode);
        holder.tvTime.setText(scannedAt);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onHistoryItemClick(barcode);
            }
        });
    }

    @Override
    public int getItemCount() {
        return (cursor != null && !cursor.isClosed()) ? cursor.getCount() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMedicineName;
        TextView tvBarcode;
        TextView tvTime;

        ViewHolder(View itemView) {
            super(itemView);
            tvMedicineName = itemView.findViewById(R.id.tvHistoryMedicineName);
            tvBarcode      = itemView.findViewById(R.id.tvHistoryBarcode);
            tvTime         = itemView.findViewById(R.id.tvHistoryTime);
        }
    }
}
