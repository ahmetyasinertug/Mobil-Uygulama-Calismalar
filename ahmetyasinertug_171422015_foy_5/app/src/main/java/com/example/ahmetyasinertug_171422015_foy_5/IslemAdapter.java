package com.example.ahmetyasinertug_171422015_foy_5;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class IslemAdapter extends RecyclerView.Adapter<IslemAdapter.IslemViewHolder> {

    private ArrayList<Islem> islemListesi;
    private OnIslemLongClickListener longClickListener;

    public interface OnIslemLongClickListener {
        void onIslemLongClick(Islem islem, int position);
    }

    public IslemAdapter(ArrayList<Islem> islemListesi, OnIslemLongClickListener longClickListener) {
        this.islemListesi = islemListesi;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public IslemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_islem, parent, false);
        return new IslemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IslemViewHolder holder, int position) {
        Islem islem = islemListesi.get(position);

        holder.tvKisiAdi.setText(islem.getKisiAdi());
        holder.tvAciklama.setText(islem.getAciklama());
        holder.tvTarih.setText(islem.getTarih());

        String miktarStr;
        int renk;
        if (islem.getIslemTipi().equals("Para Girişi")) {
            miktarStr = String.format("+%.2f TL", islem.getMiktar());
            renk = ContextCompat.getColor(holder.itemView.getContext(), R.color.incomeGreen);
        } else {
            miktarStr = String.format("-%.2f TL", islem.getMiktar());
            renk = ContextCompat.getColor(holder.itemView.getContext(), R.color.expenseRed);
        }
        holder.tvMiktar.setText(miktarStr);
        holder.tvMiktar.setTextColor(renk);

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onIslemLongClick(islem, position);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return islemListesi.size();
    }

    public static class IslemViewHolder extends RecyclerView.ViewHolder {
        TextView tvKisiAdi, tvAciklama, tvTarih, tvMiktar;

        public IslemViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKisiAdi = itemView.findViewById(R.id.tvKisiAdi);
            tvAciklama = itemView.findViewById(R.id.tvAciklama);
            tvTarih = itemView.findViewById(R.id.tvTarih);
            tvMiktar = itemView.findViewById(R.id.tvMiktar);
        }
    }
}
