package com.example.ahmetyasinertug_171422015_foy3;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class NotFragment extends Fragment {

    private static final String ARG_DERS_ADI = "dersAdi";
    private static final String ARG_VIZE_NOTU = "vizeNotu";
    private static final String ARG_FINAL_NOTU = "finalNotu";
    private static final String ARG_ORTALAMA = "ortalama";

    public static NotFragment newInstance(OgrenciNotu ogrenciNotu) {
        NotFragment fragment = new NotFragment();
        Bundle args = new Bundle();
        args.putString(ARG_DERS_ADI, ogrenciNotu.getDersAdi());
        args.putInt(ARG_VIZE_NOTU, ogrenciNotu.getVizeNotu());
        args.putInt(ARG_FINAL_NOTU, ogrenciNotu.getFinalNotu());
        args.putInt(ARG_ORTALAMA, ogrenciNotu.getOrtalama());
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_not, container, false);

        EditText etDersAdi = view.findViewById(R.id.etDersAdi);
        EditText etVizeNotu = view.findViewById(R.id.etVizeNotu);
        EditText etFinalNotu = view.findViewById(R.id.etFinalNotu);
        EditText etOrtalama = view.findViewById(R.id.etOrtalama);

        if (getArguments() != null) {
            etDersAdi.setText(getArguments().getString(ARG_DERS_ADI));
            etVizeNotu.setText(String.valueOf(getArguments().getInt(ARG_VIZE_NOTU)));
            etFinalNotu.setText(String.valueOf(getArguments().getInt(ARG_FINAL_NOTU)));
            etOrtalama.setText(String.valueOf(getArguments().getInt(ARG_ORTALAMA)));
        }

        return view;
    }
}
