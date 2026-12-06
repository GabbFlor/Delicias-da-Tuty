package com.example.projetodeliciasdatuty;

public class ProdutoCard {
    public final String nome;
    public final double preco;
    public final int imagem;
    public final boolean orcamento;
    public int quantidade = 1;

    public ProdutoCard(String nome, double preco, int imagem) {
        this(nome, preco, imagem, false);
    }

    public ProdutoCard(String nome, double preco, int imagem, boolean orcamento) {
        this.nome = nome;
        this.preco = preco;
        this.imagem = imagem;
        this.orcamento = orcamento;
    }
}