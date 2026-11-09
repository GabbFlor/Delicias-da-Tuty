import StatCard from "@/components/admin/StatCard/StatCard";

export const metadata = {
  title: "Dashboard | Delícias da Tuty",
};

export default function DashboardPage() {
  return (
    <>
      <h1 className="admin-titulo">Olá, Tuty!</h1>
      <p className="admin-subtitulo">Bem-vinda de volta ao painel da sua confeitaria.</p>

      <section className="admin-cards">
        <StatCard icone="bi-currency-dollar" titulo="Receita (mês)" valor="R$ 11.254,00" variacao="18%" />
        <StatCard icone="bi-ticket-perforated" titulo="Pedidos (mês)" valor="110" variacao="10%" />
        <StatCard icone="bi-receipt" titulo="Ticket médio" valor="R$ 16,92" variacao="8%" />
        <StatCard icone="bi-people" titulo="Clientes" valor="50" variacao="15%" />
      </section>
    </>
  );
}