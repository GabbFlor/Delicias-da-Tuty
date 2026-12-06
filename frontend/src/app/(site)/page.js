"use client";

import { useEffect, useState } from "react";
import Carousel from "@/components/Carousel/Carousel";
import LancamentosSwiper from "@/components/LancamentosSwiper/LancamentosSwiper";
import { useCart } from "@/context/CartContext";
import { listarProdutos } from "@/lib/api";
import { produtoDaApi } from "@/lib/produtosAdapter";
import "./page.css";

const slidesCarousel = [
  { src: "/img/carrossel1.png", alt: "banner1" },
  { src: "/img/paodemelCarrosel.png", alt: "banner2" },
  { src: "/img/tortaCarrossel.png", alt: "banner3" },
  { src: "/img/tortamorangoCarrossel.png", alt: "banner4" },
  { src: "/img/bolodepoteCarrossel.png", alt: "banner5" },
];

// Os cards de "Lançamentos" são divulgação e não vêm da API (por enquanto).
const lancamentos = [
  { id: "l1", imagem: "/img/lancamentos1.png", titulo: "Morango do Amor Maracujá", preco: "R$12,00" },
  { id: "l2", imagem: "/img/lancamentos3.png", titulo: "Banoffe", preco: "R$50,00" },
  { id: "l3", imagem: "/img/lancamentos2.png", titulo: "Morango do Amor", preco: "R$12,00" },
  { id: "l4", imagem: "/img/lancamentos4.png", titulo: "Brigadeiros Personalizados", preco: "Sob Consulta" },
  { id: "l5", imagem: "/img/lancamentos5.png", titulo: "Pão de Mel", preco: "R$5,00" },
  { id: "l6", imagem: "/img/lancamentos6.png", titulo: "Bolos", preco: "Sob Consulta" },
];

// Ordem de preferência, para a vitrine mostrar tipos variados
const TIPOS_PREFERIDOS = [
  "TRUFFLE", "HONEY_BREAD", "BRIGADEIRO", "BROWNIE", "ITALIAN_STRAW",
  "CAKE", "POT_CAKE", "SWEET_PIE", "SAVORY_PIE", "EMPADA",
];

function escolherQueridinhos(produtos, qtd = 3) {
  const disponiveis = produtos.filter((p) => (p.estoque ?? 0) > 0);
  const escolhidos = [];

  for (const tipo of TIPOS_PREFERIDOS) {
    const achado = disponiveis.find((p) => p.tipo === tipo);
    if (achado) escolhidos.push(achado);
    if (escolhidos.length === qtd) return escolhidos;
  }
  for (const p of disponiveis) {
    if (escolhidos.length === qtd) break;
    if (!escolhidos.includes(p)) escolhidos.push(p);
  }
  return escolhidos;
}

export default function HomePage() {
  const { adicionarAoCarrinho } = useCart();
  const [queridinhos, setQueridinhos] = useState([]);
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    let ativo = true;
    listarProdutos({ size: 100 })
      .then((resp) => {
        if (ativo) setQueridinhos(escolherQueridinhos(resp.content.map(produtoDaApi)));
      })
      .catch(() => {
        if (ativo) setQueridinhos([]);
      })
      .finally(() => {
        if (ativo) setCarregando(false);
      });
    return () => {
      ativo = false;
    };
  }, []);

  return (
    <>
      <Carousel slides={slidesCarousel} />

      <main>
        <section className="queridinhos">
          <h3 className="titulo3">QUERIDINHOS</h3>
          <h1 className="titulo1">Que tal um docinho?</h1>

          <div className="container">
            {carregando && <p style={{ textAlign: "center", width: "100%" }}>Carregando...</p>}

            {!carregando && queridinhos.length === 0 && (
              <p style={{ textAlign: "center", width: "100%" }}>
                Nossos queridinhos estão a caminho. Veja todos os produtos no menu.
              </p>
            )}

            {queridinhos.map((produto) => (
              <div className="card" key={produto.id}>
                <img src={produto.imagem} alt={produto.titulo} />
                <h2>{produto.titulo}</h2>
                {produto.descricao && <p>{produto.descricao}</p>}
                <span className="preco">{produto.preco}</span>
                <button
                  className="btn-adicionar-carrinho"
                  onClick={() => adicionarAoCarrinho(produto)}
                  aria-label={`Adicionar ${produto.titulo} ao carrinho`}
                >
                  <i className="bi bi-cart2"></i>
                </button>
              </div>
            ))}
          </div>
        </section>

        <section className="lancamentos">
          <h3 className="titulo3">LANÇAMENTOS</h3>
          <h1 className="titulo1">Novidades deliciosas para você!</h1>

          <div className="carousel-bg">
            <LancamentosSwiper produtos={lancamentos} />
          </div>
        </section>
      </main>
    </>
  );
}