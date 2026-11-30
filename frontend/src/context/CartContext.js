"use client";

import { createContext, useContext, useEffect, useState } from "react";

// Estado global do carrinho: qualquer componente lê e altera por useCart().
const CartContext = createContext(null);

const STORAGE_KEY = "carrinho";

export function CartProvider({ children }) {
  const [carrinho, setCarrinho] = useState([]);
  const [carrinhoAberto, setCarrinhoAberto] = useState(false);
  const [carregado, setCarregado] = useState(false);

  // Lê o carrinho salvo no navegador (localStorage só existe no client)
  useEffect(() => {
    try {
      const salvo = JSON.parse(localStorage.getItem(STORAGE_KEY)) || [];
      setCarrinho(salvo);
    } catch {
      setCarrinho([]);
    } finally {
      setCarregado(true);
    }
  }, []);

  // Salva a cada mudança, mas só depois da leitura inicial
  // (senão o carrinho vazio sobrescreve o que estava salvo)
  useEffect(() => {
    if (!carregado) return;
    localStorage.setItem(STORAGE_KEY, JSON.stringify(carrinho));
  }, [carrinho, carregado]);

  function adicionarAoCarrinho(produto, quantidade = 1) {
    setCarrinho((atual) => {
      // compara como texto: funciona para ids numéricos e para os ids (UUID) do back
      const existente = atual.find((item) => String(item.id) === String(produto.id));
      if (existente) {
        return atual.map((item) =>
          String(item.id) === String(produto.id)
            ? { ...item, quantidade: (item.quantidade || 1) + quantidade }
            : item
        );
      }
      return [
        ...atual,
        {
          id: produto.id,
          titulo: produto.titulo,
          preco: produto.preco,
          valorNumerico: produto.valorNumerico,
          imagem: produto.imagem,
          quantidade,
        },
      ];
    });
  }

  function removerDoCarrinho(index) {
    setCarrinho((atual) => atual.filter((_, i) => i !== index));
  }

  function alterarQuantidade(index, delta) {
    setCarrinho((atual) =>
      atual.map((item, i) =>
        i === index ? { ...item, quantidade: Math.max(1, (item.quantidade || 1) + delta) } : item
      )
    );
  }

  function limparCarrinho() {
    setCarrinho([]);
  }

  const totalItens = carrinho.reduce((soma, item) => soma + (item.quantidade || 1), 0);
  const totalPreco = carrinho.reduce(
    (soma, item) => soma + (item.valorNumerico || 0) * (item.quantidade || 1),
    0
  );

  const value = {
    carrinho,
    adicionarAoCarrinho,
    removerDoCarrinho,
    alterarQuantidade,
    limparCarrinho,
    totalItens,
    totalPreco,
    carrinhoAberto,
    abrirCarrinho: () => setCarrinhoAberto(true),
    fecharCarrinho: () => setCarrinhoAberto(false),
  };

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

// Os componentes só chamam useCart() e recebem tudo pronto.
export function useCart() {
  const context = useContext(CartContext);
  if (!context) {
    throw new Error("useCart precisa ser usado dentro de um <CartProvider>");
  }
  return context;
}