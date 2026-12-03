"use client";

import { useState } from "react";

const ID_ORCAMENTO = 12; // "Orçamento para Festas" tem comportamento diferente dos demais

export default function ProductCard({ produto, isFavorito, onToggleFavorito, onAdicionarCarrinho, onAbrirDetalhes }) {
  const [quantidade, setQuantidade] = useState(1);
  const [adicionado, setAdicionado] = useState(false);
  const [adicionando, setAdicionando] = useState(false);
  const ehOrcamento = produto.id === ID_ORCAMENTO;

  function diminuir() {
    setQuantidade((q) => Math.max(1, q - 1));
  }

  function aumentar() {
    setQuantidade((q) => q + 1);
  }

  async function adicionar() {
    setAdicionando(true);
    // O carrinho devolve false quando dá erro (sem estoque, por exemplo) e já mostra o aviso
    const ok = await onAdicionarCarrinho(produto, quantidade);
    setAdicionando(false);
    if (ok === false) return;
    setAdicionado(true);
    setQuantidade(1);
    setTimeout(() => setAdicionado(false), 1800);
  }

  return (
    <article className="card">
      <button
        type="button"
        className={`heart ${isFavorito ? "favorito-ativo" : ""}`}
        aria-label={isFavorito ? "Remover dos favoritos" : "Adicionar aos favoritos"}
        onClick={(e) => {
          e.stopPropagation();
          onToggleFavorito(produto);
        }}
      >
        <i className={`bi ${isFavorito ? "bi-heart-fill" : "bi-heart"}`}></i>
      </button>

      <button type="button" className="card-imagem" onClick={() => onAbrirDetalhes(produto)}>
        <img src={produto.imagem} alt={produto.titulo} />
      </button>

      <div className="card-corpo">
        <h2>{produto.titulo}</h2>
        <button type="button" className="card-detalhes" onClick={() => onAbrirDetalhes(produto)}>
          Ver detalhes
        </button>
        <span className="preco">{produto.preco}</span>
      </div>

      {ehOrcamento ? (
        <button type="button" className="btn-adicionar-carrinho" onClick={() => onAbrirDetalhes(produto)}>
          Pedir orçamento
        </button>
      ) : (
        <div className="card-acoes">
          <div className="quantidade-container">
            <button type="button" className="btn-quantidade" onClick={diminuir} aria-label="Diminuir">
              <i className="bi bi-dash"></i>
            </button>
            <span className="quantidade">{quantidade}</span>
            <button type="button" className="btn-quantidade" onClick={aumentar} aria-label="Aumentar">
              <i className="bi bi-plus"></i>
            </button>
          </div>
          <button
            type="button"
            className={`btn-adicionar-carrinho ${adicionado ? "adicionado" : ""}`}
            onClick={adicionar}
            disabled={adicionando}
          >
            {adicionando ? (
              "Adicionando..."
            ) : adicionado ? (
              <>
                <i className="bi bi-check2"></i> Adicionado
              </>
            ) : (
              <>
                <i className="bi bi-bag-plus"></i> Adicionar
              </>
            )}
          </button>
        </div>
      )}
    </article>
  );
}