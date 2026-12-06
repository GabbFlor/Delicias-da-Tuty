package com.example.projetodeliciasdatuty;

import java.util.ArrayList;
import java.util.List;

/**
 * Lista única de produtos, usada na TelaProdutos e na tela de Avaliações.
 */
public class Catalogo {

    public static List<ProdutoCard> produtos() {
        List<ProdutoCard> lista = new ArrayList<>();
        lista.add(new ProdutoCard("Bolo de Pote", 12.00, R.drawable.bolodepote));            // TROCAR preço
        lista.add(new ProdutoCard("Brigadeiro Gourmet de Chocolate", 2.50, R.drawable.brigadeiro));
        lista.add(new ProdutoCard("Brownie", 8.00, R.drawable.brownie));                      // TROCAR preço
        lista.add(new ProdutoCard("Mousse de Chocolate", 40.00, R.drawable.mousse));
        lista.add(new ProdutoCard("Orçamento para Festas", 0, R.drawable.orcamento, true));
        lista.add(new ProdutoCard("Palha Italiana Artesanal", 6.00, R.drawable.palhasemfundo));
        lista.add(new ProdutoCard("Pão de Mel Gourmet", 6.00, R.drawable.paosemfundo));
        lista.add(new ProdutoCard("Quiche", 10.00, R.drawable.quiche));                       // TROCAR preço
        lista.add(new ProdutoCard("Torta de Frango", 55.00, R.drawable.tortafrango));         // TROCAR preço
        lista.add(new ProdutoCard("Torta de Limão", 60.00, R.drawable.tortalimao));
        lista.add(new ProdutoCard("Torta de Morango", 65.00, R.drawable.tortamorango));       // TROCAR preço
        lista.add(new ProdutoCard("Trufas Gourmet", 5.00, R.drawable.trufa));
        return lista;
    }

    // Nomes dos produtos que podem ser avaliados (sem o "Orçamento para Festas")
    public static List<String> nomesParaAvaliar() {
        List<String> nomes = new ArrayList<>();
        for (ProdutoCard p : produtos()) {
            if (!p.orcamento) nomes.add(p.nome);
        }
        return nomes;
    }
}