package com.example.projetodeliciasdatuty;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class CarrosselAdapter extends RecyclerView.Adapter<CarrosselAdapter.VH> {

    private final int[] imagens;

    public CarrosselAdapter(int[] imagens) {
        this.imagens = imagens;
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;

        VH(View view) {
            super(view);
            img = view.findViewById(R.id.imageView);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carrossel, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.img.setImageResource(imagens[position]);
    }

    @Override
    public int getItemCount() {
        return imagens.length;
    }
}