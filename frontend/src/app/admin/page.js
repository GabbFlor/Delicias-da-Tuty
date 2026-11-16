import StatCard from "@/components/admin/StatCard/StatCard";
import GraficoReceita from "@/components/admin/Dashboard/GraficoReceita/GraficoReceita";
import GraficoCategorias from "@/components/admin/Dashboard/GraficoCategorias/GraficoCategorias";
import GraficoTopProdutos from "@/components/admin/Dashboard/GraficoTopProdutos/GraficoTopProdutos";
import GraficoFaturamentoCategoria from "@/components/admin/Dashboard/GraficoFaturamentoCategoria/GraficoFaturamentoCategoria";
import BotaoExportarPdf from "@/components/admin/Dashboard/BotaoExportarPdf/BotaoExportarPdf";
import { calcularCards } from "@/data/dashboard";

export const metadata = {
  title: "Dashboard | Delícias da Tuty",
};

export default function DashboardPage() {
  const cards = calcularCards();

  return (
    <>
      <div className="admin-saudacao">
        <h1 className="admin-titulo">Olá, Tuty!</h1>
        <p className="admin-subtitulo">Bem-vinda de volta ao painel da sua confeitaria.</p>
      </div>

      <h1 className="admin-titulo admin-so-impressao">Relatório do Dashboard | Delícias da Tuty</h1>

      <section className="admin-cards">
        <StatCard icone="bi-currency-dollar" titulo="Receita (mês)" valor={cards.receita.valor} variacao={cards.receita.variacao} />
        <StatCard icone="bi-ticket-perforated" titulo="Pedidos (mês)" valor={cards.pedidos.valor} variacao={cards.pedidos.variacao} />
        <StatCard icone="bi-receipt" titulo="Ticket médio" valor={cards.ticket.valor} variacao={cards.ticket.variacao} />
        <StatCard icone="bi-people" titulo="Clientes" valor={cards.clientes.valor} variacao={cards.clientes.variacao} />
      </section>

      <section className="admin-graficos">
        <GraficoTopProdutos />
        <GraficoCategorias />
      </section>

      <section className="admin-graficos admin-graficos-pagina2">
        <GraficoReceita />
        <GraficoFaturamentoCategoria />
      </section>

      <BotaoExportarPdf />
    </>
  );
}
