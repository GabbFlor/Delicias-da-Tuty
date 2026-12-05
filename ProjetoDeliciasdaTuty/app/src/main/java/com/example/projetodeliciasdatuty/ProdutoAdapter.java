package com.example.projetodeliciasdatuty;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class ProdutoAdapter extends RecyclerView.Adapter<ProdutoAdapter.VH> {

    private final List<Produto> produtos;

    public ProdutoAdapter(List<Produto> produtos) {
        this.produtos = produtos;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView nome, preco, quantidade;

        VH(View view) {
            super(view);
            nome = view.findViewById(R.id.txtNomeProduto);
            preco = view.findViewById(R.id.txtPrecoProduto);
            quantidade = view.findViewById(R.id.txtQuantidadeProduto);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_produto, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Produto p = produtos.get(position);
        holder.nome.setText(p.getNome());
        holder.preco.setText(String.format(new Locale("pt", "BR"), "R$ %.2f", p.getPreco()));
        holder.quantidade.setText("Quantidade: " + p.getQuantidade());
    }

    @Override
    public int getItemCount() {
        return produtos.size();
    }
}