"use client";

import { useEffect, useState } from "react";

const STORAGE_KEY = "favoritos";

// Esse hook substitui as funções getFavoritos/salvarFavoritos/toggleFavorito
// que existiam soltas no favoritos.js e no produtos.js.
export function useFavoritos() {
  const [favoritos, setFavoritos] = useState([]);
  const [carregado, setCarregado] = useState(false); // <- NOVO

  useEffect(() => {
    try {
      const salvos = JSON.parse(localStorage.getItem(STORAGE_KEY)) || [];
      // descarta favoritos da versão antiga do site (ids numéricos), mantendo o card de orçamento (12)
      setFavoritos(salvos.filter((f) => typeof f.id === "string" || f.id === 12));
    } catch {
      setFavoritos([]);
    } finally {
      setCarregado(true);
    }
  }, []);

  useEffect(() => {
    // NOVO: enquanto o localStorage ainda não foi lido, não escreve nada.
    // Sem essa linha, esse efeito roda na montagem com favoritos=[] e
    // sobrescreve o que já estava salvo antes do efeito de cima "chegar".
    if (!carregado) return;
    localStorage.setItem(STORAGE_KEY, JSON.stringify(favoritos));
  }, [favoritos, carregado]);

  function isFavorito(id) {
    return favoritos.some((f) => String(f.id) === String(id));
  }

  function toggleFavorito(produto) {
    setFavoritos((atual) => {
      const jaExiste = atual.some((f) => String(f.id) === String(produto.id));
      if (jaExiste) {
        return atual.filter((f) => String(f.id) !== String(produto.id));
      }
      return [...atual, produto];
    });
  }

  return { favoritos, isFavorito, toggleFavorito, carregado };
}