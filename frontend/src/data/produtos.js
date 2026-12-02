// Dados e listas usados pela página de Produtos do admin.
// Hoje os produtos vêm de um arquivo de exemplo; com o backend, virão da API.
import produtosJson from "./produtos-exemplo.json";
import pedidos from "./pedidos-exemplo.json";

export const CATEGORIAS = [
  "Trufas",
  "Pão de Mel",
  "Brownies",
  "Cookies",
  "Bombom de Morango",
  "Cone Trufado",
  "Torta P",
  "Torta M",
  "Torta G",
  "Outros",
];

export const UNIDADES = ["unidades", "porções", "kg"];

// Quantas unidades de cada produto já foram vendidas (pedidos cancelados não contam).
// Usa os mesmos pedidos do Dashboard, então os números batem.
function contarVendidos() {
  const total = {};
  pedidos
    .filter((pedido) => pedido.status !== "cancelado")
    .forEach((pedido) =>
      pedido.itens.forEach((item) => {
        total[item.produto] = (total[item.produto] || 0) + item.qtd;
      })
    );
  return total;
}

export function listarProdutos() {
  const vendidos = contarVendidos();
  return produtosJson.map((produto) => ({ ...produto, vendidos: vendidos[produto.nome] || 0 }));
}
