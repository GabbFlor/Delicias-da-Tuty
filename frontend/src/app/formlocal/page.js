"use client";

import { useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import RotaProtegida from "@/components/RotaProtegida/RotaProtegida";
import CompraLayout from "@/components/CompraLayout/CompraLayout";
import { useCart } from "@/context/CartContext";
import { listarEnderecos, criarEndereco } from "@/lib/api";

const ESTADOS = [
  "AC","AL","AP","AM","BA","CE","DF","ES","GO","MA","MT","MS","MG",
  "PA","PB","PR","PE","PI","RJ","RN","RS","RO","RR","SC","SP","SE","TO",
];

const FORM_VAZIO = {
  street: "",
  number: "",
  complement: "",
  neighborhood: "",
  city: "",
  state: "SP",
  postalCode: "",
  mainAddress: false,
};

function formatarBRL(n) {
  return `R$ ${Number(n || 0).toFixed(2).replace(".", ",")}`;
}

function Conteudo() {
  const router = useRouter();
  const { carrinho, totalPreco } = useCart();

  const [tipo, setTipo] = useState("DELIVERY");
  const [enderecos, setEnderecos] = useState([]);
  const [selecionado, setSelecionado] = useState(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState("");
  const [formAberto, setFormAberto] = useState(false);
  const [form, setForm] = useState(FORM_VAZIO);
  const [salvando, setSalvando] = useState(false);

  async function carregar(idParaSelecionar) {
    try {
      const lista = await listarEnderecos();
      setEnderecos(lista);
      const principal = lista.find((e) => e.mainAddress) || lista[0];
      setSelecionado(idParaSelecionar || principal?.id || null);
      setFormAberto(lista.length === 0);
    } catch (e) {
      setErro(e.message || "Não foi possível carregar os endereços.");
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    carregar();
  }, []);

  function alterar(campo, valor) {
    setForm((f) => ({ ...f, [campo]: valor }));
  }

  async function salvarEndereco(e) {
    e.preventDefault();
    setErro("");
    setSalvando(true);
    try {
      const novo = await criarEndereco({
        ...form,
        postalCode: form.postalCode.replace(/\D/g, ""),
      });
      setForm(FORM_VAZIO);
      setFormAberto(false);
      await carregar(novo?.id);
    } catch (err) {
      setErro(err.message || "Não foi possível salvar o endereço.");
    } finally {
      setSalvando(false);
    }
  }

  function continuar() {
    setErro("");
    if (tipo === "DELIVERY" && !selecionado) {
      setErro("Escolha ou cadastre um endereço para a entrega.");
      return;
    }
    localStorage.setItem(
      "dadosEntrega",
      JSON.stringify({ deliveryType: tipo, addressId: tipo === "DELIVERY" ? selecionado : null })
    );
    router.push("/pagamento");
  }

  const carrinhoVazio = carrinho.length === 0;

  return (
    <CompraLayout etapa={0} titulo="Como você quer receber?">
      <div className="cp-grade">
        <div>
          <section className="cp-card">
            <h2>Forma de recebimento</h2>
            <div className="cp-opcoes">
              <button
                type="button"
                className={`cp-opcao ${tipo === "DELIVERY" ? "marcada" : ""}`}
                onClick={() => setTipo("DELIVERY")}
              >
                <i className="bi bi-truck"></i>
                <span>
                  <strong>Entrega</strong>
                  <small>Frete calculado pelo endereço</small>
                </span>
              </button>
              <button
                type="button"
                className={`cp-opcao ${tipo === "PICKUP" ? "marcada" : ""}`}
                onClick={() => setTipo("PICKUP")}
              >
                <i className="bi bi-shop"></i>
                <span>
                  <strong>Retirada</strong>
                  <small>Sem frete, você busca com a gente</small>
                </span>
              </button>
            </div>
          </section>

          {tipo === "DELIVERY" && (
            <section className="cp-card">
              <h2>Endereço de entrega</h2>

              {carregando && <p>Carregando endereços...</p>}

              {!carregando && enderecos.length > 0 && (
                <div className="cp-lista-enderecos">
                  {enderecos.map((end) => (
                    <button
                      type="button"
                      key={end.id}
                      className={`cp-opcao ${selecionado === end.id ? "marcada" : ""}`}
                      onClick={() => setSelecionado(end.id)}
                    >
                      <i className={`bi ${selecionado === end.id ? "bi-check-circle-fill" : "bi-circle"}`}></i>
                      <span>
                        <strong>
                          {end.street}, {end.number}
                          {end.complement ? ` - ${end.complement}` : ""}
                        </strong>
                        <small>
                          {end.neighborhood}, {end.city} - {end.state}
                        </small>
                        <small>CEP {end.postalCode}</small>
                        {end.mainAddress && <span className="cp-tag">Principal</span>}
                      </span>
                    </button>
                  ))}
                </div>
              )}

              {!carregando && !formAberto && (
                <div className="cp-acoes">
                  <button type="button" className="cp-btn secundario" onClick={() => setFormAberto(true)}>
                    <i className="bi bi-plus-lg"></i> Novo endereço
                  </button>
                </div>
              )}

              {formAberto && (
                <form className="cp-form" onSubmit={salvarEndereco}>
                  <input className="larga" placeholder="Rua" value={form.street} onChange={(e) => alterar("street", e.target.value)} required />
                  <input placeholder="Número" value={form.number} onChange={(e) => alterar("number", e.target.value)} required />
                  <input placeholder="Complemento (opcional)" value={form.complement} onChange={(e) => alterar("complement", e.target.value)} />
                  <input placeholder="Bairro" value={form.neighborhood} onChange={(e) => alterar("neighborhood", e.target.value)} required />
                  <input placeholder="Cidade" value={form.city} onChange={(e) => alterar("city", e.target.value)} required />
                  <select value={form.state} onChange={(e) => alterar("state", e.target.value)}>
                    {ESTADOS.map((uf) => (
                      <option key={uf} value={uf}>{uf}</option>
                    ))}
                  </select>
                  <input placeholder="CEP (só números)" value={form.postalCode} onChange={(e) => alterar("postalCode", e.target.value)} required />
                  <label className="cp-check larga">
                    <input type="checkbox" checked={form.mainAddress} onChange={(e) => alterar("mainAddress", e.target.checked)} />
                    Definir como endereço principal
                  </label>
                  <div className="cp-acoes larga">
                    <button type="submit" className="cp-btn" disabled={salvando}>
                      {salvando ? "Salvando..." : "Salvar endereço"}
                    </button>
                    {enderecos.length > 0 && (
                      <button type="button" className="cp-btn secundario" onClick={() => setFormAberto(false)}>
                        Cancelar
                      </button>
                    )}
                  </div>
                </form>
              )}
            </section>
          )}

          {erro && <p className="cp-erro">{erro}</p>}
        </div>

        <aside className="cp-card cp-resumo">
          <h2>Seu pedido</h2>
          {carrinhoVazio ? (
            <>
              <p>Seu carrinho está vazio.</p>
              <Link href="/produtos" className="cp-btn cheio">Ver produtos</Link>
            </>
          ) : (
            <>
              {carrinho.map((item, i) => (
                <div className="cp-item" key={`${item.id}-${i}`}>
                  <img src={item.imagem} alt="" />
                  <div className="cp-item-info">
                    <strong>{item.titulo}</strong>
                    <small>Quantidade: {item.quantidade || 1}</small>
                  </div>
                  <span>{formatarBRL((item.valorNumerico || 0) * (item.quantidade || 1))}</span>
                </div>
              ))}
              <div className="cp-linha cp-total">
                <span>Subtotal</span>
                <span>{formatarBRL(totalPreco)}</span>
              </div>
              <button type="button" className="cp-btn cheio" onClick={continuar}>
                Continuar para o pagamento
              </button>
            </>
          )}
        </aside>
      </div>
    </CompraLayout>
  );
}

export default function FormLocalPage() {
  return (
    <RotaProtegida>
      <Conteudo />
    </RotaProtegida>
  );
}