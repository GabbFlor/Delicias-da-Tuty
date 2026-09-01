"use client";

import { useState } from "react";

const ID_ORCAMENTO = 12; // "Orçamento para Festas" tem comportamento diferente dos demais

export default function ProductCard({ produto, isFavorito, onToggleFavorito, onAdicionarCarrinho, onAbrirDetalhes }) {
  const [quantidade, setQuantidade] = useState(1);
  const ehOrcamento = produto.id === ID_ORCAMENTO;

  function diminuir() {
    setQuantidade((q) => Math.max(1, q - 1));
  }

  function aumentar() {
    setQuantidade((q) => q + 1);
  }

  return (
    <div className="card">
      <div
        className={`heart ${isFavorito ? "favorito-ativo" : ""}`}
        onClick={(e) => {
          e.stopPropagation();
          onToggleFavorito(produto);
        }}
      >
        <i className={`bi ${isFavorito ? "bi-heart-fill" : "bi-heart"}`}></i>
      </div>

      <img
        src={produto.imagem}
        alt={produto.titulo}
        style={{ cursor: "pointer" }}
        onClick={() => onAbrirDetalhes(produto)}
      />

      <h2>{produto.titulo}</h2>
      <span className="preco">{produto.preco}</span>

      {!ehOrcamento && (
        <>
          <div className="quantidade-container">
            <button className="btn-quantidade" onClick={diminuir}>
              -
            </button>
            <span className="quantidade">{quantidade}</span>
            <button className="btn-quantidade" onClick={aumentar}>
              +
            </button>
          </div>
          <button
            className="btn-adicionar-carrinho"
            onClick={() => {
              onAdicionarCarrinho(produto, quantidade);
              alert(`${quantidade}x ${produto.titulo} adicionado(s) ao carrinho.`);
            }}
          >
            Adicionar ao Carrinho
          </button>
        </>
      )}
    </div>
  );
}
