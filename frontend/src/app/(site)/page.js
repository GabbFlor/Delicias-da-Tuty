"use client";

import produtosData from "@/data/produtos.json";
import Carousel from "@/components/Carousel/Carousel";
import LancamentosSwiper from "@/components/LancamentosSwiper/LancamentosSwiper";
import { useCart } from "@/context/CartContext";
import "./page.css";

// Slides do banner principal (antes eram os 5 <div class="carousel-item"> fixos no HTML)
const slidesCarousel = [
  { src: "/img/carrossel1.png", alt: "banner1" },
  { src: "/img/paodemelCarrosel.png", alt: "banner2" },
  { src: "/img/tortaCarrossel.png", alt: "banner3" },
  { src: "/img/tortamorangoCarrossel.png", alt: "banner4" },
  { src: "/img/bolodepoteCarrossel.png", alt: "banner5" },
];

// "Queridinhos" mostra 3 produtos fixos na home, puxando os dados reais do produtos.json
// pelos IDs (1 = Brigadeiro, 3 = Pão de Mel, 2 = Palha Italiana), igual ao HTML original.
const idsQueridinhos = [1, 3, 2];

// Os cards de "Lançamentos" no HTML original não vinham do produtolista.json,
// eram textos fixos direto no HTML — então mantemos como uma lista local aqui.
const lancamentos = [
  { id: "l1", imagem: "/img/lancamentos1.png", titulo: "Morango do Amor Maracujá", preco: "R$12,00" },
  { id: "l2", imagem: "/img/lancamentos3.png", titulo: "Banoffe", preco: "R$50,00" },
  { id: "l3", imagem: "/img/lancamentos2.png", titulo: "Morango do Amor", preco: "R$12,00" },
  { id: "l4", imagem: "/img/lancamentos4.png", titulo: "Brigadeiros Personalizados", preco: "Sob Consulta" },
  { id: "l5", imagem: "/img/lancamentos5.png", titulo: "Pão de Mel", preco: "R$5,00" },
  { id: "l6", imagem: "/img/lancamentos6.png", titulo: "Bolos", preco: "Sob Consulta" },
];

export default function HomePage() {
  const { adicionarAoCarrinho } = useCart();
  const queridinhos = idsQueridinhos.map((id) => produtosData.lista.find((p) => p.id === id));

  return (
    <>
      <Carousel slides={slidesCarousel} />

      <main>
        <section className="queridinhos">
          <h3 className="titulo3">QUERIDINHOS</h3>
          <h1 className="titulo1">Que tal um docinho?</h1>

          <div className="container">
            {queridinhos.map((produto) => (
              <div className="card" key={produto.id}>
                <img src={produto.imagem} alt={produto.titulo} />
                <h2>{produto.titulo}</h2>
                <p>{produto.descricao}</p>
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
