"use client";

import StatusBadge from "@/components/admin/Pedidos/StatusBadge/StatusBadge";
import { PerfilBadge, ClienteAvatar } from "@/components/admin/Clientes/ClienteBadges/ClienteBadges";
import { formatarDia } from "@/data/clientes";
import { formatarDataCurta } from "@/data/pedidos";
import { formatarBRL } from "@/data/dashboard";
import "./ClienteDetalhes.css";

const PEDIDOS_NO_HISTORICO = 5;

// Painel lateral com os detalhes do cliente selecionado
export default function ClienteDetalhes({ cliente, onFechar }) {
  const ultimos = cliente.historico.slice(0, PEDIDOS_NO_HISTORICO);
  const restantes = cliente.historico.length - ultimos.length;

  // Link que abre o WhatsApp do cliente com uma mensagem pronta
  const numero = cliente.telefone.replace(/\D/g, "");
  const mensagem = encodeURIComponent(`Olá, ${cliente.nome}! Aqui é da Delícias da Tuty.`);
  const linkWhatsapp = `https://wa.me/55${numero}?text=${mensagem}`;

  return (
    <aside className="cliente-detalhes">
      <div className="cliente-topo">
        <h2>Detalhes do cliente</h2>
        <button type="button" className="cliente-fechar" onClick={onFechar} aria-label="Fechar detalhes">
          <i className="bi bi-x-lg"></i>
        </button>
      </div>

      <section className="cliente-card cliente-identidade">
        <ClienteAvatar nome={cliente.nome} grande />
        <div>
          <p className="cliente-nome">{cliente.nome}</p>
          <PerfilBadge perfil={cliente.perfil} />
        </div>
      </section>

      <section className="cliente-card">
        <h3>
          <i className="bi bi-person-lines-fill"></i> Contato
        </h3>
        <p>{cliente.telefone}</p>
        <p>{cliente.email}</p>
        <p className="cliente-secundario">
          {cliente.primeiroPedido ? `Cliente desde ${formatarDia(cliente.primeiroPedido)}` : "Ainda não fez pedidos"}
        </p>
      </section>

      <section className="cliente-card">
        <h3>
          <i className="bi bi-graph-up"></i> Resumo
        </h3>
        <div className="cliente-resumo">
          <div>
            <small>Pedidos</small>
            <strong>{cliente.totalPedidos}</strong>
          </div>
          <div>
            <small>Total gasto</small>
            <strong>{formatarBRL(cliente.totalGasto)}</strong>
          </div>
          <div>
            <small>Ticket médio</small>
            <strong>{formatarBRL(cliente.ticketMedio)}</strong>
          </div>
          <div>
            <small>Último pedido</small>
            <strong>{cliente.ultimoPedido ? formatarDia(cliente.ultimoPedido) : "-"}</strong>
          </div>
        </div>

        {cliente.produtoFavorito && (
          <p className="cliente-favorito">
            <i className="bi bi-heart"></i> Favorito: {cliente.produtoFavorito.nome} ({cliente.produtoFavorito.unidades} un.)
          </p>
        )}
      </section>

      <section className="cliente-card">
        <h3>
          <i className="bi bi-bag"></i> Histórico de pedidos
        </h3>

        {ultimos.length === 0 ? (
          <p className="cliente-secundario">Nenhum pedido ainda.</p>
        ) : (
          <ul className="cliente-historico">
            {ultimos.map((pedido) => (
              <li key={pedido.id}>
                <div>
                  <strong>#{pedido.id}</strong>
                  <small>{formatarDataCurta(pedido.data)}</small>
                </div>
                <StatusBadge status={pedido.status} />
                <span>{formatarBRL(pedido.total)}</span>
              </li>
            ))}
          </ul>
        )}

        {restantes > 0 && <p className="cliente-secundario">+ {restantes} pedidos anteriores</p>}
      </section>

      <div className="cliente-acoes">
        <a className="cliente-botao principal" href={linkWhatsapp} target="_blank" rel="noopener noreferrer">
          <i className="bi bi-chat-dots"></i> Entrar em contato
        </a>
        <a className="cliente-botao secundario" href={`mailto:${cliente.email}`}>
          <i className="bi bi-envelope"></i> Enviar e-mail
        </a>
      </div>
    </aside>
  );
}
