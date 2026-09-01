"use client";

import { useEffect, useState, useRef } from "react";
import produtosData from "@/data/produtos.json";
import EstrelasInput from "@/components/EstrelasInput/EstrelasInput";
import { useCart } from "@/context/CartContext";
import "./avaliacoes.css";

function formatarPreco(valor) {
  const num = typeof valor === "number" ? valor : Number(String(valor).replace(/[^0-9,.]/g, "").replace(",", "."));
  if (Number.isNaN(num)) return String(valor);
  return num.toLocaleString("pt-BR", { style: "currency", currency: "BRL" });
}

function renderEstrelas(nota) {
  return Array.from({ length: 5 }, (_, i) => (
    <i key={i} className={`bi ${i < nota ? "bi-star-fill" : "bi-star"}`}></i>
  ));
}

// Mesmos 3 produtos "queridinhos" da Home, usados aqui como recomendações
const idsRecomendacoes = [1, 3, 2];

export default function AvaliacoesPage() {
  const { adicionarAoCarrinho, abrirCarrinho } = useCart();
  const [produtos, setProdutos] = useState([]);
  const jaProcessado = useRef(false);

  useEffect(() => {
    if (jaProcessado.current) return;
    jaProcessado.current = true;

    const avaliacoes = JSON.parse(localStorage.getItem("avaliacoes")) || [];
    const produtosParaAvaliar = JSON.parse(localStorage.getItem("produtosParaAvaliar")) || [];

    const todos = [...avaliacoes];
    produtosParaAvaliar.forEach((produto) => {
      if (!todos.some((p) => String(p.id) === String(produto.id))) {
        todos.push(produto);
      }
    });

    setProdutos(todos);

    if (produtosParaAvaliar.length > 0) {
      localStorage.removeItem("produtosParaAvaliar");
      localStorage.removeItem("pedidoIdAvaliacoes");
    }
  }, []);

  function salvarAvaliacao(produto, nota, comentario) {
    const avaliacoes = JSON.parse(localStorage.getItem("avaliacoes")) || [];
    const indice = avaliacoes.findIndex((p) => String(p.id) === String(produto.id));

    if (indice !== -1) {
      avaliacoes[indice].avaliacao = nota;
      avaliacoes[indice].comentario = comentario;
    } else {
      avaliacoes.push({ ...produto, avaliacao: nota, comentario, dataAvaliacao: new Date().toISOString() });
    }

    localStorage.setItem("avaliacoes", JSON.stringify(avaliacoes));
    alert("Avaliação salva com sucesso! ⭐");
    setProdutos(avaliacoes);
  }

  function removerAvaliacao(id) {
    const avaliacoes = JSON.parse(localStorage.getItem("avaliacoes")) || [];
    const novas = avaliacoes.filter((p) => String(p.id) !== String(id));
    localStorage.setItem("avaliacoes", JSON.stringify(novas));
    setProdutos(novas);
  }

  const recomendacoes = idsRecomendacoes.map((id) => produtosData.lista.find((p) => p.id === id));

  return (
    <div className="avaliacoes-page">
      <main>
        <h1 className="titulo1">
          Minhas Avaliações{" "}
          <span className="heart">
            <i className="bi bi-clipboard-heart"></i>
          </span>
        </h1>

        <div className="container">
          <div className="produtos-avaliados">
            {produtos.length === 0 ? (
              <p className="sem-avaliacoes">Nenhum produto para avaliar 😢</p>
            ) : (
              produtos.map((produto) => (
                <div className="produto-card" key={produto.id}>
                  <img src={produto.imagem} alt={produto.titulo} />
                  <div className="produto-info">
                    <div className="linha-superior">
                      <h3 className="produto-titulo">{produto.titulo}</h3>
                      <div className="icones-superiores">
                        <button
                          className="btn-remover-avaliacao"
                          title="Remover avaliação"
                          onClick={() => removerAvaliacao(produto.id)}
                        >
                          <i className="bi bi-trash"></i>
                        </button>
                        <button className="btn-adicionar-carrinho" title="Adicionar ao carrinho" onClick={abrirCarrinho}>
                          <i className="bi bi-cart2"></i>
                        </button>
                      </div>
                    </div>
                    <div className="estrelas">{renderEstrelas(produto.avaliacao || 0)}</div>
                    <p className="preco">{formatarPreco(produto.preco)}</p>
                    <EstrelasInput
                      valorInicial={produto.avaliacao || 0}
                      onSalvar={(nota, comentario) => salvarAvaliacao(produto, nota, comentario)}
                    />
                  </div>
                </div>
              ))
            )}
          </div>
        </div>

        <section className="recomendacoes">
          <h3 className="titulo3">RECOMENDAÇÕES</h3>
          <h1 className="titulo1">Você Também Pode Gostar</h1>

          <div className="container">
            {recomendacoes.map((produto) => (
              <div className="card" key={produto.id}>
                <img src={produto.imagem} alt={produto.titulo} />
                <h2>{produto.titulo}</h2>
                <p>{produto.descricao}</p>
                <span className="preco">{produto.preco}</span>
                <button className="btn-comprar" onClick={() => adicionarAoCarrinho(produto)}>
                  <i className="bi bi-cart2"></i>
                </button>
              </div>
            ))}
          </div>
        </section>
      </main>
    </div>
  );
}
