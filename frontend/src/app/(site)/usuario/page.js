"use client";

import { useEffect, useState } from "react";
import RotaProtegida from "@/components/RotaProtegida/RotaProtegida";
import PedidoDetalhesModal from "@/components/PedidoDetalhesModal/PedidoDetalhesModal";
import { listarEnderecos, criarEndereco } from "@/lib/api";
import "./usuario.css";
import MfaSecao from "@/components/MfaSecao/MfaSecao";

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

  return (
    <main>
      <section className="dados-pessoais">
        <h2>Dados Pessoais</h2>
        <div className="card-dados">
          {usuario.nome && (
            <div className="linha">
              <div className="coluna">
                <h3>Nome</h3>
                <p>{usuario.nome}</p>
              </div>
            </div>
          )}
          <div className="linha">
            <div className="coluna">
              <h3>Email</h3>
              <p>{usuario.email || "—"}</p>
            </div>
            {usuario.telefone && (
              <div className="coluna">
                <h3>Telefone</h3>
                <p>{usuario.telefone}</p>
              </div>
            )}
          </div>
          {usuario.cpf && (
            <div className="linha">
              <div className="coluna">
                <h3>CPF</h3>
                <p>{usuario.cpf}</p>
              </div>
            </div>
          )}
        </div>
      </section>

      <section className="dados-enderecos">
        <h2>Endereços</h2>
        <div className="card-dados2">
          {carregandoEnd && <p>Carregando endereços...</p>}
          {erroEnd && <p style={{ color: "#8a3b3b" }}>{erroEnd}</p>}
          {!carregandoEnd && !erroEnd && enderecos.length === 0 && (
            <p>Nenhum endereço cadastrado ainda.</p>
          )}

          <div className="linha">
            {enderecos.map((end) => (
              <div className="coluna mini-card" key={end.id}>
                <p>
                  {end.street}, {end.number}
                  {end.complement ? ` - ${end.complement}` : ""}
                </p>
                <p>{end.neighborhood}</p>
                <p>
                  {end.city} - {end.state}
                </p>
                <p>CEP {end.postalCode}</p>
                {end.mainAddress && <p><strong>Endereço principal</strong></p>}
              </div>
            ))}
          </div>

          {!formAberto && (
            <button className="btn-editar" onClick={() => setFormAberto(true)}>
              Novo endereço
            </button>
          )}

          {formAberto && (
            <form onSubmit={salvarEndereco} style={{ display: "grid", gap: 10, marginTop: 16 }}>
              <input placeholder="Rua" value={form.street} onChange={(e) => alterar("street", e.target.value)} required />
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
              <label>
                <input type="checkbox" checked={form.mainAddress} onChange={(e) => alterar("mainAddress", e.target.checked)} />{" "}
                Definir como endereço principal
              </label>
              <div>
                <button className="btn-editar" type="submit" disabled={salvando}>
                  {salvando ? "Salvando..." : "Salvar"}
                </button>{" "}
                <button className="btn-editar" type="button" onClick={() => setFormAberto(false)}>
                  Cancelar
                </button>
              </div>
            </form>
          )}
        </div>
      </section>

      <MfaSecao />

      <section className="pedidos">
        <h2>Pedidos</h2>

        {pedidos.length === 0 ? (
          <p className="pedido-gerado">Nenhum pedido realizado ainda.</p>
        ) : (
          pedidos
            .slice()
            .reverse()
            .map((pedido, i) => (
              <div className="pedido-card pedido-gerado" key={pedido.id || i}>
                <div className="pedido-topo">
                  <div className="pedido-info">
                    <h4>Data do Pedido</h4>
                    <p className="pedido-data">
                      {pedido.data ? new Date(pedido.data).toLocaleString("pt-BR") : ""}
                    </p>
                  </div>
                  <div className="pedido-info">
                    <h4>Valor do Pedido</h4>
                    <p className="pedido-total">{formatarBRL(pedido.totalGeral)}</p>
                  </div>
                  <div className="pedido-id-status">
                    <span className="pedido-status">{pedido.status}</span>
                  </div>
                </div>

                <div className="pedido-produtos">
                  {(pedido.produtos || []).map((prod, j) => (
                    <div className="produto-item" key={j}>
                      <img src={prod.imagem} alt={prod.titulo} />
                      <div>
                        <div>
                          <strong>{prod.titulo}</strong>
                        </div>
                        <div>Quantidade: {prod.quantidade || 1}</div>
                        <div>
                          Subtotal: {formatarBRL((prod.valorNumerico || 0) * (prod.quantidade || 1))}
                        </div>
                      </div>
                    </div>
                  ))}
                </div>

                <button className="btn-detalhes" onClick={() => setPedidoSelecionado(pedido)}>
                  Mais Detalhes
                </button>
              </div>
            ))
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