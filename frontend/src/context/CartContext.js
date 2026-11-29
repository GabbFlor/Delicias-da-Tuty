"use client";

import { createContext, useContext, useEffect, useState } from "react";

// Esse Context substitui o antigo carrinhoGlobal.js.
// Em vez de funções soltas (getCarrinho, setCarrinho, adicionarAoCarrinho...)
// que mexiam direto no localStorage e no DOM, agora temos um "estado global"
// do React que qualquer componente da aplicação pode ler e alterar.
const CartContext = createContext(null);

const STORAGE_KEY = "carrinho";

export function CartProvider({ children }) {
  const [carrinho, setCarrinho] = useState([]);
  const [carrinhoAberto, setCarrinhoAberto] = useState(false);
  const [carregado, setCarregado] = useState(false);

  // Carrega o carrinho salvo no localStorage assim que o app monta no navegador.
  // (precisa ser em useEffect porque localStorage só existe no client)
  useEffect(() => {
    try {
      const salvo = JSON.parse(localStorage.getItem(STORAGE_KEY)) || [];
      setCarrinho(salvo);
    } catch {
      setCarrinho([]);
    } finally {
      setCarregado(true); // adicionar
    }
  }, []);

  // Sempre que o carrinho mudar, salva de volta no localStorage.
  useEffect(() => {
    // NOVO: enquanto o localStorage ainda não foi lido, não escreve nada.
    // Sem essa linha, esse efeito roda na montagem com carrinho=[] e
    // sobrescreve o que já estava salvo antes do efeito de cima "chegar".
    if (!carregado) return;
    localStorage.setItem(STORAGE_KEY, JSON.stringify(carrinho));
  }, [carrinho, carregado]);

  function adicionarAoCarrinho(produto, quantidade = 1) {
    setCarrinho((atual) => {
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

  function limparCarrinho() {
    setCarrinho([]);
  }

  function alterarQuantidade(index, delta) {
    setCarrinho((atual) =>
      atual.map((item, i) =>
        i === index ? { ...item, quantidade: Math.max(1, (item.quantidade || 1) + delta) } : item
      )
    );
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
    totalItens,
    totalPreco,
    carrinhoAberto,
    abrirCarrinho: () => setCarrinhoAberto(true),
    fecharCarrinho: () => setCarrinhoAberto(false),
    limparCarrinho,
  };

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

// Hook customizado: em vez de importar o Context em todo componente,
// os componentes só chamam useCart() e já recebem tudo pronto.
export function useCart() {
  const context = useContext(CartContext);
  if (!context) {
    throw new Error("useCart precisa ser usado dentro de um <CartProvider>");
  }
  return context;
}
