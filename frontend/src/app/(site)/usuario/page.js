"use client";

import { useEffect, useState } from "react";
import RotaProtegida from "@/components/RotaProtegida/RotaProtegida";
import PedidoDetalhesModal from "@/components/PedidoDetalhesModal/PedidoDetalhesModal";
import MfaSecao from "@/components/MfaSecao/MfaSecao";
import { listarEnderecos, criarEndereco } from "@/lib/api";
import "./usuario.css";

const ESTADOS = [
  "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG",
  "PA", "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO",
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
  const num = Number(n) || 0;
  return "R$ " + num.toFixed(2).replace(".", ",");
}

function formatarCep(cep) {
  const d = String(cep || "").replace(/\D/g, "");
  return d.length === 8 ? `${d.slice(0, 5)}-${d.slice(5)}` : cep;
}

// Cor do selo de status do pedido
function classeStatus(status = "") {
  const s = status.toLowerCase();
  if (s.includes("aguardando")) return "conta-status-aguardando";
  if (s.includes("produção") || s.includes("preparo")) return "conta-status-producao";
  if (s.includes("entrega")) return "conta-status-entrega";
  if (s.includes("cancel") || s.includes("estorn")) return "conta-status-cancelado";
  return "conta-status-concluido";
}

function Conteudo() {
  const [usuario, setUsuario] = useState({});
  const [enderecos, setEnderecos] = useState([]);
  const [carregandoEnd, setCarregandoEnd] = useState(true);
  const [erroEnd, setErroEnd] = useState("");
  const [formAberto, setFormAberto] = useState(false);
  const [form, setForm] = useState(FORM_VAZIO);
  const [salvando, setSalvando] = useState(false);

  const [pedidos, setPedidos] = useState([]);
  const [pedidoSelecionado, setPedidoSelecionado] = useState(null);

  useEffect(() => {
    try {
      setUsuario(JSON.parse(localStorage.getItem("usuarioLogado")) || {});
    } catch {
      setUsuario({});
    }
    try {
      setPedidos(JSON.parse(localStorage.getItem("pedidos")) || []);
    } catch {
      setPedidos([]);
    }
    carregarEnderecos();
  }, []);

  async function carregarEnderecos() {
    setCarregandoEnd(true);
    setErroEnd("");
    try {
      setEnderecos(await listarEnderecos());
    } catch (e) {
      setErroEnd(e.message || "Não foi possível carregar os endereços.");
    } finally {
      setCarregandoEnd(false);
    }
  }

  function alterar(campo, valor) {
    setForm((f) => ({ ...f, [campo]: valor }));
  }

  async function salvarEndereco(e) {
    e.preventDefault();
    setErroEnd("");
    setSalvando(true);
    try {
      await criarEndereco({
        ...form,
        postalCode: form.postalCode.replace(/\D/g, ""),
      });
      setForm(FORM_VAZIO);
      setFormAberto(false);
      await carregarEnderecos();
    } catch (err) {
      setErroEnd(err.message || "Não foi possível salvar o endereço.");
    } finally {
      setSalvando(false);
    }
  }

  const primeiroNome = (usuario.nome || "").split(" ")[0];
  const dados = [
    { rotulo: "Nome", valor: usuario.nome, icone: "bi-person" },
    { rotulo: "E-mail", valor: usuario.email, icone: "bi-envelope" },
    { rotulo: "Telefone", valor: usuario.telefone, icone: "bi-telephone" },
    { rotulo: "CPF", valor: usuario.cpf, icone: "bi-card-text" },
  ].filter((d) => d.valor);

  return (
    <main className="conta-page">
      <header className="conta-topo">
        <p className="conta-rotulo">MINHA CONTA</p>
        <h1 className="conta-titulo">{primeiroNome ? `Olá, ${primeiroNome}!` : "Olá!"}</h1>
        <p className="conta-subtitulo">Seus dados, endereços, segurança e pedidos em um só lugar.</p>
      </header>

      <div className="conta-grade">
        {/* ---------- Coluna da esquerda ---------- */}
        <div className="conta-coluna">
          <section className="conta-card">
            <h2 className="conta-card-titulo">
              <i className="bi bi-person-circle"></i> Dados pessoais
            </h2>
            <dl className="conta-dados">
              {dados.map((d) => (
                <div className="conta-dado" key={d.rotulo}>
                  <dt>
                    <i className={`bi ${d.icone}`}></i> {d.rotulo}
                  </dt>
                  <dd>{d.valor}</dd>
                </div>
              ))}
            </dl>
          </section>

          <section className="conta-card conta-mfa">
            <MfaSecao />
          </section>
        </div>

        {/* ---------- Coluna da direita ---------- */}
        <section className="conta-card">
          <div className="conta-card-cabecalho">
            <h2 className="conta-card-titulo">
              <i className="bi bi-geo-alt"></i> Endereços
            </h2>
            {!formAberto && (
              <button type="button" className="conta-btn conta-btn-contorno" onClick={() => setFormAberto(true)}>
                <i className="bi bi-plus-lg"></i> Novo endereço
              </button>
            )}
          </div>

          {carregandoEnd && <p className="conta-vazio">Carregando endereços...</p>}
          {erroEnd && <p className="conta-erro">{erroEnd}</p>}
          {!carregandoEnd && !erroEnd && enderecos.length === 0 && !formAberto && (
            <p className="conta-vazio">Nenhum endereço cadastrado ainda.</p>
          )}

          <div className="conta-enderecos">
            {enderecos.map((end) => (
              <div className={`conta-endereco ${end.mainAddress ? "principal" : ""}`} key={end.id}>
                {end.mainAddress && <span className="conta-selo">Principal</span>}
                <p className="conta-endereco-rua">
                  {end.street}, {end.number}
                  {end.complement ? ` – ${end.complement}` : ""}
                </p>
                <p>{end.neighborhood}</p>
                <p>
                  {end.city} – {end.state} · CEP {formatarCep(end.postalCode)}
                </p>
              </div>
            ))}
          </div>

          {formAberto && (
            <form className="conta-form" onSubmit={salvarEndereco}>
              <label className="conta-campo largo">
                <span>Rua</span>
                <input value={form.street} onChange={(e) => alterar("street", e.target.value)} required />
              </label>
              <label className="conta-campo">
                <span>Número</span>
                <input value={form.number} onChange={(e) => alterar("number", e.target.value)} required />
              </label>
              <label className="conta-campo">
                <span>Complemento</span>
                <input
                  placeholder="Opcional"
                  value={form.complement}
                  onChange={(e) => alterar("complement", e.target.value)}
                />
              </label>
              <label className="conta-campo">
                <span>Bairro</span>
                <input value={form.neighborhood} onChange={(e) => alterar("neighborhood", e.target.value)} required />
              </label>
              <label className="conta-campo">
                <span>CEP</span>
                <input
                  inputMode="numeric"
                  placeholder="00000-000"
                  value={form.postalCode}
                  onChange={(e) => alterar("postalCode", e.target.value)}
                  required
                />
              </label>
              <label className="conta-campo">
                <span>Cidade</span>
                <input value={form.city} onChange={(e) => alterar("city", e.target.value)} required />
              </label>
              <label className="conta-campo">
                <span>Estado</span>
                <select value={form.state} onChange={(e) => alterar("state", e.target.value)}>
                  {ESTADOS.map((uf) => (
                    <option key={uf} value={uf}>
                      {uf}
                    </option>
                  ))}
                </select>
              </label>
              <label className="conta-check largo">
                <input
                  type="checkbox"
                  checked={form.mainAddress}
                  onChange={(e) => alterar("mainAddress", e.target.checked)}
                />
                Definir como endereço principal
              </label>
              <div className="conta-form-acoes largo">
                <button type="button" className="conta-btn conta-btn-contorno" onClick={() => setFormAberto(false)}>
                  Cancelar
                </button>
                <button type="submit" className="conta-btn" disabled={salvando}>
                  {salvando ? "Salvando..." : "Salvar endereço"}
                </button>
              </div>
            </form>
          )}
        </section>
      </div>

      {/* ---------- Pedidos (largura total) ---------- */}
      <section className="conta-card conta-pedidos">
        <h2 className="conta-card-titulo">
          <i className="bi bi-bag-heart"></i> Pedidos
        </h2>

        {pedidos.length === 0 ? (
          <p className="conta-vazio">Nenhum pedido realizado ainda.</p>
        ) : (
          <div className="conta-lista-pedidos">
            {pedidos
              .slice()
              .reverse()
              .map((pedido, i) => (
                <article className="conta-pedido" key={pedido.id || i}>
                  <div className="conta-pedido-topo">
                    <div>
                      <span className="conta-pedido-rotulo">Data</span>
                      <p>{pedido.data ? new Date(pedido.data).toLocaleString("pt-BR") : "—"}</p>
                    </div>
                    <div>
                      <span className="conta-pedido-rotulo">Total</span>
                      <p className="conta-pedido-total">{formatarBRL(pedido.totalGeral)}</p>
                    </div>
                    <span className={`conta-status ${classeStatus(pedido.status)}`}>{pedido.status}</span>
                  </div>

                  <div className="conta-pedido-produtos">
                    {(pedido.produtos || []).map((prod, j) => (
                      <div className="conta-produto" key={j}>
                        <img src={prod.imagem} alt={prod.titulo} />
                        <div>
                          <strong>{prod.titulo}</strong>
                          <span>
                            {prod.quantidade || 1}x ·{" "}
                            {formatarBRL((prod.valorNumerico || 0) * (prod.quantidade || 1))}
                          </span>
                        </div>
                      </div>
                    ))}
                  </div>

                  <div className="conta-pedido-acoes">
                    <button
                      type="button"
                      className="conta-btn conta-btn-contorno"
                      onClick={() => setPedidoSelecionado(pedido)}
                    >
                      Mais detalhes
                    </button>
                  </div>
                </article>
              ))}
          </div>
        )}
      </section>

      <PedidoDetalhesModal pedido={pedidoSelecionado} onFechar={() => setPedidoSelecionado(null)} />
    </main>
  );
}

export default function UsuarioPage() {
  return (
    <RotaProtegida>
      <Conteudo />
    </RotaProtegida>
  );
}