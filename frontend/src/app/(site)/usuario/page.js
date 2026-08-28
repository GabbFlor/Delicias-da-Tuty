"use client";

import { useEffect, useState } from "react";
import CampoEditavel from "@/components/CampoEditavel/CampoEditavel";
import PedidoDetalhesModal from "@/components/PedidoDetalhesModal/PedidoDetalhesModal";
import "./usuario.css";

function formatarBRL(n) {
  const num = Number(n) || 0;
  return "R$ " + num.toFixed(2).replace(".", ",");
}

// Dados fixos de exemplo (o HTML original também usava dados fixos "Fulaninha" —
// quando o backend existir, isso vira um fetch em vez de useState com valor inicial).
const dadosIniciais = {
  nome: "Fulaninha",
  email: "fulaninha@gmail.com",
  genero: "Feminino",
  cpf: "123.456.789-89",
  telefone: "(11) 95648-8956",
};

const enderecoInicial = {
  rua: "Rua bla bla bla",
  bairro: "Bairro bla bla bla",
  cidade: "São Bernardo do Campo",
  cep: "09876-543",
  pais: "Brasil",
};

export default function UsuarioPage() {
  const [dados, setDados] = useState(dadosIniciais);
  const [editandoDados, setEditandoDados] = useState(false);

  const [endereco1, setEndereco1] = useState(enderecoInicial);
  const [editandoEndereco1, setEditandoEndereco1] = useState(false);

  const [endereco2, setEndereco2] = useState(enderecoInicial);
  const [editandoEndereco2, setEditandoEndereco2] = useState(false);

  const [pedidos, setPedidos] = useState([]);
  const [pedidoSelecionado, setPedidoSelecionado] = useState(null);

  useEffect(() => {
    try {
      setPedidos(JSON.parse(localStorage.getItem("pedidos")) || []);
    } catch {
      setPedidos([]);
    }
  }, []);

  function campoDados(chave, label) {
    return (
      <div className="coluna" key={chave}>
        <h3>{label}</h3>
        <CampoEditavel
          valor={dados[chave]}
          editando={editandoDados}
          onChange={(v) => setDados((d) => ({ ...d, [chave]: v }))}
        />
      </div>
    );
  }

  return (
    <main>
      <section className="dados-pessoais">
        <h2>Dados Pessoais</h2>
        <div className="card-dados">
          <div className="linha">
            <div className="coluna">
              <h3>Nome</h3>
              <CampoEditavel
                valor={dados.nome}
                editando={editandoDados}
                onChange={(v) => setDados((d) => ({ ...d, nome: v }))}
              />
            </div>
          </div>

          <div className="linha">
            {campoDados("email", "Email")}
            {campoDados("genero", "Gênero")}
          </div>

          <div className="linha">
            {campoDados("cpf", "CPF")}
            {campoDados("telefone", "Telefone")}
          </div>

          <button className="btn-editar" onClick={() => setEditandoDados((v) => !v)}>
            {editandoDados ? "Salvar" : "Editar"}
          </button>
        </div>
      </section>

      <section className="dados-enderecos">
        <h2>Endereços</h2>
        <div className="card-dados2">
          <div className="linha">
            <div className="coluna mini-card">
              {["rua", "bairro", "cidade", "cep", "pais"].map((campo) => (
                <CampoEditavel
                  key={campo}
                  valor={endereco1[campo]}
                  editando={editandoEndereco1}
                  onChange={(v) => setEndereco1((e) => ({ ...e, [campo]: v }))}
                />
              ))}
              <button className="btn-editar1" onClick={() => setEditandoEndereco1((v) => !v)}>
                {editandoEndereco1 ? "Salvar" : "Editar"}
              </button>
            </div>

            <div className="coluna mini-card">
              {["rua", "bairro", "cidade", "cep", "pais"].map((campo) => (
                <CampoEditavel
                  key={campo}
                  valor={endereco2[campo]}
                  editando={editandoEndereco2}
                  onChange={(v) => setEndereco2((e) => ({ ...e, [campo]: v }))}
                />
              ))}
              <button className="btn-editar2" onClick={() => setEditandoEndereco2((v) => !v)}>
                {editandoEndereco2 ? "Salvar" : "Editar"}
              </button>
            </div>
          </div>
        </div>
      </section>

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
