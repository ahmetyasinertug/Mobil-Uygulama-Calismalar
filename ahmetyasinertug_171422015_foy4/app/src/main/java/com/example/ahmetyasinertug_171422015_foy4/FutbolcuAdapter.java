package com.example.ahmetyasinertug_171422015_foy4;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class FutbolcuAdapter extends
        RecyclerView.Adapter<FutbolcuAdapter.ViewHolder> {

    private ArrayList<Futbolcu> liste;

    public FutbolcuAdapter(ArrayList<Futbolcu> liste) {
        this.liste = liste;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAdSoyad, tvUyruk, tvTakim, tvYas, tvBeceri;

        public ViewHolder(View view) {
            super(view);
            tvAdSoyad = view.findViewById(R.id.tvAdSoyad);
            tvUyruk   = view.findViewById(R.id.tvUyruk);
            tvTakim   = view.findViewById(R.id.tvTakim);
            tvYas     = view.findViewById(R.id.tvYas);
            tvBeceri  = view.findViewById(R.id.tvBeceri);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_futbolcu, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Futbolcu f = liste.get(position);
        holder.tvAdSoyad.setText(f.getTamAd());
        holder.tvUyruk.setText(f.getUyruk());
        holder.tvTakim.setText(f.getTakim());
        holder.tvYas.setText("Age: " + f.getYas());
        holder.tvBeceri.setText(String.valueOf(f.getBeceri()));
    }

    @Override
    public int getItemCount() { return liste.size(); }
}