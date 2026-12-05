package com.example.projetodeliciasdatuty;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class carrinhoAdapter extends RecyclerView.Adapter<carrinhoAdapter.VH> {

    // Avisa a tela do carrinho que a lista mudou (para recalcular o total)
    public interface AoMudar {
        void onMudou();
    }

    private final List<Produto> produtos;
    private final AoMudar listener;

    public carrinhoAdapter(List<Produto> produtos, AoMudar listener) {
        this.produtos = produtos;
        this.listener = listener;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView item, remover;

        VH(View view) {
            super(view);
            item = view.findViewById(R.id.txtItem);
            remover = view.findViewById(R.id.btnRemover);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_carrinho, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Produto p = produtos.get(position);

        holder.item.setText(String.format(new Locale("pt", "BR"),
                "%s - R$%.2f x%d", p.getNome(), p.getPreco(), p.getQuantidade()));

        holder.remover.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                CarrinhoManager.remover(pos);
                notifyItemRemoved(pos);
                listener.onMudou();
            }
        });
    }

    @Override
    public int getItemCount() {
        return produtos.size();
    }
}