"use client";

import { useState } from "react";
import { CATEGORIAS, UNIDADES } from "@/data/produtos";
import "./ProdutoForm.css";

// Os campos de texto do formulário guardam sempre texto (string).
// Só convertemos para número na hora de salvar.
function formularioInicial(produto) {
  if (!produto) {
    return {
      nome: "",
      categoria: "",
      preco: "",
      precoPromocional: "",
      estoque: "",
      unidade: UNIDADES[0],
      descricao: "",
      ativo: true,
    };
  }
  return {
    nome: produto.nome,
    categoria: produto.categoria,
    preco: String(produto.preco),
    precoPromocional: produto.precoPromocional ? String(produto.precoPromocional) : "",
    estoque: String(produto.estoque),
    unidade: produto.unidade,
    descricao: produto.descricao,
    ativo: produto.ativo,
  };
}

// Devolve um objeto com uma mensagem para cada campo inválido.
// Se o objeto voltar vazio, o formulário está certo.
function validar(form, nomesExistentes) {
  const erros = {};

  const nome = form.nome.trim();
  if (!nome) erros.nome = "Informe o nome do produto.";
  else if (nomesExistentes.includes(nome.toLowerCase())) erros.nome = "Já existe um produto com esse nome.";

  if (!form.categoria) erros.categoria = "Escolha uma categoria.";

  const preco = Number(form.preco);
  if (form.preco === "" || !(preco > 0)) erros.preco = "Informe um preço maior que zero.";

  if (form.precoPromocional !== "") {
    const promo = Number(form.precoPromocional);
    if (!(promo > 0) || promo >= preco) erros.precoPromocional = "Deve ser menor que o preço.";
  }

  const estoque = Number(form.estoque);
  if (form.estoque === "" || !Number.isInteger(estoque) || estoque < 0) {
    erros.estoque = "Informe um número inteiro (0 ou mais).";
  }

  return erros;
}

export default function ProdutoForm({ produto, nomesExistentes, onSalvar, onCancelar }) {
  const [form, setForm] = useState(() => formularioInicial(produto));
  const [erros, setErros] = useState({});
  const editando = Boolean(produto);

  // Troca só o campo que mudou, mantendo os outros
  function atualizar(campo, valor) {
    setForm((atual) => ({ ...atual, [campo]: valor }));
  }

  function aoEnviar(e) {
    e.preventDefault();

    const novosErros = validar(form, nomesExistentes);
    setErros(novosErros);
    if (Object.keys(novosErros).length > 0) return;

    onSalvar({
      id: produto ? produto.id : null,
      nome: form.nome.trim(),
      categoria: form.categoria,
      preco: Number(form.preco),
      precoPromocional: form.precoPromocional !== "" ? Number(form.precoPromocional) : null,
      estoque: Number(form.estoque),
      unidade: form.unidade,
      descricao: form.descricao.trim(),
      ativo: form.ativo,
    });
  }

  function limpar() {
    setForm(formularioInicial(null));
    setErros({});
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
        <select value={form.categoria} onChange={(e) => atualizar("categoria", e.target.value)} aria-invalid={Boolean(erros.categoria)}>
          <option value="">Selecione...</option>
          {CATEGORIAS.map((categoria) => (
            <option key={categoria} value={categoria}>
              {categoria}
            </option>
          ))}
        </select>
        {erros.categoria && <small className="produto-erro">{erros.categoria}</small>}
      </label>

      <div className="produto-linha preco">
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
          <span>Preço promocional (R$)</span>
          <input
            type="number"
            min="0"
            step="0.01"
            value={form.precoPromocional}
            onChange={(e) => atualizar("precoPromocional", e.target.value)}
            aria-invalid={Boolean(erros.precoPromocional)}
          />
          {erros.precoPromocional && <small className="produto-erro">{erros.precoPromocional}</small>}
        </label>
      </div>

      <div className="produto-linha">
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

        <label className="produto-campo">
          <span>Unidade</span>
          <select value={form.unidade} onChange={(e) => atualizar("unidade", e.target.value)}>
            {UNIDADES.map((unidade) => (
              <option key={unidade} value={unidade}>
                {unidade}
              </option>
            ))}
          </select>
        </label>
      </div>

      <label className="produto-campo">
        <span>Descrição</span>
        <textarea rows={4} value={form.descricao} onChange={(e) => atualizar("descricao", e.target.value)} />
      </label>

      <div className="produto-campo">
        <span>Status</span>
        <label className="produto-switch">
          <input type="checkbox" checked={form.ativo} onChange={(e) => atualizar("ativo", e.target.checked)} />
          <span className="produto-trilho"></span>
          <span>{form.ativo ? "Ativo" : "Inativo"}</span>
        </label>
      </div>

      <div className="produto-botoes">
        <button type="submit" className="produto-botao principal">
          {editando ? "Salvar alterações" : "Adicionar produto"}
        </button>
        <button type="button" className="produto-botao secundario" onClick={editando ? onCancelar : limpar}>
          {editando ? "Cancelar edição" : "Limpar"}
        </button>
      </div>
    </form>
  );
}
