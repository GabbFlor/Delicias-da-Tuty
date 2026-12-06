package com.example.projetodeliciasdatuty;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProdutoCardAdapter extends RecyclerView.Adapter<ProdutoCardAdapter.VH> {

    private final List<ProdutoCard> todos;
    private final List<ProdutoCard> exibidos;

    public ProdutoCardAdapter(List<ProdutoCard> itens) {
        this.todos = itens;
        this.exibidos = new ArrayList<>(itens);
    }

    // Filtra pelo nome, ignorando maiúsculas e acentos
    public void filtrar(String texto) {
        String busca = normalizar(texto);
        exibidos.clear();
        for (ProdutoCard p : todos) {
            if (busca.isEmpty() || normalizar(p.nome).contains(busca)) {
                exibidos.add(p);
            }
        }
        notifyDataSetChanged();
    }

    public int getQuantidadeExibida() {
        return exibidos.size();
    }

    private static String normalizar(String s) {
        String n = Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD);
        return n.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase(Locale.ROOT).trim();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView nome, descricao, preco, quantidade, menos, mais, adicionar, orcamento, coracao;
        View llQuantidade;

        VH(View v) {
            super(v);
            img = v.findViewById(R.id.imgProduto);
            coracao = v.findViewById(R.id.txtCoracao);
            nome = v.findViewById(R.id.txtNome);
            descricao = v.findViewById(R.id.txtDescricao);
            preco = v.findViewById(R.id.txtPreco);
            quantidade = v.findViewById(R.id.txtQuantidade);
            menos = v.findViewById(R.id.btnMenos);
            mais = v.findViewById(R.id.btnMais);
            adicionar = v.findViewById(R.id.btnAdicionar);
            orcamento = v.findViewById(R.id.btnOrcamento);
            llQuantidade = v.findViewById(R.id.llQuantidade);
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_card_produto, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ProdutoCard p = exibidos.get(position);
        Context ctx = h.itemView.getContext();

        h.img.setImageResource(p.imagem);
        h.nome.setText(p.nome);

        // ---- Coração (favoritos) ----
        h.coracao.setText(Dados.favoritos(ctx).contains(p.nome) ? "♥" : "♡");
        h.coracao.setOnClickListener(v -> {
            if (!SessaoManager.estaLogado()) {
                Toast.makeText(ctx, "Faça login para favoritar", Toast.LENGTH_SHORT).show();
                return;
            }
            Dados.alternarFavorito(ctx, p.nome);
            notifyDataSetChanged();
        });

        if (p.orcamento) {
            h.preco.setVisibility(View.GONE);
            h.llQuantidade.setVisibility(View.GONE);
            h.adicionar.setVisibility(View.GONE);
            h.descricao.setVisibility(View.VISIBLE);
            h.orcamento.setVisibility(View.VISIBLE);

            h.orcamento.setOnClickListener(v -> {
                String msg = Uri.encode("Olá! Gostaria de fazer um orçamento para festas.");
                Intent intent = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://wa.me/" + LinksExternos.WHATSAPP + "?text=" + msg));
                try {
                    ctx.startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(ctx, "Não foi possível abrir o WhatsApp", Toast.LENGTH_SHORT).show();
                }
            });
            return;
        }

        h.preco.setVisibility(View.VISIBLE);
        h.llQuantidade.setVisibility(View.VISIBLE);
        h.adicionar.setVisibility(View.VISIBLE);
        h.descricao.setVisibility(View.GONE);
        h.orcamento.setVisibility(View.GONE);

        h.preco.setText(String.format(new Locale("pt", "BR"), "R$%.2f", p.preco));
        h.quantidade.setText(String.valueOf(p.quantidade));

        h.menos.setOnClickListener(v -> {
            if (p.quantidade > 1) {
                p.quantidade--;
                h.quantidade.setText(String.valueOf(p.quantidade));
            }
        });

        h.mais.setOnClickListener(v -> {
            p.quantidade++;
            h.quantidade.setText(String.valueOf(p.quantidade));
        });

        h.adicionar.setOnClickListener(v -> {
            CarrinhoManager.adicionar(p.nome, p.preco, p.quantidade);
            Toast.makeText(ctx, "Produto adicionado!", Toast.LENGTH_SHORT).show();
            p.quantidade = 1;
            h.quantidade.setText("1");
        });
    }

    @Override
    public int getItemCount() {
        return exibidos.size();
    }
}