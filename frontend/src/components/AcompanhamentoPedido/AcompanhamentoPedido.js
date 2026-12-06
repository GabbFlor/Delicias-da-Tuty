"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import CompraLayout from "@/components/CompraLayout/CompraLayout";
import { buscarPedido } from "@/lib/api";

const NOMES = {
    PENDING_PAYMENT: "Aguardando pagamento",
    PREPARING: "Em produção",
    DELIVERING: "Entrega em andamento",
    FINISHED: "Pronto",
    CANCELLED: "Cancelado",
    REFUNDED: "Reembolsado",
};
const FLUXO_RETIRADA = ["PENDING_PAYMENT", "PREPARING", "FINISHED"];
const FLUXO_ENTREGA = ["PENDING_PAYMENT", "PREPARING", "DELIVERING", "FINISHED"];
const FINAIS = ["FINISHED", "CANCELLED", "REFUNDED"];

function formatarBRL(n) {
    return `R$ ${Number(n || 0).toFixed(2).replace(".", ",")}`;
}

// mantém a lista "Pedidos" da página do usuário com o status mais recente
function atualizarHistorico(pedido) {
    try {
        const lista = JSON.parse(localStorage.getItem("pedidos")) || [];
        const novo = lista.map((p) =>
            p.id === pedido.id ? { ...p, status: NOMES[pedido.status] || pedido.status } : p
        );
        localStorage.setItem("pedidos", JSON.stringify(novo));
    } catch { }
}

export default function AcompanhamentoPedido({ titulo = "Acompanhe seu pedido", agradecimento = false }) {
    const [pedido, setPedido] = useState(null);
    const [erro, setErro] = useState("");
    const [carregando, setCarregando] = useState(true);

    useEffect(() => {
        let id = new URLSearchParams(window.location.search).get("pedido");
        try {
            id = id || localStorage.getItem("pedidoAtual");
        } catch { }

        if (!id) {
            setErro("Nenhum pedido encontrado neste navegador. Veja seus pedidos em Minha conta.");
            setCarregando(false);
            return;
        }

        let ativo = true;
        let timer;

        async function carregar() {
            try {
                const dados = await buscarPedido(id);
                if (!ativo) return;
                setPedido(dados);
                setErro("");
                atualizarHistorico(dados);
                if (!FINAIS.includes(dados.status)) timer = setTimeout(carregar, 8000);
            } catch (e) {
                if (!ativo) return;
                setErro(e.message || "Não foi possível carregar o pedido.");
                if (![401, 403, 404].includes(e.status)) timer = setTimeout(carregar, 15000);
            } finally {
                if (ativo) setCarregando(false);
            }
        }

        carregar();
        return () => {
            ativo = false;
            clearTimeout(timer);
        };
    }, []);

    const fluxo = pedido?.deliveryType === "DELIVERY" ? FLUXO_ENTREGA : FLUXO_RETIRADA;
    const posicao = pedido ? fluxo.indexOf(pedido.status) : -1;
    const encerrado = pedido && (pedido.status === "CANCELLED" || pedido.status === "REFUNDED");
    const confirmando = agradecimento && pedido?.status === "PENDING_PAYMENT";

    return (
        <CompraLayout
            etapa={2}
            titulo={
                agradecimento
                    ? confirmando
                        ? "Confirmando seu pagamento"
                        : encerrado
                            ? "Pedido encerrado"
                            : "Compra concluída!"
                    : titulo
            }
        >
            <div className="cp-grade">
                <div>
                    <section className="cp-card">
                        <h2>Status</h2>
                        {carregando && <p>Carregando pedido...</p>}
                        {erro && <p className="cp-erro">{erro}</p>}

                        {pedido && (
                            <>
                                {agradecimento && confirmando && (
                                    <p className="cp-aviso">
                                        Estamos confirmando o seu pagamento. Isso costuma levar poucos segundos, e esta página se atualiza sozinha.
                                    </p>
                                )}
                                {agradecimento && !confirmando && !encerrado && (
                                    <p className="cp-nota" style={{ marginTop: 0, marginBottom: 12 }}>
                                        Obrigada pela compra! Pagamento confirmado, já estamos preparando o seu pedido com carinho.
                                    </p>
                                )}

                                <span className="cp-selo">{NOMES[pedido.status] || pedido.status}</span>
                                <p className="cp-nota" style={{ wordBreak: "break-all" }}>
                                    Número do pedido: <strong>{pedido.id}</strong>
                                </p>

                                {encerrado ? (
                                    <p className="cp-nota">
                                        {pedido.status === "CANCELLED"
                                            ? "Este pedido foi cancelado (por exemplo, por falta de pagamento no prazo)."
                                            : "O valor deste pedido foi reembolsado."}
                                    </p>
                                ) : (
                                    <ol className="cp-fluxo">
                                        {fluxo.map((s, i) => (
                                            <li key={s} className={i < posicao ? "feita" : i === posicao ? "atual" : ""}>
                                                <span className="cp-ponto">
                                                    {i < posicao ? <i className="bi bi-check-lg"></i> : i + 1}
                                                </span>
                                                <span>{NOMES[s]}</span>
                                            </li>
                                        ))}
                                    </ol>
                                )}

                                {!agradecimento && pedido.status === "PENDING_PAYMENT" && pedido.paymentUrl && (
                                    <a className="cp-btn cheio" href={pedido.paymentUrl}>
                                        Ir para o pagamento
                                    </a>
                                )}

                                {!FINAIS.includes(pedido.status) && (
                                    <p className="cp-nota">Esta página se atualiza sozinha a cada poucos segundos.</p>
                                )}
                            </>
                        )}
                    </section>

                    <div className="cp-acoes">
                        <Link href="/usuario" className="cp-btn secundario">Meus pedidos</Link>
                        <Link href="/produtos" className="cp-btn secundario">Voltar aos produtos</Link>
                    </div>
                </div>

                {pedido && (
                    <aside className="cp-card cp-resumo">
                        <h2>Pedido</h2>
                        {(pedido.items || []).map((item) => (
                            <div className="cp-item" key={item.id}>
                                <div className="cp-item-info">
                                    <strong>{item.name}</strong>
                                    <small>Quantidade: {item.requestedAmount}</small>
                                </div>
                                <span>{formatarBRL(Number(item.unitValueAtPurchase) * Number(item.requestedAmount))}</span>
                            </div>
                        ))}
                        <div className="cp-linha">
                            <span>Frete</span>
                            <span>{pedido.deliveryType === "PICKUP" ? "Grátis" : formatarBRL(pedido.shippingValue)}</span>
                        </div>
                        <div className="cp-linha cp-total">
                            <span>Total</span>
                            <span>{formatarBRL(pedido.totalValue)}</span>
                        </div>
                    </aside>
                )}
            </div>
        </CompraLayout>
    );
}