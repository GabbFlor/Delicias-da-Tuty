// Dados da página de Clientes do admin.
// Tudo é calculado a partir da lista de pedidos, então os números batem com as outras telas.
import clientesJson from "./clientes-exemplo.json";
import { listarPedidos } from "./pedidos";

const DIAS_PARA_INATIVO = 30; // sem comprar há mais de 30 dias = inativo
const DIAS_PARA_NOVO = 30; // primeira compra nos últimos 30 dias = novo
const PEDIDOS_PARA_RECORRENTE = 3; // 3 ou mais compras = recorrente

export const PERFIS = {
  novo: { rotulo: "Novo" },
  ativo: { rotulo: "Ativo" },
  recorrente: { rotulo: "Recorrente" },
  inativo: { rotulo: "Inativo" },
  sem_pedidos: { rotulo: "Sem pedidos" },
};

// Quantos dias existem entre duas datas no formato "2026-09-14T10:00:00"
function diasEntre(isoInicio, isoFim) {
  const emDias = (iso) => Date.UTC(Number(iso.slice(0, 4)), Number(iso.slice(5, 7)) - 1, Number(iso.slice(8, 10)));
  return Math.round((emDias(isoFim) - emDias(isoInicio)) / 86400000);
}

// "2026-09-14T10:00:00" -> "14/09/2026"
export function formatarDia(iso) {
  return `${iso.slice(8, 10)}/${iso.slice(5, 7)}/${iso.slice(0, 4)}`;
}

// "Mariana Silva" -> "MS"
export function iniciais(nome) {
  const partes = nome.trim().split(/\s+/);
  const primeira = partes[0][0];
  const ultima = partes.length > 1 ? partes[partes.length - 1][0] : "";
  return (primeira + ultima).toUpperCase();
}

function definirPerfil(totalPedidos, primeiroPedido, ultimoPedido, hoje) {
  if (totalPedidos === 0) return "sem_pedidos";
  if (diasEntre(ultimoPedido, hoje) > DIAS_PARA_INATIVO) return "inativo";
  if (diasEntre(primeiroPedido, hoje) <= DIAS_PARA_NOVO) return "novo";
  if (totalPedidos >= PEDIDOS_PARA_RECORRENTE) return "recorrente";
  return "ativo";
}

export function listarClientes() {
  const pedidos = listarPedidos(); // do mais novo para o mais antigo
  // "Hoje" = data do pedido mais recente. Com o backend, troque pela data real de hoje.
  const hoje = pedidos.length > 0 ? pedidos[0].data : "2026-01-01T00:00:00";

  return clientesJson.map((cliente) => {
    const historico = pedidos.filter((p) => p.clienteId === cliente.id);
    // Pedidos cancelados aparecem no histórico, mas não entram nas contas
    const validos = historico.filter((p) => p.status !== "cancelado");

    const totalGasto = validos.reduce((soma, p) => soma + p.total, 0);
    const primeiroPedido = validos.length > 0 ? validos[validos.length - 1].data : null;
    const ultimoPedido = validos.length > 0 ? validos[0].data : null;

    // Produto favorito = o que o cliente mais comprou (em unidades)
    const unidadesPorProduto = {};
    validos.forEach((p) =>
      p.itens.forEach((item) => {
        unidadesPorProduto[item.produto] = (unidadesPorProduto[item.produto] || 0) + item.qtd;
      })
    );
    const favorito = Object.entries(unidadesPorProduto).sort((a, b) => b[1] - a[1])[0];

    return {
      ...cliente,
      historico,
      totalPedidos: validos.length,
      totalGasto,
      ticketMedio: validos.length > 0 ? totalGasto / validos.length : 0,
      primeiroPedido,
      ultimoPedido,
      produtoFavorito: favorito ? { nome: favorito[0], unidades: favorito[1] } : null,
      perfil: definirPerfil(validos.length, primeiroPedido, ultimoPedido, hoje),
    };
  });
}
