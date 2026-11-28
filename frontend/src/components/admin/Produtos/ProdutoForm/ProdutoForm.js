"use client";

import { useState } from "react";
import { TIPOS } from "@/lib/tiposProduto";
import "./ProdutoForm.css";

// Os campos guardam sempre texto; só convertemos para número ao salvar.
function formularioInicial(produto) {
  if (!produto) {
    return { nome: "", tipo: "", preco: "", estoque: "", descricao: "" };
  }
  return {
    nome: produto.name,
    tipo: produto.type,
    preco: String(produto.value),
    estoque: String(produto.amount),
    descricao: produto.description || "",
  };
}

function validar(form, existentes) {
  const erros = {};

  const nome = form.nome.trim();
  if (!nome) erros.nome = "Informe o nome do produto.";
  else if (form.tipo && existentes.includes(`${nome.toLowerCase()}|${form.tipo}`)) {
    erros.nome = "Já existe um produto com esse nome nessa categoria.";
  }

  if (!form.tipo) erros.tipo = "Escolha uma categoria.";

  const preco = Number(form.preco);
  if (form.preco === "" || !(preco > 0)) erros.preco = "Informe um preço maior que zero.";

  const estoque = Number(form.estoque);
  if (form.estoque === "" || !Number.isInteger(estoque) || estoque < 0) {
    erros.estoque = "Informe um número inteiro (0 ou mais).";
  }

  return erros;
}

export default function ProdutoForm({ produto, existentes, onSalvar, onCancelar }) {
  const [form, setForm] = useState(() => formularioInicial(produto));
  const [erros, setErros] = useState({});
  const [erroApi, setErroApi] = useState("");
  const [salvando, setSalvando] = useState(false);
  const editando = Boolean(produto);

  function atualizar(campo, valor) {
    setForm((atual) => ({ ...atual, [campo]: valor }));
  }

  async function aoEnviar(e) {
    e.preventDefault();
    setErroApi("");

    const novosErros = validar(form, existentes);
    setErros(novosErros);
    if (Object.keys(novosErros).length > 0) return;

    setSalvando(true);
    try {
      await onSalvar({
        id: produto ? produto.id : null,
        name: form.nome.trim(),
        type: form.tipo,
        value: Number(form.preco),
        amount: Number(form.estoque),
        description: form.descricao.trim(),
      });
    } catch (err) {
      if (err.status === 401 || err.status === 403) {
        setErroApi("Sem permissão. Entre novamente como administrador.");
      } else {
        setErroApi(err.message || "Não foi possível salvar o produto.");
      }
      setSalvando(false);
    }
  }

  function limpar() {
    setForm(formularioInicial(null));
    setErros({});
    setErroApi("");
  }

  return (
    <form className="produto-form" onSubmit={aoEnviar} noValidate>
      <h2>{editando ? "Editar produto" : "Adicionar produto"}</h2>

      <label className="produto-campo">
        <span>
          Nome do produto <b>*</b>
        </span>
        <input
          type="text"
          value={form.nome}
          onChange={(e) => atualizar("nome", e.target.value)}
          aria-invalid={Boolean(erros.nome)}
        />
        {erros.nome && <small className="produto-erro">{erros.nome}</small>}
      </label>

      <label className="produto-campo">
        <span>
          Categoria <b>*</b>
        </span>
        <select
          value={form.tipo}
          onChange={(e) => atualizar("tipo", e.target.value)}
          aria-invalid={Boolean(erros.tipo)}
        >
          <option value="">Selecione...</option>
          {TIPOS.map((t) => (
            <option key={t.valor} value={t.valor}>
              {t.nome}
            </option>
          ))}
        </select>
        {erros.tipo && <small className="produto-erro">{erros.tipo}</small>}
      </label>

      <div className="produto-linha">
        <label className="produto-campo">
          <span>
            Preço (R$) <b>*</b>
          </span>
          <input
            type="number"
            min="0"
            step="0.01"
            value={form.preco}
            onChange={(e) => atualizar("preco", e.target.value)}
            aria-invalid={Boolean(erros.preco)}
          />
          {erros.preco && <small className="produto-erro">{erros.preco}</small>}
        </label>

        <label className="produto-campo">
          <span>
            Estoque <b>*</b>
          </span>
          <input
            type="number"
            min="0"
            step="1"
            value={form.estoque}
            onChange={(e) => atualizar("estoque", e.target.value)}
            aria-invalid={Boolean(erros.estoque)}
          />
          {erros.estoque && <small className="produto-erro">{erros.estoque}</small>}
        </label>
      </div>

      <label className="produto-campo">
        <span>Descrição</span>
        <textarea rows={4} value={form.descricao} onChange={(e) => atualizar("descricao", e.target.value)} />
      </label>

      {erroApi && <small className="produto-erro">{erroApi}</small>}

      <div className="produto-botoes">
        <button type="submit" className="produto-botao principal" disabled={salvando}>
          {salvando ? "Salvando..." : editando ? "Salvar alterações" : "Adicionar produto"}
        </button>
        <button
          type="button"
          className="produto-botao secundario"
          onClick={editando ? onCancelar : limpar}
        >
          {editando ? "Cancelar edição" : "Limpar"}
        </button>
      </div>
    </form>
  );
}