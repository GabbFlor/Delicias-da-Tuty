"use client";

import { useEffect, useMemo, useState } from "react";
import { useRouter } from "next/navigation";
import { useCart } from "@/context/CartContext";
import "./pagamento.css";

const VALOR_FRETE = 14.9;
const MESES = ["01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"];
const ANOS = Array.from({ length: 12 }, (_, i) => String(2025 + i));

function formatarBRL(n) {
  return `R$ ${Number(n || 0).toFixed(2).replace(".", ",")}`;
}

export default function PagamentoPage() {
  const router = useRouter();
  const { carrinho, totalPreco } = useCart();

  const [metodo, setMetodo] = useState("cartao");
  const [numeroCartao, setNumeroCartao] = useState("");
  const [mes, setMes] = useState("");
  const [ano, setAno] = useState("");
  const [nomeTitular, setNomeTitular] = useState("");
  const [cpf, setCpf] = useState("");
  const [cvv, setCvv] = useState("");
  const [parcelamento, setParcelamento] = useState("");

  // Carrinho já vem pronto do CartContext (equivalente ao JSON.parse(localStorage 'carrinho')
  // que o pagamento.js fazia manualmente).
  const totalGeral = useMemo(() => totalPreco + VALOR_FRETE, [totalPreco]);

  function validarCartao() {
    if (!numeroCartao || !nomeTitular || !cpf || !cvv || !mes || !ano || !parcelamento) {
      alert("Por favor, preencha todos os campos obrigatórios do cartão.");
      return false;
    }
    if (!/^\d{16}$/.test(numeroCartao.replace(/\s+/g, ""))) {
      alert("Número do cartão inválido. Deve conter 16 dígitos.");
      return false;
    }
    if (!/^\d{3}$/.test(cvv)) {
      alert("CVV inválido. Deve conter 3 dígitos.");
      return false;
    }
    if (!/^\d{11}$/.test(cpf.replace(/[^\d]/g, ""))) {
      alert("CPF inválido. Deve conter 11 dígitos numéricos.");
      return false;
    }
    return true;
  }

  function aoEnviar(e) {
    e.preventDefault();

    if (carrinho.length === 0) {
      alert("Não há itens no carrinho para finalizar a compra.");
      return;
    }

    const compraValida = metodo === "cartao" ? validarCartao() : true;
    if (!compraValida) {
      alert("Por favor, verifique os dados do pagamento.");
      return;
    }

    const entrega = JSON.parse(localStorage.getItem("dadosEntrega")) || null;

    const pedidos = JSON.parse(localStorage.getItem("pedidos")) || [];
    const pedido = {
      id: "PED" + Date.now(),
      data: new Date().toISOString(),
      status: "Pago",
      produtos: carrinho,
      entrega,
      totalItens: totalPreco,
      frete: VALOR_FRETE,
      totalGeral,
    };
    pedidos.push(pedido);
    localStorage.setItem("pedidos", JSON.stringify(pedidos));

    // Limpa carrinho e dados temporários (o CartContext escuta o localStorage só
    // no carregamento inicial, então limpamos os dois: o "carrinho" salvo e o estado).
    localStorage.removeItem("carrinho");
    localStorage.removeItem("dadosEntrega");

    alert("Pagamento confirmado! Pedido gerado.");
    router.push("/usuario");
  }

  return (
    <div className="pagamento-page">
      <h1 className="titulo">FORMAS DE PAGAMENTO</h1>

      <form id="pagamentos" onSubmit={aoEnviar}>
        <div id="resumopedido" className="pedido">
          <h3>RESUMO DO PEDIDO</h3>
          <div id="itens-resumo">
            {carrinho.length === 0 ? (
              <p>Nenhum item no carrinho.</p>
            ) : (
              carrinho.map((produto, i) => (
                <div className="item-resumo-compra" key={i}>
                  <span>
                    {produto.titulo} x{produto.quantidade || 1}
                  </span>
                  <span>{produto.preco}</span>
                </div>
              ))
            )}
          </div>
          <p>
            VALOR ITENS: <span>{formatarBRL(totalPreco)}</span>
          </p>
          <p>
            VALOR FRETE: <span>{formatarBRL(VALOR_FRETE)}</span>
          </p>
          <p>
            TOTAL GERAL: <span>{formatarBRL(totalGeral)}</span>
          </p>
        </div>

        <div className="metodo-selecao cartao-metodo">
          <input
            type="radio"
            id="cartao-credito"
            name="metodo-pagamento"
            checked={metodo === "cartao"}
            onChange={() => setMetodo("cartao")}
          />
          <label htmlFor="cartao-credito" className="label-metodo">
            CARTÃO DE CRÉDITO
          </label>
        </div>

        {metodo === "cartao" && (
          <fieldset id="fieldset-cartao">
            <legend>DADOS DO CARTÃO</legend>

            <label htmlFor="numero-cartao">NÚMERO DO CARTÃO</label>
            <input
              type="text"
              id="numero-cartao"
              placeholder="0000 0000 0000 0000"
              value={numeroCartao}
              onChange={(e) => setNumeroCartao(e.target.value)}
              required
            />

            <div className="linha-dupla">
              <div className="campo">
                <label htmlFor="mes-validade">MÊS</label>
                <select
                  id="mes-validade"
                  className="input-padrao"
                  value={mes}
                  onChange={(e) => setMes(e.target.value)}
                  required
                >
                  <option value="">Selecione</option>
                  {MESES.map((m) => (
                    <option key={m} value={m}>
                      {m}
                    </option>
                  ))}
                </select>
              </div>

              <div className="campo">
                <label htmlFor="ano-validade">ANO</label>
                <select
                  id="ano-validade"
                  className="input-padrao"
                  value={ano}
                  onChange={(e) => setAno(e.target.value)}
                  required
                >
                  <option value="">Selecione</option>
                  {ANOS.map((a) => (
                    <option key={a} value={a}>
                      {a}
                    </option>
                  ))}
                </select>
              </div>
            </div>

            <label htmlFor="nome-titular">NOME TITULAR</label>
            <input
              type="text"
              id="nome-titular"
              placeholder="Nome Titular"
              value={nomeTitular}
              onChange={(e) => setNomeTitular(e.target.value)}
              required
            />

            <div className="linha-dupla">
              <div className="campo">
                <label htmlFor="cpf">CPF</label>
                <input
                  type="text"
                  id="cpf"
                  placeholder="000.000.000-00"
                  value={cpf}
                  onChange={(e) => setCpf(e.target.value)}
                  required
                />
              </div>

              <div className="campo">
                <label htmlFor="cvv">CVV</label>
                <input
                  type="text"
                  id="cvv"
                  placeholder="000"
                  value={cvv}
                  onChange={(e) => setCvv(e.target.value)}
                  required
                />
              </div>
            </div>

            <label htmlFor="parcelamento">PARCELAMENTO</label>
            <select
              id="parcelamento"
              className="input-padrao"
              value={parcelamento}
              onChange={(e) => setParcelamento(e.target.value)}
              required
            >
              <option value="">Selecione</option>
              {Array.from({ length: 10 }, (_, i) => `${i + 1}X`).map((p) => (
                <option key={p} value={p}>
                  {p}
                </option>
              ))}
            </select>
          </fieldset>
        )}

        <div className="metodo-selecao pix-metodo">
          <input
            type="radio"
            id="pix-option"
            name="metodo-pagamento"
            checked={metodo === "pix"}
            onChange={() => setMetodo("pix")}
          />
          <label htmlFor="pix-option" className="label-metodo">
            PIX
          </label>
        </div>

        {metodo === "pix" && (
          <div id="pix-info">
            <p className="frase-pix">
              Escaneie o QR Code ou copie o código abaixo para finalizar seu pagamento via Pix.
            </p>
            <p className="frase-pix">
              Assim que o pagamento for confirmado, começamos a preparar seu pedido com muito carinho!
            </p>
            <img src="/img/qr_code.png" alt="qrcode" />
            <p id="pix-codigo">
              00020126360014BR.GOV.BCB.PIX0114+55 11 91234-567052040000530398654061234ABCD6304B13C
            </p>
          </div>
        )}

        <div id="botoes" className="botoes">
          <button type="submit" className="btn-finalizar">
            Finalizar Compra
          </button>
          <button type="button" className="btn-menu" onClick={() => router.push("/produtos")}>
            Voltar para a Página de Produtos
          </button>
        </div>
      </form>
    </div>
  );
}
