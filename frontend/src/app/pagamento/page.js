"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import RotaProtegida from "@/components/RotaProtegida/RotaProtegida";
import CompraLayout from "@/components/CompraLayout/CompraLayout";
import { useCart } from "@/context/CartContext";
import { buscarEndereco, calcularFrete, criarPedido } from "@/lib/api";

function formatarBRL(n) {
  return `R$ ${Number(n || 0).toFixed(2).replace(".", ",")}`;
}

function Conteudo() {
  const router = useRouter();
  const { carrinho, totalPreco, limparCarrinho } = useCart();

  const [entrega, setEntrega] = useState(null);
  const [endereco, setEndereco] = useState(null);
  const [frete, setFrete] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);
  const [concluido, setConcluido] = useState(false);

  useEffect(() => {
    let dados = null;
    try {
      dados = JSON.parse(localStorage.getItem("dadosEntrega"));
    } catch { }
    if (!dados) {
      let atual = null;
      try {
        atual = localStorage.getItem("pedidoAtual");
      } catch { }
      router.replace(atual ? "/checkout" : "/formlocal");
      return;
    }
    setEntrega(dados);

    if (dados.deliveryType !== "DELIVERY") {
      setCarregando(false);
      return;
    }

    // O endereço é só para exibir; se ele falhar, o pedido ainda pode seguir.
    // Sem frete, porém, não dá para pagar.
    Promise.allSettled([buscarEndereco(dados.addressId), calcularFrete(dados.addressId)])
      .then(([rEndereco, rFrete]) => {
        if (rEndereco.status === "fulfilled") setEndereco(rEndereco.value || null);
        if (rFrete.status === "fulfilled") {
          setFrete(rFrete.value);
        } else {
          setErro(rFrete.reason?.message || "Não foi possível calcular o frete.");
        }
      })
      .finally(() => setCarregando(false));
  }, [router]);

  // Carrinhos antigos (de antes da integração) têm ids numéricos, que o back não reconhece
  const idsAntigos = carrinho.some((i) => typeof i.id !== "string");

  const valorFrete = entrega?.deliveryType === "DELIVERY" ? Number(frete?.deliveryFee || 0) : 0;
  const total = totalPreco + valorFrete;
  const freteIndisponivel = entrega?.deliveryType === "DELIVERY" && !frete;

  async function pagar() {
    setErro("");
    setEnviando(true);
    try {
      const pedido = await criarPedido({
        itens: carrinho,
        deliveryType: entrega.deliveryType,
        addressId: entrega.addressId,
      });

      // guarda um resumo para a lista "Pedidos" da página do usuário
      try {
        const lista = JSON.parse(localStorage.getItem("pedidos")) || [];
        lista.push({
          id: pedido.orderId,
          data: new Date().toISOString(),
          status: "Aguardando pagamento",
          produtos: carrinho,
          totalGeral: pedido.totalAmount ?? total,
          frete: pedido.shippingValue ?? valorFrete,
          paymentUrl: pedido.paymentUrl,
        });
        localStorage.setItem("pedidos", JSON.stringify(lista));
        localStorage.setItem("pedidoAtual", pedido.orderId);
        localStorage.removeItem("dadosEntrega");
      } catch { }

      setConcluido(true);
      // espera o carrinho da conta ser esvaziado antes de sair do site
      try {
        await limparCarrinho();
      } catch { }

      if (pedido.paymentUrl) {
        window.location.href = pedido.paymentUrl;
      } else {
        router.push("/compra_concluida");
      }
    } catch (e) {
      if (e.status === 401 || e.status === 403) {
        setErro("Sua sessão expirou. Entre novamente para finalizar o pedido.");
      } else {
        setErro(e.message || "Não foi possível criar o pedido.");
      }
      setEnviando(false);
    }
  }

  if (concluido) {
    return (
      <CompraLayout etapa={1} titulo="Quase lá!">
        <div className="cp-unica">
          <section className="cp-card">
            <h2>Levando você ao pagamento...</h2>
            <p>Seu pedido foi criado. Se a página de pagamento não abrir sozinha, volte para a sua conta e abra o pedido em Pedidos.</p>
          </section>
        </div>
      </CompraLayout>
    );
  }

  return (
    <CompraLayout etapa={1} titulo="Revise e pague">
      <div className="cp-grade">
        <div>
          <section className="cp-card">
            <h2>Entrega</h2>
            {carregando ? (
              <p>Carregando...</p>
            ) : entrega?.deliveryType === "PICKUP" ? (
              <p><i className="bi bi-shop"></i> <strong>Retirada na loja</strong>. Sem frete.</p>
            ) : (
              <>
                <p><i className="bi bi-truck"></i> <strong>Entrega no endereço</strong></p>
                {endereco ? (
                  <p>
                    {endereco.street}, {endereco.number}
                    {endereco.complement ? ` - ${endereco.complement}` : ""}
                    <br />
                    {endereco.neighborhood}, {endereco.city} - {endereco.state}, CEP {endereco.postalCode}
                  </p>
                ) : (
                  <p>Endereço selecionado.</p>
                )}
                {frete && (
                  <p className="cp-nota">
                    Frete estimado por {Number(frete.distance || 0).toFixed(1).replace(".", ",")} km
                    {frete.duration ? `, cerca de ${Math.round(frete.duration)} min` : ""}.
                  </p>
                )}
              </>
            )}
            <div className="cp-acoes">
              <button type="button" className="cp-btn secundario" onClick={() => router.push("/formlocal")}>
                Alterar
              </button>
            </div>
          </section>

          <section className="cp-card">
            <h2>Pagamento</h2>
            <p>
              Você será levado à página segura do InfinitePay para pagar com Pix ou cartão.
              A Delícias da Tuty não recebe nem guarda dados do seu cartão.
            </p>
            <p className="cp-nota">
              O pedido só começa a ser preparado depois que o pagamento é confirmado, o que acontece
              automaticamente. Pedidos não pagos expiram e os produtos voltam ao estoque.
            </p>
          </section>

          {idsAntigos && (
            <div className="cp-aviso">
              Seu carrinho tem itens de uma versão antiga do site e não podem ser comprados.
              <div className="cp-acoes">
                <button type="button" className="cp-btn secundario" onClick={limparCarrinho}>
                  Esvaziar carrinho
                </button>
              </div>
            </div>
          )}

          {erro && <p className="cp-erro">{erro}</p>}
        </div>

        <aside className="cp-card cp-resumo">
          <h2>Resumo do pedido</h2>
          {carrinho.length === 0 ? (
            <p>Seu carrinho está vazio.</p>
          ) : (
            carrinho.map((item, i) => (
              <div className="cp-item" key={`${item.id}-${i}`}>
                <img src={item.imagem} alt="" />
                <div className="cp-item-info">
                  <strong>{item.titulo}</strong>
                  <small>Quantidade: {item.quantidade || 1}</small>
                </div>
                <span>{formatarBRL((item.valorNumerico || 0) * (item.quantidade || 1))}</span>
              </div>
            ))
          )}

          <div className="cp-linha">
            <span>Itens</span>
            <span>{formatarBRL(totalPreco)}</span>
          </div>
          <div className="cp-linha">
            <span>Frete</span>
            <span>{entrega?.deliveryType === "PICKUP" ? "Grátis" : frete ? formatarBRL(valorFrete) : "—"}</span>
          </div>
          <div className="cp-linha cp-total">
            <span>Total</span>
            <span>{formatarBRL(total)}</span>
          </div>

          <button
            type="button"
            className="cp-btn cheio"
            onClick={pagar}
            disabled={enviando || carregando || carrinho.length === 0 || idsAntigos || freteIndisponivel}
          >
            {enviando ? "Criando pedido..." : "Pagar agora"}
          </button>
        </aside>
      </div>
    </CompraLayout>
  );
}

export default function PagamentoPage() {
  return (
    <RotaProtegida>
      <Conteudo />
    </RotaProtegida>
  );
}