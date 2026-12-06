"use client";

import { useEffect, useState } from "react";
import StatCard from "@/components/admin/StatCard/StatCard";
import GraficoReceita from "@/components/admin/Dashboard/GraficoReceita/GraficoReceita";
import GraficoCategorias from "@/components/admin/Dashboard/GraficoCategorias/GraficoCategorias";
import GraficoTopProdutos from "@/components/admin/Dashboard/GraficoTopProdutos/GraficoTopProdutos";
import GraficoFaturamentoCategoria from "@/components/admin/Dashboard/GraficoFaturamentoCategoria/GraficoFaturamentoCategoria";
import BotaoExportarPdf from "@/components/admin/Dashboard/BotaoExportarPdf/BotaoExportarPdf";
import { formatarBRL } from "@/data/dashboard";
import { buscarDashboard } from "@/lib/api";
import { nomeDoTipo } from "@/lib/tiposProduto";

const NOMES_MES = ["jan.", "fev.", "mar.", "abr.", "mai.", "jun.", "jul.", "ago.", "set.", "out.", "nov.", "dez."];

// "2026-09-01" -> "set./26"
function rotuloMes(data) {
  const [ano, mes] = data.split("-");
  return `${NOMES_MES[Number(mes) - 1]}/${ano.slice(2)}`;
}

function mesAtual() {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;
}

export default function DashboardPage() {
  const [mes, setMes] = useState(mesAtual());
  const [meses, setMeses] = useState(5);
  const [dados, setDados] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState("");

  useEffect(() => {
    if (!mes) return;
    let ativo = true;
    setCarregando(true);
    setErro("");
    buscarDashboard({ date: `${mes}-01`, months: meses })
      .then((resp) => {
        if (ativo) setDados(resp);
      })
      .catch((e) => {
        if (!ativo) return;
        setDados(null);
        setErro(
          e.status === 403
            ? "Sem permissão para ver o dashboard. Entre como administrador."
            : e.message || "Não foi possível carregar o dashboard."
        );
      })
      .finally(() => {
        if (ativo) setCarregando(false);
      });
    return () => {
      ativo = false;
    };
  }, [mes, meses]);

  const resumo = dados?.summary;

  const topProdutos = (dados?.topSellingProducts ?? []).slice(0, 10).map((p) => ({
    nome: `${nomeDoTipo(p.type)} - ${p.name}`,
    vendidos: Number(p.amount),
  }));

  const categorias = (dados?.revenueByCategory ?? []).map((c) => ({
    categoria: nomeDoTipo(c.type),
    valor: Number(c.totalValue),
  }));

  const receitaMensal = (dados?.monthlyRevenueHistory ?? []).map((h) => ({
    mes: rotuloMes(h.date),
    receita: Number(h.totalValue),
  }));

  const semVendas = dados && topProdutos.length === 0 && categorias.length === 0;

  return (
    <>
      <div className="admin-saudacao">
        <h1 className="admin-titulo">Olá, Tuty!</h1>
        <p className="admin-subtitulo">Bem-vinda de volta ao painel da sua confeitaria.</p>
      </div>

      <h1 className="admin-titulo admin-so-impressao">Relatório do Dashboard | Delícias da Tuty</h1>

      <div style={{ display: "flex", flexWrap: "wrap", gap: 16, alignItems: "center", margin: "8px 0 20px" }}>
        <label>
          Mês:{" "}
          <input
            type="month"
            value={mes}
            onChange={(e) => e.target.value && setMes(e.target.value)}
            style={{ padding: "6px 10px", border: "1px solid #e9d6d7", borderRadius: 8 }}
          />
        </label>
        <label>
          Histórico:{" "}
          <select
            value={meses}
            onChange={(e) => setMeses(Number(e.target.value))}
            style={{ padding: "6px 10px", border: "1px solid #e9d6d7", borderRadius: 8 }}
          >
            {[3, 5, 6, 12].map((n) => (
              <option key={n} value={n}>
                {n} meses
              </option>
            ))}
          </select>
        </label>
        {carregando && <span>Carregando...</span>}
      </div>

      {erro && <p style={{ color: "#8a3b3b" }}>{erro}</p>}

      {resumo && (
        <section className="admin-cards">
          <StatCard
            icone="bi-currency-dollar"
            titulo="Receita (mês)"
            valor={formatarBRL(Number(resumo.monthlyRevenue.totalValue))}
            variacao={resumo.monthlyRevenue.growthPercentage}
          />
          <StatCard
            icone="bi-ticket-perforated"
            titulo="Pedidos (mês)"
            valor={String(resumo.monthlyOrders.amount)}
            variacao={resumo.monthlyOrders.growthPercentage}
          />
          <StatCard
            icone="bi-receipt"
            titulo="Ticket médio"
            valor={formatarBRL(Number(resumo.averageTicket.totalValue))}
            variacao={resumo.averageTicket.growthPercentage}
          />
          <StatCard
            icone="bi-people"
            titulo="Clientes (mês)"
            valor={String(resumo.monthlyCustomers.amount)}
            variacao={resumo.monthlyCustomers.growthPercentage}
          />
        </section>
      )}

      {semVendas && <p>Sem vendas no período escolhido. Tente outro mês.</p>}

      {dados && (
        <>
          <section className="admin-graficos">
            <GraficoTopProdutos dados={topProdutos} meses={meses} />
            <GraficoCategorias dados={categorias} meses={meses} />
          </section>

          <section className="admin-graficos admin-graficos-pagina2">
            <GraficoReceita dados={receitaMensal} />
            <GraficoFaturamentoCategoria dados={categorias} meses={meses} />
          </section>
        </>
      )}

      <BotaoExportarPdf />
    </>
  );
}