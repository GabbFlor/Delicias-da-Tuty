"use client";

import { useEffect } from "react";
import "./ProductModal.css";

// Modal de detalhes do produto. Tem o próprio CSS (classes "pm-"),
// então não depende mais do ModalLegado.css.
export default function ProductModal({ produto, onFechar }) {
  // Fecha com a tecla Esc e trava a rolagem da página enquanto está aberto
  useEffect(() => {
    if (!produto) return;
    function aoTeclar(e) {
      if (e.key === "Escape") onFechar();
    }
    document.addEventListener("keydown", aoTeclar);
    const overflowAntes = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => {
      document.removeEventListener("keydown", aoTeclar);
      document.body.style.overflow = overflowAntes;
    };
  }, [produto, onFechar]);

  if (!produto) return null;

  return (
    <div className="pm-fundo" onClick={onFechar}>
      <div
        className="pm-caixa"
        role="dialog"
        aria-modal="true"
        aria-label={produto.titulo}
        onClick={(e) => e.stopPropagation()}
      >
        <button type="button" className="pm-fechar" onClick={onFechar} aria-label="Fechar">
          <i className="bi bi-x-lg"></i>
        </button>

        <div className="pm-imagem">
          <img src={produto.imagem} alt={produto.titulo} />
        </div>

        <div className="pm-info">
          <h2 className="pm-titulo">{produto.titulo}</h2>
          <p className="pm-descricao">{produto.descricao || "Feito artesanalmente pela Tuty, com muito carinho."}</p>
          <span className="pm-preco">{produto.preco}</span>
        </div>
      </div>
    </div>
  );
}