"use client";

import { useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { useCart } from "@/context/CartContext";
import { useFavoritos } from "@/hooks/useFavoritos";
import { listarTodosProdutos } from "@/lib/api";
import { produtoDaApi } from "@/lib/produtosAdapter";
import "./favoritos.css";

const ID_ORCAMENTO = "12"; // "Orçamento para Festas" não existe no back

export default function FavoritosPage() {
  const { favoritos, toggleFavorito, carregado } = useFavoritos();
  const { adicionarAoCarrinho, abrirCarrinho } = useCart();

  // null = carregando, false = a API falhou (usa a cópia salva), lista = catálogo atual
  const [catalogo, setCatalogo] = useState(null);
  const [aviso, setAviso] = useState("");

  useEffect(() => {
    let ativo = true;
    listarTodosProdutos()
      .then((lista) => {
        if (ativo) setCatalogo(lista.map(produtoDaApi));
      })
      .catch(() => {
        if (ativo) setCatalogo(false);
      });
    return () => {
      ativo = false;
    };
  }, []);

  useEffect(() => {
    if (!aviso) return;
    const t = setTimeout(() => setAviso(""), 3500);
    return () => clearTimeout(t);
  }, [aviso]);

  // status: ok | esgotado | indisponivel | orcamento
  const itens = useMemo(
    () =>
      favoritos.map((f) => {
        if (String(f.id) === ID_ORCAMENTO) return { produto: f, status: "orcamento" };
        if (!Array.isArray(catalogo)) return { produto: f, status: "ok" };
        const atual = catalogo.find((p) => String(p.id) === String(f.id));
        if (!atual) return { produto: f, status: "indisponivel" };
        return { produto: atual, status: atual.estoque === 0 ? "esgotado" : "ok" };
      }),
    [favoritos, catalogo]
  );

  function adicionar(produto) {
    adicionarAoCarrinho(produto, 1);
    setAviso(`${produto.titulo} foi adicionado ao carrinho.`);
  }

  return (
    <div className="favoritos-page">
      <main>
        <h1 className="titulo1">
          Meus Favoritos{" "}
          <span className="heart">
            <i className="bi bi-heart"></i>
          </span>
        </h1>

        {aviso && (
          <p
            role="status"
            style={{
              maxWidth: 520,
              margin: "0 auto 16px",
              padding: "12px 16px",
              border: "1px solid #e9d6d7",
              borderRadius: 12,
              background: "#f9e9e9",
              color: "#5f393a",
              textAlign: "center",
            }}
          >
            {aviso}{" "}
            <button
              type="button"
              onClick={abrirCarrinho}
              style={{ border: "none", background: "none", color: "#9e5e5b", textDecoration: "underline", cursor: "pointer", font: "inherit" }}
            >
              Ver carrinho
            </button>
          </p>
        )}

        <div className="container">
          <div className="produtos-favoritos">
            {carregado && favoritos.length === 0 ? (
              <p className="sem-favoritos">
                Nenhum produto favoritado ainda.{" "}
                <Link href="/produtos" style={{ color: "#9e5e5b" }}>
                  Ver produtos
                </Link>
              </p>
            ) : (
              itens.map(({ produto, status }) => (
                <div className="produto-card" key={produto.id}>
                  <img src={produto.imagem} alt={produto.titulo} />
                  <div className="produto-info">
                    <div className="linha-superior">
                      <h3 className="produto-titulo">{produto.titulo}</h3>
                      <div className="icones-superiores">
                        <button
                          className="btn-favorito favorito-ativo"
                          title="Remover dos favoritos"
                          onClick={() => toggleFavorito(produto)}
                        >
                          <i className="bi bi-heart-fill"></i>
                        </button>
                        {status === "ok" && (
                          <button
                            className="btn-adicionar-carrinho"
                            title="Adicionar ao carrinho"
                            onClick={() => adicionar(produto)}
                          >
                            <i className="bi bi-cart2"></i>
                          </button>
                        )}
                      </div>
                    </div>

                    {status === "orcamento" ? (
                      <p className="preco">
                        <Link href="/produtos" style={{ color: "#9e5e5b" }}>
                          Pedir orçamento
                        </Link>
                      </p>
                    ) : status === "indisponivel" ? (
                      <p className="preco" style={{ color: "#8c6f70" }}>
                        Indisponível no momento
                      </p>
                    ) : status === "esgotado" ? (
                      <p className="preco" style={{ color: "#8c6f70" }}>
                        Esgotado
                      </p>
                    ) : (
                      <p className="preco">{produto.preco}</p>
                    )}
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </main>
    </div>
  );
}