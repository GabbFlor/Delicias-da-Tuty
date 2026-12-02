// ÚNICA fonte de dados do Dashboard: cards E gráficos são calculados a partir
// da lista de pedidos. Assim os números sempre batem entre si.
//
// Hoje a lista vem de um arquivo de exemplo. Quando o backend estiver pronto,
// é só trocar esta importação pela lista de pedidos que vier da API.
import todosOsPedidos from "./pedidos-exemplo.json";

// Pedidos cancelados não entram nas contas do dashboard.
const pedidos = todosOsPedidos.filter((p) => p.status !== "cancelado");

const NOMES_MES = ["jan.", "fev.", "mar.", "abr.", "mai.", "jun.", "jul.", "ago.", "set.", "out.", "nov.", "dez."];

export function formatarBRL(valor) {
  return "R$ " + valor.toLocaleString("pt-BR", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

// Valor total de um pedido = soma de (quantidade x preço) de cada item
function totalDoPedido(pedido) {
  return pedido.itens.reduce((soma, item) => soma + item.qtd * item.preco, 0);
}

// "2026-09-14" -> "2026-09"
function mesDoPedido(pedido) {
  return pedido.data.slice(0, 7);
}

// ---------- Receita, pedidos e clientes mês a mês (gráfico de linha + cards) ----------
function calcularReceitaMensal() {
  const meses = [...new Set(pedidos.map(mesDoPedido))].sort();
  const clientesJaVistos = new Set();

  return meses.map((mes) => {
    const pedidosDoMes = pedidos.filter((p) => mesDoPedido(p) === mes);
    pedidosDoMes.forEach((p) => clientesJaVistos.add(p.clienteId));

    return {
      mes: NOMES_MES[Number(mes.slice(5)) - 1],
      receita: pedidosDoMes.reduce((soma, p) => soma + totalDoPedido(p), 0),
      pedidos: pedidosDoMes.length,
      clientes: clientesJaVistos.size, // clientes acumulados até aquele mês
    };
  });
}

// Soma um valor por "chave" (categoria ou produto) percorrendo todos os itens vendidos
function somarPorItem(chave, valorDoItem) {
  const totais = {};
  pedidos.forEach((p) =>
    p.itens.forEach((item) => {
      totais[item[chave]] = (totais[item[chave]] || 0) + valorDoItem(item);
    })
  );
  return Object.entries(totais);
}

export const receitaMensal = calcularReceitaMensal();

export const faturamentoPorCategoria = somarPorItem("categoria", (i) => i.qtd * i.preco).map(
  ([categoria, valor]) => ({ categoria, valor })
);

export const vendasPorProduto = somarPorItem("produto", (i) => i.qtd).map(([nome, vendidos]) => ({
  nome,
  vendidos,
}));

// Quanto cresceu (em %) do mês anterior para o atual. Sem mês anterior: não mostra.
function variacao(atual, anterior) {
  if (!anterior) return null;
  return Math.round(((atual - anterior) / anterior) * 100) + "%";
}

// Os 4 cards. "Mês atual" = o último mês que tem pedidos na lista.
export function calcularCards() {
  const atual = receitaMensal[receitaMensal.length - 1];
  const anterior = receitaMensal[receitaMensal.length - 2];

  const ticketAtual = atual.receita / atual.pedidos;
  const ticketAnterior = anterior ? anterior.receita / anterior.pedidos : 0;

  return {
    receita: { valor: formatarBRL(atual.receita), variacao: variacao(atual.receita, anterior?.receita) },
    pedidos: { valor: String(atual.pedidos), variacao: variacao(atual.pedidos, anterior?.pedidos) },
    ticket: { valor: formatarBRL(ticketAtual), variacao: variacao(ticketAtual, ticketAnterior) },
    clientes: { valor: String(atual.clientes), variacao: variacao(atual.clientes, anterior?.clientes) },
  };
}
