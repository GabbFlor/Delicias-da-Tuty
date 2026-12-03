// Funções e textos usados pela página de Pedidos do admin.
// Hoje os dados vêm de arquivos de exemplo; com o backend, a lista virá da API.
import pedidosJson from "./pedidos-exemplo.json";
import clientes from "./clientes-exemplo.json";

export const STATUS = {
  aguardando_pagamento: { rotulo: "Aguardando pagamento" },
  novo: { rotulo: "Novo" },
  em_producao: { rotulo: "Em produção" },
  pronto: { rotulo: "Pronto" },
  em_entrega: { rotulo: "Entrega em andamento" },
  entregue: { rotulo: "Entregue" },
  cancelado: { rotulo: "Cancelado" },
};

// O caminho "normal" de um pedido, do início ao fim
const FLUXO = ["aguardando_pagamento", "novo", "em_producao", "pronto", "em_entrega", "entregue"];

// Qual é a próxima etapa? (null se o pedido já terminou ou foi cancelado)
// Na retirada, o pedido pula a "Entrega em andamento", como no back.
export function proximoStatus(status, retirada = false) {
  const posicao = FLUXO.indexOf(status);
  if (posicao === -1 || posicao === FLUXO.length - 1) return null;
  const proximo = FLUXO[posicao + 1];
  return retirada && proximo === "em_entrega" ? "entregue" : proximo;
}

// Junta cada pedido com os dados do cliente e calcula os totais.
// Devolve do mais novo para o mais antigo.
export function listarPedidos() {
  return pedidosJson
    .map((pedido) => {
      const cliente = clientes.find((c) => c.id === pedido.clienteId);
      const subtotal = pedido.itens.reduce((soma, item) => soma + item.qtd * item.preco, 0);
      return { ...pedido, cliente, subtotal, total: subtotal + pedido.entrega.taxa };
    })
    .sort((a, b) => b.data.localeCompare(a.data));
}

// As datas vêm como "2026-09-26T13:56:00". Cortamos o texto em vez de usar
// new Date(), para o resultado ser igual no servidor e no navegador.
export function formatarDataCurta(iso) {
  return `${iso.slice(8, 10)}/${iso.slice(5, 7)} ${iso.slice(11, 16)}`;
}

export function formatarDataLonga(iso) {
  return `${iso.slice(8, 10)}/${iso.slice(5, 7)}/${iso.slice(0, 4)} às ${iso.slice(11, 16)}`;
}

export function diaDoPedido(iso) {
  return iso.slice(0, 10);
}