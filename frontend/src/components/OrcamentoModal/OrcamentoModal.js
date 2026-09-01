"use client";

import "./OrcamentoModal.css";

import { useRouter } from "next/navigation";

export default function OrcamentoModal({ produto, onFechar }) {
  const router = useRouter();
  if (!produto) return null;

  return (
    <div className="modal">
      <div className="modal-content">
        <span className="fechar" onClick={onFechar}>
          &times;
        </span>
        <img className="modal-produto-img" src={produto.imagem} alt={produto.titulo} />
        <h2>{produto.titulo}</h2>
        <p>{produto.descricao || "Aqui você pode solicitar um orçamento personalizado para sua festa!"}</p>
        <span className="preco">{produto.preco}</span>
        <button className="btn-modal" onClick={() => router.push("/formulario")}>
          Solicitar Orçamento
        </button>
      </div>
    </div>
  );
}
