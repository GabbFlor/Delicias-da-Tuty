package com.example.projetodeliciasdatuty;

import java.util.ArrayList;
import java.util.List;

public class CarrinhoManager {

    private static final List<Produto> produtos = new ArrayList<>();

    public static void adicionar(String nome, double preco) {
        for (Produto p : produtos) {
            if (p.getNome().equals(nome)) {
                p.setQuantidade(p.getQuantidade() + 1);
                return;
            }
        }
        produtos.add(new Produto(nome, preco, 1));
    }

    public static List<Produto> getProdutos() {
        return produtos;
    }

    public static void remover(int posicao) {
        if (posicao >= 0 && posicao < produtos.size()) {
            produtos.remove(posicao);
        }
    }
    public static double getTotal() {
        double total = 0;
        for (Produto p : produtos) {
            total += p.getPreco() * p.getQuantidade();
        }
        return total;
    }
    public static void limpar() {
        produtos.clear();
    }
    public static void adicionar(String nome, double preco, int quantidade) {
        for (Produto p : produtos) {
            if (p.getNome().equals(nome)) {
                p.setQuantidade(p.getQuantidade() + quantidade);
                return;
            }
        }
        produtos.add(new Produto(nome, preco, quantidade));
    }
}