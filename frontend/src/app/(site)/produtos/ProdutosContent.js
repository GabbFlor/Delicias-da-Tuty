"use client";

import { useMemo, useState } from "react";
import { useSearchParams } from "next/navigation";
import produtosData from "@/data/produtos.json";
import ProductCard from "@/components/ProductCard/ProductCard";
import ProductModal from "@/components/ProductModal/ProductModal";
import OrcamentoModal from "@/components/OrcamentoModal/OrcamentoModal";
import { useCart } from "@/context/CartContext";
import { useFavoritos } from "@/hooks/useFavoritos";
import "./produtos.css";

const ID_ORCAMENTO = 12;

export default function ProdutosContent() {
  const searchParams = useSearchParams();
  const { adicionarAoCarrinho } = useCart();
  const { isFavorito, toggleFavorito } = useFavoritos();

  // Lê ?q= e ?categoria= da URL (equivalente ao initFromQuery do busca_produto.js).
  // A busca por texto digitado direto nessa página é controlada aqui embaixo com useState.
  const busca = searchParams.get("q") || "";
  const categoria = searchParams.get("categoria") || "";

  const [produtoDetalhes, setProdutoDetalhes] = useState(null);
  const [produtoOrcamento, setProdutoOrcamento] = useState(null);

  const produtosFiltrados = useMemo(() => {
    const q = busca.trim().toLowerCase();
    return produtosData.lista.filter((p) => {
      if (categoria && p.categoria !== categoria) return false;
      if (!q) return true;
      return p.titulo.toLowerCase().includes(q);
    });
  }, [busca, categoria]);

  function abrirDetalhes(produto) {
    if (produto.id === ID_ORCAMENTO) {
      setProdutoOrcamento(produto);
    } else {
      setProdutoDetalhes(produto);
    }
  }

  return (
    <div className="produtos-page">
      <main>
        <h1 className="titulo1">Nossos Produtos</h1>

        <div className="container">
          {produtosFiltrados.map((produto) => (
            <ProductCard
              key={produto.id}
              produto={produto}
              isFavorito={isFavorito(produto.id)}
              onToggleFavorito={toggleFavorito}
              onAdicionarCarrinho={adicionarAoCarrinho}
              onAbrirDetalhes={abrirDetalhes}
            />
          ))}
          {produtosFiltrados.length === 0 && (
            <p className="sem-resultados">Nenhum produto encontrado para essa busca.</p>
          )}
        </div>
      </main>

      <ProductModal produto={produtoDetalhes} onFechar={() => setProdutoDetalhes(null)} />
      <OrcamentoModal produto={produtoOrcamento} onFechar={() => setProdutoOrcamento(null)} />
    </div>
  );
}
