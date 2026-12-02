"use client";

import { useMemo, useState } from "react";
import StatCard from "@/components/admin/StatCard/StatCard";
import StatusBadge from "@/components/admin/Pedidos/StatusBadge/StatusBadge";
import PedidoDetalhes from "@/components/admin/Pedidos/PedidoDetalhes/PedidoDetalhes";
import { listarPedidos, proximoStatus, formatarDataCurta, diaDoPedido } from "@/data/pedidos";
import { formatarBRL } from "@/data/dashboard";
import "./pedidos.css";
import BuscaPedidoAdmin from "@/components/admin/Pedidos/BuscaPedidoAdmin/BuscaPedidoAdmin";

const ABAS = [
  { chave: "todos", rotulo: "Todos" },
  { chave: "em_producao", rotulo: "Em produção" },
  { chave: "pronto", rotulo: "Prontos" },
  { chave: "entregue", rotulo: "Entregues" },
  { chave: "cancelado", rotulo: "Cancelados" },
];

// Deixa o texto em minúsculas e sem acentos, para a busca achar "joao" em "João"
function normalizar(texto) {
  return texto
    .toLowerCase()
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "");
}

export default function PedidosContent() {
  // ---------- Estados (a "memória" da página) ----------
  const [pedidos, setPedidos] = useState(() => listarPedidos());
  const [abaAtiva, setAbaAtiva] = useState("todos");
  const [busca, setBusca] = useState("");
  const [filtroAberto, setFiltroAberto] = useState(false);
  const [filtroPagamento, setFiltroPagamento] = useState("todos");
  const [filtroEntrega, setFiltroEntrega] = useState("todos");
  const [selecionadoId, setSelecionadoId] = useState(null);
  const [limite, setLimite] = useState(10);

  // ---------- Números dos cards ----------
  // "Hoje" = o dia do pedido mais recente. Com o backend, troque por a data real de hoje.
  const hoje = pedidos.length > 0 ? diaDoPedido(pedidos[0].data) : "";
  const pedidosHoje = pedidos.filter((p) => diaDoPedido(p.data) === hoje).length;
  const contar = (status) => pedidos.filter((p) => p.status === status).length;

  // ---------- Lista filtrada (aba + busca + filtros) ----------
  const pedidosFiltrados = useMemo(() => {
    const termo = normalizar(busca.trim());

    return pedidos.filter((p) => {
      if (abaAtiva !== "todos" && p.status !== abaAtiva) return false;
      if (filtroPagamento !== "todos" && p.pagamento.forma !== filtroPagamento) return false;
      if (filtroEntrega !== "todos" && p.entrega.tipo !== filtroEntrega) return false;

      if (termo) {
        const textoDoPedido = normalizar(
          [`#${p.id}`, p.cliente.nome, p.cliente.email, ...p.itens.map((i) => i.produto)].join(" ")
        );
        if (!textoDoPedido.includes(termo)) return false;
      }
      return true;
    });
  }, [pedidos, abaAtiva, busca, filtroPagamento, filtroEntrega]);

  const selecionado = pedidos.find((p) => p.id === selecionadoId) || null;
  const filtrosAtivos = (filtroPagamento !== "todos" ? 1 : 0) + (filtroEntrega !== "todos" ? 1 : 0);

  // ---------- Ações ----------
  function alternarSelecao(id) {
    // Clicar no pedido já aberto fecha o painel
    setSelecionadoId((atual) => (atual === id ? null : id));
  }

  function avancarStatus(id) {
    setPedidos((lista) =>
      lista.map((p) => {
        const proximo = proximoStatus(p.status);
        if (p.id !== id || !proximo) return p;

        // Confirmar o pagamento (ou entregar) deixa o pedido como pago
        const ficaPago = p.pagamento.pago || p.status === "aguardando_pagamento" || proximo === "entregue";
        return { ...p, status: proximo, pagamento: { ...p.pagamento, pago: ficaPago } };
      })
    );
  }

  function cancelarPedido(id) {
    setPedidos((lista) => lista.map((p) => (p.id === id ? { ...p, status: "cancelado" } : p)));
  }

  function limparFiltros() {
    setFiltroPagamento("todos");
    setFiltroEntrega("todos");
  }

  return (
    <>
      <div className="pedidos-topo">
        <h1 className="admin-titulo">Pedidos</h1>
        <p className="admin-subtitulo">Consulte um pedido pelo número ou veja a lista de demonstração:</p>
        <BuscaPedidoAdmin />
        <p className="admin-subtitulo" style={{ fontStyle: "italic" }}>
          A lista abaixo usa dados de demonstração, porque a API ainda não tem a listagem de pedidos.
        </p>

        <section className="admin-cards">
          <StatCard icone="bi-calendar-check" titulo="Pedidos hoje" valor={pedidosHoje} />
          <StatCard icone="bi-credit-card" titulo="Aguardando pagamento" valor={contar("aguardando_pagamento")} />
          <StatCard icone="bi-cup-hot" titulo="Em produção" valor={contar("em_producao")} />
          <StatCard icone="bi-gift" titulo="Prontos" valor={contar("pronto")} />
        </section>
      </div>

      <div className={`pedidos-layout ${selecionado ? "com-painel" : ""}`}>
        <div className="pedidos-principal">
          <nav className="pedidos-abas">
            {ABAS.map((aba) => (
              <button
                key={aba.chave}
                type="button"
                className={`pedidos-aba ${abaAtiva === aba.chave ? "ativa" : ""}`}
                onClick={() => setAbaAtiva(aba.chave)}
              >
                {aba.rotulo}
              </button>
            ))}
          </nav>

          <div className="pedidos-busca-linha">
            <div className="pedidos-busca">
              <i className="bi bi-search"></i>
              <input
                type="text"
                value={busca}
                onChange={(e) => setBusca(e.target.value)}
                placeholder="Buscar produto, cliente ou e-mail..."
                aria-label="Buscar pedidos"
              />
            </div>

            <div className="pedidos-filtro">
              <button type="button" className="pedidos-filtro-botao" onClick={() => setFiltroAberto((aberto) => !aberto)}>
                <i className="bi bi-funnel"></i> Filtro{filtrosAtivos > 0 ? ` (${filtrosAtivos})` : ""}
              </button>

              {filtroAberto && (
                <div className="pedidos-filtro-menu">
                  <label>
                    Pagamento
                    <select value={filtroPagamento} onChange={(e) => setFiltroPagamento(e.target.value)}>
                      <option value="todos">Todos</option>
                      <option value="PIX">PIX</option>
                      <option value="Cartão">Cartão</option>
                      <option value="Dinheiro">Dinheiro</option>
                    </select>
                  </label>
                  <label>
                    Entrega
                    <select value={filtroEntrega} onChange={(e) => setFiltroEntrega(e.target.value)}>
                      <option value="todos">Todas</option>
                      <option value="entrega">Entrega</option>
                      <option value="retirada">Retirada na loja</option>
                    </select>
                  </label>
                  <button type="button" className="pedidos-filtro-limpar" onClick={limparFiltros}>
                    Limpar filtros
                  </button>
                </div>
              )}
            </div>
          </div>

          <div className="pedidos-tabela">
            <div className="pedidos-linha pedidos-cabecalho">
              <span>Pedido</span>
              <span>Data</span>
              <span>Cliente</span>
              <span>Pagamento</span>
              <span>Status</span>
              <span>Total</span>
            </div>

            {pedidosFiltrados.length === 0 ? (
              <p className="pedidos-vazio">Nenhum pedido encontrado.</p>
            ) : (
              pedidosFiltrados.slice(0, limite).map((p) => (
                <button
                  key={p.id}
                  type="button"
                  className={`pedidos-linha pedidos-item ${p.id === selecionadoId ? "selecionado" : ""}`}
                  onClick={() => alternarSelecao(p.id)}
                >
                  <strong>#{p.id}</strong>
                  <span>{formatarDataCurta(p.data)}</span>
                  <span>{p.cliente.nome}</span>
                  <span>{p.pagamento.forma}</span>
                  <span>
                    <StatusBadge status={p.status} />
                  </span>
                  <span>{formatarBRL(p.total)}</span>
                </button>
              ))
            )}
          </div>

          {pedidosFiltrados.length > limite && (
            <button type="button" className="pedidos-ver-mais" onClick={() => setLimite((l) => l + 10)}>
              Ver mais pedidos
            </button>
          )}
        </div>

        {selecionado && (
          <PedidoDetalhes
            pedido={selecionado}
            onFechar={() => setSelecionadoId(null)}
            onAvancar={avancarStatus}
            onCancelar={cancelarPedido}
          />
        )}
      </div>
    </>
  );
}
