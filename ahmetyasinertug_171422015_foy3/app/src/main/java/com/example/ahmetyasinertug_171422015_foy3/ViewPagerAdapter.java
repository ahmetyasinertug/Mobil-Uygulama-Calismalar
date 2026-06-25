package com.example.ahmetyasinertug_171422015_foy3;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.List;

public class ViewPagerAdapter extends FragmentStateAdapter {

    private List<OgrenciNotu> ogrenciNotlari;

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity, List<OgrenciNotu> ogrenciNotlari) {
        super(fragmentActivity);
        this.ogrenciNotlari = ogrenciNotlari;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return NotFragment.newInstance(ogrenciNotlari.get(position));
    }

    @Override
    public int getItemCount() {
        return ogrenciNotlari.size();
    }
}
