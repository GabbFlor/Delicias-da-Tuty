"use client";

import { useRouter } from "next/navigation";
import { useCart } from "@/context/CartContext";
import "./CartModal.css";

export default function CartModal() {
  const router = useRouter();
  const { carrinho, carrinhoAberto, fecharCarrinho, removerDoCarrinho, totalPreco } = useCart();

  if (!carrinhoAberto) return null;

  function finalizarCompra() {
    if (carrinho.length === 0) {
      alert("Seu carrinho está vazio. Adicione produtos antes de finalizar a compra.");
      return;
    }
    fecharCarrinho();
    router.push("/formlocal");
  }

  return (
    <div id="modal-carrinho" className="modal">
      <div className="modal-content">
        <span className="fechar" onClick={fecharCarrinho}>
          &times;
        </span>
        <h2>Seu Carrinho</h2>
        <div id="lista-carrinho">
          {carrinho.length === 0 ? (
            <p>Seu carrinho está vazio.</p>
          ) : (
            carrinho.map((produto, index) => (
              <div className="linha-carrinho" key={`${produto.id}-${index}`}>
                <span>
                  {produto.titulo} - {produto.preco} x{produto.quantidade}
                </span>
                <button className="remover-carrinho" onClick={() => removerDoCarrinho(index)}>
                  Remover
                </button>
              </div>
            ))
          )}
        </div>
        {carrinho.length > 0 && (
          <p id="total-carrinho">Total: R$ {totalPreco.toFixed(2).replace(".", ",")}</p>
        )}
        <button className="btn-finalc" onClick={finalizarCompra}>
          Finalizar Compra
        </button>
      </div>
    </div>
  );
}
