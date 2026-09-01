"use client";

import { useState } from "react";

export default function EstrelasInput({ valorInicial = 0, onSalvar }) {
  const [selecionada, setSelecionada] = useState(valorInicial);
  const [comentario, setComentario] = useState("");

  return (
    <div className="rating-section">
      <div className="stars-input">
        {[1, 2, 3, 4, 5].map((star) => (
          <button
            key={star}
            type="button"
            className="star-btn"
            title={`Avaliar com ${star} estrela(s)`}
            onClick={() => setSelecionada(star)}
          >
            <i className={`bi ${star <= selecionada ? "bi-star-fill" : "bi-star"}`}></i>
          </button>
        ))}
      </div>
      <textarea
        className="comentario-input"
        placeholder="Deixe um comentário (opcional)"
        value={comentario}
        onChange={(e) => setComentario(e.target.value)}
      />
      <button type="button" className="btn-salvar-avaliacao" onClick={() => onSalvar(selecionada, comentario)}>
        Salvar Avaliação
      </button>
    </div>
  );
}
