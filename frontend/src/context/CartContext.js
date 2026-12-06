"use client";

import { createContext, useCallback, useContext, useEffect, useRef, useState } from "react";
import {
  lerSessao,
  buscarCarrinho,
  adicionarItemCarrinho,
  alterarItemCarrinho,
  removerItemCarrinho,
  esvaziarCarrinho,
} from "@/lib/api";

// Estado global do carrinho: qualquer componente lê e altera por useCart().
//
// - Logado: o carrinho fica na conta (rotas /v1/cart), e vale em qualquer aparelho.
// - Visitante: o carrinho fica no navegador (localStorage), como antes.
// - Ao entrar, os itens do visitante são somados ao carrinho da conta.
const CartContext = createContext(null);

const STORAGE_KEY = "carrinho";
const IMAGENS_KEY = "carrinhoImagens"; // foto de cada produto, para quando o back não tem imageUrl
const IMAGEM_PADRAO = "/img/logo.png";

function formatarBRL(n) {
  return `R$ ${Number(n || 0).toFixed(2).replace(".", ",")}`;
}

function lerLocal(chave, padrao) {
  try {
    return JSON.parse(localStorage.getItem(chave)) ?? padrao;
  } catch {
    return padrao;
  }
}

function salvarLocal(chave, valor) {
  try {
    localStorage.setItem(chave, JSON.stringify(valor));
  } catch {}
}

export function CartProvider({ children }) {
  const [carrinho, setCarrinho] = useState([]);
  const [carrinhoAberto, setCarrinhoAberto] = useState(false);
  const [carregado, setCarregado] = useState(false);
  const [logado, setLogado] = useState(false);
  const [avisoCarrinho, setAvisoCarrinho] = useState("");
  const imagensRef = useRef({});

  // Converte a resposta do back para o formato que as telas já usam
  const daApi = useCallback((resposta) => {
    const itens = resposta?.items || [];
    return itens.map((i) => ({
      id: i.productId,
      titulo: i.name,
      preco: formatarBRL(i.unitPrice),
      valorNumerico: Number(i.unitPrice || 0),
      imagem: i.imageUrl || imagensRef.current[i.productId] || IMAGEM_PADRAO,
      quantidade: i.quantity,
    }));
  }, []);

  function guardarImagem(produto) {
    if (!produto?.id || !produto.imagem) return;
    imagensRef.current = { ...imagensRef.current, [String(produto.id)]: produto.imagem };
    salvarLocal(IMAGENS_KEY, imagensRef.current);
  }

  // Confere a sessão NA HORA de cada ação (e não só quando a página abriu).
  // Assim, depois de sair da conta sem recarregar a página, o carrinho volta
  // a funcionar como visitante, em vez de chamar a API sem token.
  function estaNaConta() {
    const temSessao = !!lerSessao();
    if (!temSessao && logado) {
      // acabou de sair: não mostra os itens da conta para o visitante
      setLogado(false);
      setCarrinho([]);
      try {
        localStorage.removeItem(STORAGE_KEY);
      } catch {}
    }
    if (temSessao && !logado) setLogado(true);
    return temSessao;
  }

  function tratarErro(e) {
    let msg = e?.message || "Não foi possível atualizar o carrinho.";
    if (e?.status === 422) msg = "Não há estoque suficiente para essa quantidade.";
    if (e?.status === 404) msg = "Esse produto não está mais disponível.";
    if (e?.status === 401 || e?.status === 403) msg = "Sua sessão expirou. Entre novamente.";
    setAvisoCarrinho(msg);
    if (typeof window !== "undefined") window.alert(msg);
  }

  // Busca o carrinho da conta (ou do navegador, para visitantes)
  const recarregarCarrinho = useCallback(async () => {
    imagensRef.current = lerLocal(IMAGENS_KEY, {});
    const sessao = lerSessao();

    if (!sessao) {
      setLogado(false);
      setCarrinho(lerLocal(STORAGE_KEY, []));
      setCarregado(true);
      return;
    }

    setLogado(true);
    try {
      // Itens que o visitante colocou antes de entrar vão para a conta.
      // Ids numéricos são de uma versão antiga do site e são descartados.
      const local = lerLocal(STORAGE_KEY, []);
      for (const item of local) {
        if (typeof item.id !== "string") continue;
        try {
          await adicionarItemCarrinho(item.id, item.quantidade || 1);
        } catch {
          // sem estoque ou produto removido: ignora esse item
        }
      }
      try {
        localStorage.removeItem(STORAGE_KEY);
      } catch {}

      const resposta = await buscarCarrinho();
      setCarrinho(daApi(resposta));
    } catch (e) {
      setCarrinho([]);
      setAvisoCarrinho(e?.message || "Não foi possível carregar o carrinho.");
    } finally {
      setCarregado(true);
    }
  }, [daApi]);

  useEffect(() => {
    recarregarCarrinho();
  }, [recarregarCarrinho]);

  // Visitante: salva no navegador a cada mudança, depois da leitura inicial
  useEffect(() => {
    if (!carregado || logado) return;
    salvarLocal(STORAGE_KEY, carrinho);
  }, [carrinho, carregado, logado]);

  // Devolve true se o item entrou no carrinho e false se deu erro (o aviso já é mostrado aqui)
  async function adicionarAoCarrinho(produto, quantidade = 1) {
    setAvisoCarrinho("");
    guardarImagem(produto);

    if (estaNaConta()) {
      try {
        setCarrinho(daApi(await adicionarItemCarrinho(produto.id, quantidade)));
        return true;
      } catch (e) {
        tratarErro(e);
        return false;
      }
    }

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
    return true;
  }

  async function removerDoCarrinho(index) {
    setAvisoCarrinho("");
    const item = carrinho[index];
    if (!item) return;

    if (estaNaConta()) {
      try {
        setCarrinho(daApi(await removerItemCarrinho(item.id)));
      } catch (e) {
        tratarErro(e);
      }
      return;
    }
    setCarrinho((atual) => atual.filter((_, i) => i !== index));
  }

  async function alterarQuantidade(index, delta) {
    setAvisoCarrinho("");
    const item = carrinho[index];
    if (!item) return;
    const nova = Math.max(1, (item.quantidade || 1) + delta);
    if (nova === item.quantidade) return;

    if (estaNaConta()) {
      try {
        setCarrinho(daApi(await alterarItemCarrinho(item.id, nova)));
      } catch (e) {
        tratarErro(e);
      }
      return;
    }
    setCarrinho((atual) => atual.map((it, i) => (i === index ? { ...it, quantidade: nova } : it)));
  }

  async function limparCarrinho() {
    setAvisoCarrinho("");
    setCarrinho([]);
    if (estaNaConta()) {
      try {
        await esvaziarCarrinho();
      } catch {}
    }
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
    recarregarCarrinho,
    totalItens,
    totalPreco,
    carregado,
    logado,
    avisoCarrinho,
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