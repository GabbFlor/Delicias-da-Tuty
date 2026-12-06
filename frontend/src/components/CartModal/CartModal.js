"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import { useCart } from "@/context/CartContext";
import "./CartModal.css";
import "./ModalLegado.css";

function formatarBRL(n) {
  return `R$ ${Number(n || 0).toFixed(2).replace(".", ",")}`;
}

export default function CartModal() {
  const router = useRouter();
  const {
    carrinho,
    carrinhoAberto,
    fecharCarrinho,
    removerDoCarrinho,
    alterarQuantidade,
    limparCarrinho,
    totalItens,
    totalPreco,
  } = useCart();

  // Esc fecha, e a página de trás não rola enquanto o carrinho está aberto
  useEffect(() => {
    if (!carrinhoAberto) return;
    function aoApertarTecla(e) {
      if (e.key === "Escape") fecharCarrinho();
    }
    window.addEventListener("keydown", aoApertarTecla);
    const anterior = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => {
      window.removeEventListener("keydown", aoApertarTecla);
      document.body.style.overflow = anterior;
    };
  }, [carrinhoAberto]);

  if (!carrinhoAberto) return null;

  const vazio = carrinho.length === 0;
  // itens da versão antiga do site (ids numéricos) não existem no back
  const idsAntigos = carrinho.some((i) => typeof i.id !== "string");

  function finalizarCompra() {
    fecharCarrinho();
    router.push("/formlocal");
  }

  return (
    <div className="cm-fundo" onClick={fecharCarrinho}>
      <aside
        className="cm-painel"
        role="dialog"
        aria-modal="true"
        aria-label="Seu carrinho"
        onClick={(e) => e.stopPropagation()}
      >
        <header className="cm-topo">
          <div>
            <h2>Seu carrinho</h2>
            {!vazio && (
              <span className="cm-contagem">
                {totalItens} {totalItens === 1 ? "item" : "itens"}
              </span>
            )}
          </div>
          <button type="button" className="cm-fechar" onClick={fecharCarrinho} aria-label="Fechar carrinho">
            <i className="bi bi-x-lg"></i>
          </button>
        </header>

        <div className="cm-corpo">
          {vazio ? (
            <div className="cm-vazio">
              <i className="bi bi-bag-heart"></i>
              <p>Seu carrinho está vazio.</p>
              <Link href="/produtos" className="cm-btn" onClick={fecharCarrinho}>
                Ver produtos
              </Link>
            </div>
          ) : (
            <ul className="cm-lista">
              {carrinho.map((item, index) => (
                <li className="cm-item" key={`${item.id}-${index}`}>
                  <img src={item.imagem} alt="" />

                  <div className="cm-info">
                    <strong>{item.titulo}</strong>
                    <span className="cm-unitario">{item.preco}</span>

                    <div className="cm-quantidade" role="group" aria-label={`Quantidade de ${item.titulo}`}>
                      <button
                        type="button"
                        onClick={() => alterarQuantidade(index, -1)}
                        disabled={(item.quantidade || 1) <= 1}
                        aria-label="Diminuir quantidade"
                      >
                        <i className="bi bi-dash"></i>
                      </button>
                      <span>{item.quantidade || 1}</span>
                      <button type="button" onClick={() => alterarQuantidade(index, 1)} aria-label="Aumentar quantidade">
                        <i className="bi bi-plus"></i>
                      </button>
                    </div>
                  </div>

                  <div className="cm-lado">
                    <span className="cm-subtotal">
                      {formatarBRL((item.valorNumerico || 0) * (item.quantidade || 1))}
                    </span>
                    <button
                      type="button"
                      className="cm-remover"
                      onClick={() => removerDoCarrinho(index)}
                      aria-label={`Remover ${item.titulo}`}
                    >
                      <i className="bi bi-trash3"></i>
                    </button>
                  </div>
                </li>
              ))}
            </ul>
          )}

          {idsAntigos && (
            <p className="cm-aviso">
              Alguns itens são de uma versão antiga do site e não podem ser comprados. Esvazie o carrinho e adicione
              os produtos de novo.
            </p>
          )}
        </div>

        {!vazio && (
          <footer className="cm-rodape">
            <div className="cm-total">
              <span>Subtotal</span>
              <strong>{formatarBRL(totalPreco)}</strong>
            </div>
            <p className="cm-nota">O frete é calculado na próxima etapa.</p>

            <button type="button" className="cm-btn cm-cheio" onClick={finalizarCompra} disabled={idsAntigos}>
              Finalizar compra
            </button>
            <button type="button" className="cm-btn secundario cm-cheio" onClick={fecharCarrinho}>
              Continuar comprando
            </button>
            <button type="button" className="cm-limpar" onClick={limparCarrinho}>
              Esvaziar carrinho
            </button>
          </footer>
        )}
      </aside>
    </div>
  );
}