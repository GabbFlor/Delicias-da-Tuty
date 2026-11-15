"use client";

import StatusBadge from "@/components/admin/Pedidos/StatusBadge/StatusBadge";
import { STATUS, proximoStatus, formatarDataLonga } from "@/data/pedidos";
import { formatarBRL } from "@/data/dashboard";
import "./PedidoDetalhes.css";

// Painel lateral com os detalhes do pedido selecionado
export default function PedidoDetalhes({ pedido, onFechar, onAvancar, onCancelar }) {
  const { cliente, itens, entrega, pagamento } = pedido;

  const proximo = proximoStatus(pedido.status);
  const encerrado = pedido.status === "entregue" || pedido.status === "cancelado";

  let textoBotaoAvancar = null;
  if (pedido.status === "aguardando_pagamento") {
    textoBotaoAvancar = "Confirmar pagamento";
  } else if (proximo) {
    textoBotaoAvancar = `Avançar para ${STATUS[proximo].rotulo.toLowerCase()}`;
  }

  // Link que abre o WhatsApp do cliente com uma mensagem pronta
  const numero = cliente.telefone.replace(/\D/g, "");
  const mensagem = encodeURIComponent(
    `Olá, ${cliente.nome}! Aqui é da Delícias da Tuty, sobre o seu pedido #${pedido.id}.`
  );
  const linkWhatsapp = `https://wa.me/55${numero}?text=${mensagem}`;

  function cancelar() {
    if (window.confirm(`Cancelar o pedido #${pedido.id}?`)) {
      onCancelar(pedido.id);
    }
  }

  return (
    <aside className="pedido-detalhes">
      <div className="pedido-topo">
        <h2>Pedido #{pedido.id}</h2>
        <button type="button" className="pedido-fechar" onClick={onFechar} aria-label="Fechar detalhes">
          <i className="bi bi-x-lg"></i>
        </button>
      </div>

      <section className="pedido-card">
        <h3>
          <i className="bi bi-person"></i> Informações do cliente
        </h3>
        <p className="pedido-nome">{cliente.nome}</p>
        <p>{cliente.telefone}</p>
        <p>{cliente.email}</p>
        <hr className="pedido-divisor" />
        <p>Data do pedido: {formatarDataLonga(pedido.data)}</p>
        <p>Entrega/Retirada: {entrega.tipo === "entrega" ? "Entrega" : "Retirada na loja"}</p>
        <p>
          Pagamento: {pagamento.forma}{" "}
          {pagamento.pago ? (
            <span className="admin-badge admin-badge-pago">Pago</span>
          ) : (
            <span className="admin-badge admin-badge-pendente">Pendente</span>
          )}
        </p>
      </section>

      <section className="pedido-card">
        <h3>Itens do pedido ({itens.length})</h3>
        <ul className="pedido-itens">
          {itens.map((item, i) => (
            <li key={`${item.produto}-${i}`}>
              <div>
                <span>{item.produto}</span>
                <small>Qtd: {item.qtd}</small>
              </div>
              <strong>{formatarBRL(item.qtd * item.preco)}</strong>
            </li>
          ))}
        </ul>

        <div className="pedido-totais">
          <div className="pedido-total-linha">
            <span>Subtotal</span>
            <strong>{formatarBRL(pedido.subtotal)}</strong>
          </div>
          <div className="pedido-total-linha">
            <span>Taxa de entrega</span>
            <strong>{formatarBRL(entrega.taxa)}</strong>
          </div>
          <div className="pedido-total-linha final">
            <span>Total</span>
            <strong>{formatarBRL(pedido.total)}</strong>
          </div>
        </div>
      </section>

      <section className="pedido-card">
        <h3>Status do pedido</h3>
        <StatusBadge status={pedido.status} />

        <div className="pedido-acoes">
          {textoBotaoAvancar && (
            <button type="button" className="pedido-botao principal" onClick={() => onAvancar(pedido.id)}>
              {textoBotaoAvancar} <i className="bi bi-arrow-right"></i>
            </button>
          )}
          <button type="button" className="pedido-botao secundario" onClick={() => window.print()}>
            <i className="bi bi-printer"></i> Imprimir pedido
          </button>
          <a className="pedido-botao secundario" href={linkWhatsapp} target="_blank" rel="noopener noreferrer">
            <i className="bi bi-chat-dots"></i> Entrar em contato
          </a>
          {!encerrado && (
            <button type="button" className="pedido-botao perigo" onClick={cancelar}>
              <i className="bi bi-x-circle"></i> Cancelar pedido
            </button>
          )}
        </div>
      </section>
    </aside>
  );
}
