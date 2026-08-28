"use client";

import { useRouter } from "next/navigation";
import "./PedidoDetalhesModal.css";

function formatarBRL(n) {
  const num = Number(n) || 0;
  return "R$ " + num.toFixed(2).replace(".", ",");
}

export default function PedidoDetalhesModal({ pedido, onFechar }) {
  const router = useRouter();
  if (!pedido) return null;

  function irParaAvaliacoes() {
    localStorage.setItem("produtosParaAvaliar", JSON.stringify(pedido.produtos || []));
    localStorage.setItem("pedidoIdAvaliacoes", pedido.id || "");
    router.push("/avaliacoes");
  }

  return (
    <div className="modal-detalhes-pedido">
      <div className="modal-detalhes-content">
        <div className="modal-detalhes-header">
          <h2>Detalhes do Pedido</h2>
          <button className="modal-detalhes-fechar" onClick={onFechar}>
            &times;
          </button>
        </div>

        <div className="modal-detalhes-body">
          <div className="detalhes-secao">
            <h3>Informações do Pedido</h3>
            <div className="detalhes-grid">
              <div className="detalhes-item">
                <span className="detalhes-label">ID do Pedido:</span>
                <span className="detalhes-valor">{pedido.id}</span>
              </div>
              <div className="detalhes-item">
                <span className="detalhes-label">Data:</span>
                <span className="detalhes-valor">
                  {pedido.data ? new Date(pedido.data).toLocaleString("pt-BR") : ""}
                </span>
              </div>
              <div className="detalhes-item">
                <span className="detalhes-label">Status:</span>
                <span className="detalhes-valor detalhes-status">{pedido.status}</span>
              </div>
            </div>
          </div>

          <div className="detalhes-secao">
            <h3>Produtos Comprados</h3>
            <div className="detalhes-produtos-list">
              {(pedido.produtos || []).map((prod, i) => {
                const qtd = prod.quantidade || 1;
                const valorNum = prod.valorNumerico || 0;
                return (
                  <div className="detalhes-produto-item" key={i}>
                    <img src={prod.imagem} alt={prod.titulo} className="detalhes-produto-img" />
                    <div className="detalhes-produto-info">
                      <strong>{prod.titulo}</strong>
                      <div className="detalhes-produto-qtd">Quantidade: {qtd}</div>
                      <div className="detalhes-produto-preco">Unitário: {formatarBRL(valorNum)}</div>
                    </div>
                    <div className="detalhes-produto-subtotal">{formatarBRL(valorNum * qtd)}</div>
                  </div>
                );
              })}
            </div>
          </div>

          <div className="detalhes-secao">
            <h3>Endereço de Entrega</h3>
            <div className="detalhes-endereco">
              {pedido.entrega ? (
                <>
                  <div className="endereco-linha">
                    <strong>{pedido.entrega.nome}</strong>
                  </div>
                  <div className="endereco-linha">
                    {pedido.entrega.endereco}, {pedido.entrega.numero}
                  </div>
                  {pedido.entrega.complemento && (
                    <div className="endereco-linha">Complemento: {pedido.entrega.complemento}</div>
                  )}
                  <div className="endereco-linha">{pedido.entrega.bairro}</div>
                  <div className="endereco-linha">CEP: {pedido.entrega.cep}</div>
                  <div className="endereco-linha">Telefone: {pedido.entrega.telefone}</div>
                </>
              ) : (
                <p>Sem informação de entrega</p>
              )}
            </div>
          </div>

          <div className="detalhes-secao detalhes-valores">
            <div className="detalhes-linha">
              <span className="detalhes-label">Valor dos Itens:</span>
              <span className="detalhes-valor">{formatarBRL(pedido.totalItens)}</span>
            </div>
            <div className="detalhes-linha">
              <span className="detalhes-label">Frete:</span>
              <span className="detalhes-valor">{formatarBRL(pedido.frete)}</span>
            </div>
            <div className="detalhes-linha detalhes-linha-total">
              <span className="detalhes-label">Total:</span>
              <span className="detalhes-valor">{formatarBRL(pedido.totalGeral)}</span>
            </div>
          </div>
        </div>

        <div className="modal-detalhes-footer">
          <button className="btn-avaliar" onClick={irParaAvaliacoes}>
            Avaliar Produtos
          </button>
          <button className="btn-fechar" onClick={onFechar}>
            Fechar
          </button>
        </div>
      </div>
    </div>
  );
}
