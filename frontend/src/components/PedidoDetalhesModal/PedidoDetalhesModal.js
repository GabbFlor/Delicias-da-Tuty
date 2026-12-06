"use client";

import { useEffect, useState } from "react";
import { buscarPedido } from "@/lib/api";
import "./PedidoDetalhesModal.css";

// Status do back -> texto e cor na tela
const STATUS = {
  PENDING_PAYMENT: { rotulo: "Aguardando pagamento", classe: "aguardando" },
  PREPARING: { rotulo: "Em produção", classe: "producao" },
  DELIVERING: { rotulo: "Entrega em andamento", classe: "entrega" },
  FINISHED: { rotulo: "Concluído", classe: "concluido" },
  CANCELLED: { rotulo: "Cancelado", classe: "cancelado" },
  REFUNDED: { rotulo: "Estornado", classe: "cancelado" },
};

// Pedidos antigos guardados no navegador têm o status só em texto
function statusPorTexto(texto = "") {
  const entrada = Object.entries(STATUS).find(([, s]) => s.rotulo === texto);
  return entrada ? entrada[0] : "PENDING_PAYMENT";
}

function formatarBRL(n) {
  const num = Number(n) || 0;
  return "R$ " + num.toFixed(2).replace(".", ",");
}

export default function PedidoDetalhesModal({ pedido, onFechar }) {
  const [daApi, setDaApi] = useState(null);
  const [atualizando, setAtualizando] = useState(false);

  // Ao abrir, busca o status atual do pedido no back (GET /v1/order/{id})
  useEffect(() => {
    setDaApi(null);
    if (!pedido?.id) return;
    let ativo = true;
    setAtualizando(true);
    buscarPedido(pedido.id)
      .then((dados) => {
        if (!ativo) return;
        setDaApi(dados);
        // guarda o status novo para a lista de pedidos da página
        try {
          const lista = JSON.parse(localStorage.getItem("pedidos")) || [];
          const rotulo = STATUS[dados?.status]?.rotulo;
          if (rotulo) {
            localStorage.setItem(
              "pedidos",
              JSON.stringify(lista.map((p) => (p.id === pedido.id ? { ...p, status: rotulo } : p)))
            );
          }
        } catch {}
      })
      .catch(() => {})
      .finally(() => {
        if (ativo) setAtualizando(false);
      });
    return () => {
      ativo = false;
    };
  }, [pedido]);

  // Fecha com Esc e trava a rolagem da página
  useEffect(() => {
    if (!pedido) return;
    function aoTeclar(e) {
      if (e.key === "Escape") onFechar();
    }
    document.addEventListener("keydown", aoTeclar);
    const antes = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    return () => {
      document.removeEventListener("keydown", aoTeclar);
      document.body.style.overflow = antes;
    };
  }, [pedido, onFechar]);

  if (!pedido) return null;

  const codigoStatus = daApi?.status || statusPorTexto(pedido.status);
  const status = STATUS[codigoStatus] || STATUS.PENDING_PAYMENT;
  const retirada = daApi?.deliveryType === "PICKUP";
  const encerrado = codigoStatus === "CANCELLED" || codigoStatus === "REFUNDED";

  // Linha do tempo: na retirada não existe a etapa de entrega
  const etapas = ["PENDING_PAYMENT", "PREPARING", ...(retirada ? [] : ["DELIVERING"]), "FINISHED"];
  const posicao = etapas.indexOf(codigoStatus);

  const produtos = pedido.produtos || [];
  const totalItens = produtos.reduce((s, p) => s + (p.valorNumerico || 0) * (p.quantidade || 1), 0);
  const frete = Number(daApi?.shippingValue ?? pedido.frete ?? 0);
  const total = Number(daApi?.totalAmount ?? pedido.totalGeral ?? totalItens + frete);
  const paymentUrl = daApi?.paymentUrl || pedido.paymentUrl;
  const podePagar = codigoStatus === "PENDING_PAYMENT" && paymentUrl;

  const codigoCurto = String(pedido.id || "").slice(0, 8).toUpperCase();

  return (
    <div className="pd-fundo" onClick={onFechar}>
      <div
        className="pd-caixa"
        role="dialog"
        aria-modal="true"
        aria-label="Detalhes do pedido"
        onClick={(e) => e.stopPropagation()}
      >
        {/* ---------- Cabeçalho ---------- */}
        <header className="pd-topo">
          <div>
            <p className="pd-rotulo">PEDIDO</p>
            <h2 className="pd-titulo">#{codigoCurto || "—"}</h2>
            <p className="pd-data">
              {pedido.data ? new Date(pedido.data).toLocaleString("pt-BR") : ""}
            </p>
          </div>
          <button type="button" className="pd-fechar" onClick={onFechar} aria-label="Fechar">
            <i className="bi bi-x-lg"></i>
          </button>
        </header>

        <div className="pd-corpo">
          {/* ---------- Status ---------- */}
          <section className="pd-secao">
            <div className="pd-status-linha">
              <span className={`pd-status pd-status-${status.classe}`}>{status.rotulo}</span>
              {atualizando && <span className="pd-atualizando">Atualizando...</span>}
            </div>

            {!encerrado && (
              <ol className="pd-etapas">
                {etapas.map((etapa, i) => (
                  <li
                    key={etapa}
                    className={`pd-etapa ${i < posicao ? "feita" : ""} ${i === posicao ? "atual" : ""}`}
                  >
                    <span className="pd-bolinha">{i < posicao ? <i className="bi bi-check"></i> : i + 1}</span>
                    <span className="pd-etapa-nome">{STATUS[etapa].rotulo}</span>
                  </li>
                ))}
              </ol>
            )}
          </section>

          {/* ---------- Produtos ---------- */}
          <section className="pd-secao">
            <h3 className="pd-secao-titulo">Produtos</h3>
            <ul className="pd-produtos">
              {produtos.map((prod, i) => {
                const qtd = prod.quantidade || 1;
                const valor = prod.valorNumerico || 0;
                return (
                  <li className="pd-produto" key={i}>
                    <img src={prod.imagem} alt={prod.titulo} />
                    <div className="pd-produto-info">
                      <strong>{prod.titulo}</strong>
                      <span>
                        {qtd}x {formatarBRL(valor)}
                      </span>
                    </div>
                    <span className="pd-produto-total">{formatarBRL(valor * qtd)}</span>
                  </li>
                );
              })}
            </ul>
          </section>

          {/* ---------- Valores ---------- */}
          <section className="pd-resumo">
            <div className="pd-linha">
              <span>Itens</span>
              <span>{formatarBRL(totalItens)}</span>
            </div>
            <div className="pd-linha">
              <span>{retirada ? "Retirada na loja" : "Frete"}</span>
              <span>{frete > 0 ? formatarBRL(frete) : "Grátis"}</span>
            </div>
            <div className="pd-linha pd-total">
              <span>Total</span>
              <span>{formatarBRL(total)}</span>
            </div>
          </section>

          <p className="pd-id">Código completo: {pedido.id}</p>
        </div>

        {/* ---------- Ações ---------- */}
        <footer className="pd-rodape">
          <button type="button" className="pd-btn pd-btn-contorno" onClick={onFechar}>
            Fechar
          </button>
          {podePagar && (
            <a className="pd-btn" href={paymentUrl}>
              <i className="bi bi-credit-card"></i> Pagar agora
            </a>
          )}
        </footer>
      </div>
    </div>
  );
}