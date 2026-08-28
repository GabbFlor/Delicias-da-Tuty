"use client";

import { useCart } from "@/context/CartContext";
import { useFavoritos } from "@/hooks/useFavoritos";
import "./favoritos.css";

export default function FavoritosPage() {
  const { favoritos, toggleFavorito } = useFavoritos();
  const { adicionarAoCarrinho } = useCart();

  function aoAdicionarCarrinho(produto) {
    adicionarAoCarrinho(produto, 1);
    alert(`${produto.titulo} foi adicionado ao carrinho!`);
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

        <div className="container">
          <div className="produtos-favoritos">
            {favoritos.length === 0 ? (
              <p className="sem-favoritos">Nenhum produto favoritado ainda 😢</p>
            ) : (
              favoritos.map((produto) => (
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
                        <button
                          className="btn-adicionar-carrinho"
                          title="Adicionar ao carrinho"
                          onClick={() => aoAdicionarCarrinho(produto)}
                        >
                          <i className="bi bi-cart2"></i>
                        </button>
                      </div>
                    </div>
                    <p className="preco">{produto.preco}</p>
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
