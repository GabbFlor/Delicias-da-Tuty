"use client";

import { useState } from "react";
import { buscarPedido, avancarStatusPedido } from "@/lib/api";
import "./BuscaPedidoAdmin.css";

const NOMES = {
  PENDING_PAYMENT: "Aguardando pagamento",
  PREPARING: "Em produção",
  DELIVERING: "Entrega em andamento",
  FINISHED: "Pronto",
  CANCELLED: "Cancelado",
  REFUNDED: "Reembolsado",
};

function proximoStatus(status, tipo) {
  if (status === "PREPARING") return tipo === "DELIVERY" ? "DELIVERING" : "FINISHED";
  if (status === "DELIVERING") return "FINISHED";
  return null;
}

function formatarBRL(n) {
  return `R$ ${Number(n || 0).toFixed(2).replace(".", ",")}`;
}

export default function BuscaPedidoAdmin() {
  const [numero, setNumero] = useState("");
  const [pedido, setPedido] = useState(null);
  const [erro, setErro] = useState("");
  const [aviso, setAviso] = useState("");
  const [buscando, setBuscando] = useState(false);
  const [avancando, setAvancando] = useState(false);

  async function buscar(e) {
    e.preventDefault();
    setErro("");
    setAviso("");
    setPedido(null);
    const id = numero.trim();
    if (!id) return;
    setBuscando(true);
    try {
      setPedido(await buscarPedido(id));
    } catch (err) {
      if (err.status === 404) setErro("Pedido não encontrado. Confira o número.");
      else if (err.status === 401 || err.status === 403) setErro("Sem permissão. Entre como administrador.");
      else setErro(err.message || "Não foi possível buscar o pedido.");
    } finally {
      setBuscando(false);
    }
  }

  async function avancar() {
    const proximo = proximoStatus(pedido.status, pedido.deliveryType);
    if (!proximo) return;
    if (!window.confirm(`Avançar o pedido para "${NOMES[proximo]}"?`)) return;

    setErro("");
    setAviso("");
    setAvancando(true);
    try {
      await avancarStatusPedido(pedido.id);
      setPedido(await buscarPedido(pedido.id));
      setAviso(`Pedido atualizado para "${NOMES[proximo]}".`);
    } catch (err) {
      if (err.status === 409) setErro(err.message || "Esse pedido não pode avançar agora.");
      else setErro(err.message || "Não foi possível atualizar o pedido.");
    } finally {
      setAvancando(false);
    }
  }

  const proximo = pedido ? proximoStatus(pedido.status, pedido.deliveryType) : null;

  return (
    <section className="bp-caixa">
      <h2>Buscar pedido pelo número</h2>
      <p className="bp-nota">
        O cliente vê o número na tela de acompanhamento do pedido. Aqui você consulta e avança o status.
      </p>

      <form className="bp-form" onSubmit={buscar}>
        <input
          type="text"
          placeholder="Número do pedido"
          value={numero}
          onChange={(e) => setNumero(e.target.value)}
          aria-label="Número do pedido"
        />
        <button type="submit" disabled={buscando || !numero.trim()}>
          {buscando ? "Buscando..." : "Buscar"}
        </button>
      </form>

      {erro && <p className="bp-erro">{erro}</p>}
      {aviso && <p className="bp-ok">{aviso}</p>}

      {pedido && (
        <div className="bp-resultado">
          <div className="bp-linha-topo">
            <span className="bp-selo">{NOMES[pedido.status] || pedido.status}</span>
            <span>{pedido.deliveryType === "DELIVERY" ? "Entrega" : "Retirada na loja"}</span>
          </div>

          <ul className="bp-itens">
            {(pedido.items || []).map((item) => (
              <li key={item.id}>
                <span>
                  {item.requestedAmount}x {item.name}
                </span>
                <strong>{formatarBRL(Number(item.unitValueAtPurchase) * Number(item.requestedAmount))}</strong>
              </li>
            ))}
          </ul>

          {pedido.selectedAddress && (
            <p className="bp-nota">
              {pedido.selectedAddress.street}, {pedido.selectedAddress.number} - {pedido.selectedAddress.neighborhood},{" "}
              {pedido.selectedAddress.city}/{pedido.selectedAddress.state}
            </p>
          )}

          <p className="bp-total">Total: {formatarBRL(pedido.totalValue)}</p>

          {pedido.status === "PENDING_PAYMENT" && (
            <p className="bp-nota">
              Aguardando o pagamento. O status muda sozinho quando o gateway confirma.
            </p>
          )}

          {proximo && (
            <button type="button" className="bp-avancar" onClick={avancar} disabled={avancando}>
              {avancando ? "Atualizando..." : `Avançar para ${NOMES[proximo]}`}
            </button>
          )}
        </div>
      )}
    </section>
  );
}