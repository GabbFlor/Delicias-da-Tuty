"use client";

import { useMemo, useState } from "react";
import StatCard from "@/components/admin/StatCard/StatCard";
import ClienteDetalhes from "@/components/admin/Clientes/ClienteDetalhes/ClienteDetalhes";
import { PerfilBadge, ClienteAvatar } from "@/components/admin/Clientes/ClienteBadges/ClienteBadges";
import { listarClientes, formatarDia } from "@/data/clientes";
import { formatarBRL } from "@/data/dashboard";
import "./clientes.css";

const ABAS = [
  { chave: "todos", rotulo: "Todos" },
  { chave: "novo", rotulo: "Novos" },
  { chave: "ativo", rotulo: "Ativos" },
  { chave: "recorrente", rotulo: "Recorrentes" },
  { chave: "inativo", rotulo: "Inativos" },
];

// Cada opção de ordenação é uma função que compara dois clientes (a e b).
// Número negativo = "a" vem antes. Quem nunca comprou (data vazia) vai para o fim.
const ORDENACOES = {
  recentes: {
    rotulo: "Mais recentes",
    comparar: (a, b) => (b.ultimoPedido || "").localeCompare(a.ultimoPedido || ""),
  },
  gasto: { rotulo: "Maior gasto", comparar: (a, b) => b.totalGasto - a.totalGasto },
  pedidos: { rotulo: "Mais pedidos", comparar: (a, b) => b.totalPedidos - a.totalPedidos },
  nome: { rotulo: "Nome (A-Z)", comparar: (a, b) => a.nome.localeCompare(b.nome, "pt-BR") },
};

// Deixa o texto em minúsculas e sem acentos, para a busca achar "joao" em "João"
function normalizar(texto) {
  return texto
    .toLowerCase()
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "");
}

export default function ClientesContent() {
  // ---------- Estados ----------
  const [clientes] = useState(() => listarClientes());
  const [abaAtiva, setAbaAtiva] = useState("todos");
  const [busca, setBusca] = useState("");
  const [ordem, setOrdem] = useState("recentes");
  const [selecionadoId, setSelecionadoId] = useState(null);
  const [limite, setLimite] = useState(10);

  // ---------- Cards ----------
  const contar = (perfil) => clientes.filter((c) => c.perfil === perfil).length;

  // ---------- Lista final: filtra pela aba e pela busca, depois ordena ----------
  const clientesVisiveis = useMemo(() => {
    const termo = normalizar(busca.trim());

    return clientes
      .filter((c) => {
        if (abaAtiva !== "todos" && c.perfil !== abaAtiva) return false;
        if (termo && !normalizar(`${c.nome} ${c.email} ${c.telefone}`).includes(termo)) return false;
        return true;
      })
      .sort(ORDENACOES[ordem].comparar);
  }, [clientes, abaAtiva, busca, ordem]);

  const selecionado = clientes.find((c) => c.id === selecionadoId) || null;

  function alternarSelecao(id) {
    // Clicar no cliente já aberto fecha o painel
    setSelecionadoId((atual) => (atual === id ? null : id));
  }

  return (
    <>
      <h1 className="admin-titulo">Clientes</h1>
      <p className="admin-subtitulo">Acompanhe quem compra com você:</p>
      <p className="admin-aviso-demo">
        <i className="bi bi-info-circle"></i> Dados de demonstração: a lista de clientes ainda não vem da API
        (rota prevista como trabalho futuro).
      </p>

      <section className="admin-cards">
        <StatCard icone="bi-people" titulo="Total de clientes" valor={clientes.length} />
        <StatCard icone="bi-person-plus" titulo="Novos (30 dias)" valor={contar("novo")} />
        <StatCard icone="bi-arrow-repeat" titulo="Recorrentes" valor={contar("recorrente")} />
        <StatCard icone="bi-person-dash" titulo="Inativos" valor={contar("inativo")} />
      </section>

      <div className={`clientes-layout ${selecionado ? "com-painel" : ""}`}>
        <div className="clientes-principal">
          <nav className="clientes-abas">
            {ABAS.map((aba) => (
              <button
                key={aba.chave}
                type="button"
                className={`clientes-aba ${abaAtiva === aba.chave ? "ativa" : ""}`}
                onClick={() => setAbaAtiva(aba.chave)}
              >
                {aba.rotulo}
              </button>
            ))}
          </nav>

          <div className="clientes-barra">
            <div className="clientes-busca">
              <i className="bi bi-search"></i>
              <input
                type="text"
                value={busca}
                onChange={(e) => setBusca(e.target.value)}
                placeholder="Buscar cliente, e-mail ou telefone..."
                aria-label="Buscar clientes"
              />
            </div>

            <label className="clientes-ordenar">
              <i className="bi bi-sort-down"></i>
              <select value={ordem} onChange={(e) => setOrdem(e.target.value)} aria-label="Ordenar clientes">
                {Object.entries(ORDENACOES).map(([chave, opcao]) => (
                  <option key={chave} value={chave}>
                    {opcao.rotulo}
                  </option>
                ))}
              </select>
            </label>
          </div>

          <div className="clientes-tabela">
            <div className="clientes-linha clientes-cabecalho">
              <span>Cliente</span>
              <span>Telefone</span>
              <span>Pedidos</span>
              <span>Total gasto</span>
              <span>Último pedido</span>
              <span>Perfil</span>
            </div>

            {clientesVisiveis.length === 0 ? (
              <p className="clientes-vazio">Nenhum cliente encontrado.</p>
            ) : (
              clientesVisiveis.slice(0, limite).map((c) => (
                <button
                  key={c.id}
                  type="button"
                  className={`clientes-linha clientes-item ${c.id === selecionadoId ? "selecionado" : ""}`}
                  onClick={() => alternarSelecao(c.id)}
                >
                  <span className="clientes-nome">
                    <ClienteAvatar nome={c.nome} />
                    <strong>{c.nome}</strong>
                  </span>
                  <span>{c.telefone}</span>
                  <span>{c.totalPedidos}</span>
                  <span>{formatarBRL(c.totalGasto)}</span>
                  <span>{c.ultimoPedido ? formatarDia(c.ultimoPedido) : "-"}</span>
                  <span>
                    <PerfilBadge perfil={c.perfil} />
                  </span>
                </button>
              ))
            )}
          </div>

          {clientesVisiveis.length > limite && (
            <button type="button" className="clientes-ver-mais" onClick={() => setLimite((l) => l + 10)}>
              Ver mais clientes
            </button>
          )}
        </div>

        {selecionado && <ClienteDetalhes cliente={selecionado} onFechar={() => setSelecionadoId(null)} />}
      </div>
    </>
  );
}