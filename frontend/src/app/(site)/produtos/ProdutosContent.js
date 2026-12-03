"use client";

import { useEffect, useMemo, useState } from "react";
import { useSearchParams } from "next/navigation";
import produtosData from "@/data/produtos.json";
import ProductCard from "@/components/ProductCard/ProductCard";
import ProductModal from "@/components/ProductModal/ProductModal";
import OrcamentoModal from "@/components/OrcamentoModal/OrcamentoModal";
import { useCart } from "@/context/CartContext";
import { useFavoritos } from "@/hooks/useFavoritos";
import { listarProdutos, buscarProduto } from "@/lib/api";
import { produtoDaApi } from "@/lib/produtosAdapter";
import "./produtos.css";

const ID_ORCAMENTO = 12;
// "Orçamento para Festas" não existe no back, então continua vindo do arquivo local
const cardOrcamento = produtosData.lista.find((p) => p.id === ID_ORCAMENTO);

export default function ProdutosContent() {
  const searchParams = useSearchParams();
  const { adicionarAoCarrinho } = useCart();
  const { isFavorito, toggleFavorito } = useFavoritos();

  const busca = searchParams.get("q") || "";
  const categoria = searchParams.get("categoria") || "";

  const [produtos, setProdutos] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState("");
  const [produtoDetalhes, setProdutoDetalhes] = useState(null);
  const [produtoOrcamento, setProdutoOrcamento] = useState(null);

  useEffect(() => {
    let ativo = true;
    listarProdutos({ size: 100 })
      .then((resp) => {
        if (ativo) setProdutos(resp.content.map(produtoDaApi));
      })
      .catch((e) => {
        if (ativo) setErro(e.message || "Não foi possível carregar os produtos.");
      })
      .finally(() => {
        if (ativo) setCarregando(false);
      });
    return () => {
      ativo = false;
    };
  }, []);

  const produtosFiltrados = useMemo(() => {
    const q = busca.trim().toLowerCase();
    const lista = cardOrcamento ? [...produtos, cardOrcamento] : produtos;
    return lista.filter((p) => {
      if (categoria && p.categoria !== categoria) return false;
      if (!q) return true;
      return p.titulo.toLowerCase().includes(q);
    });
  }, [produtos, busca, categoria]);

  function abrirDetalhes(produto) {
    if (produto.id === ID_ORCAMENTO) {
      setProdutoOrcamento(produto);
      return;
    }

    // Abre na hora com os dados do card...
    setProdutoDetalhes(produto);

    // ...e atualiza preço, estoque e foto com GET /v1/product/{id}.
    // Se a busca falhar, o modal continua com os dados do card.
    buscarProduto(produto.id)
      .then((dados) => {
        const atualizado = produtoDaApi(dados);
        setProdutoDetalhes((atual) =>
          atual && String(atual.id) === String(produto.id) ? atualizado : atual
        );
        setProdutos((lista) =>
          lista.map((p) => (String(p.id) === String(produto.id) ? atualizado : p))
        );
      })
      .catch(() => {});
  }

  return (
    <div className="produtos-page">
      <main>
        <h1 className="titulo1">Nossos Produtos</h1>

        <div className="container">
          {carregando && <p className="sem-resultados">Carregando produtos...</p>}
          {erro && <p className="sem-resultados">{erro}</p>}

          {!carregando &&
            produtosFiltrados.map((produto) => (
              <ProductCard
                key={produto.id}
                produto={produto}
                isFavorito={isFavorito(produto.id)}
                onToggleFavorito={toggleFavorito}
                onAdicionarCarrinho={adicionarAoCarrinho}
                onAbrirDetalhes={abrirDetalhes}
              />
            ))}

          {!carregando && !erro && produtosFiltrados.length === 0 && (
            <p className="sem-resultados">Nenhum produto encontrado para essa busca.</p>
          )}
        </div>
      </main>

      <ProductModal produto={produtoDetalhes} onFechar={() => setProdutoDetalhes(null)} />
      <OrcamentoModal produto={produtoOrcamento} onFechar={() => setProdutoOrcamento(null)} />
    </div>
  );
}