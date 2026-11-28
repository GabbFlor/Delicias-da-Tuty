"use client";

import { useEffect, useMemo, useState } from "react";
import ProdutoForm from "@/components/admin/Produtos/ProdutoForm/ProdutoForm";
import { listarTodosProdutos, criarProduto, editarProduto } from "@/lib/api";
import { TIPOS, nomeDoTipo } from "@/lib/tiposProduto";
import "./produtos.css";

function formatarBRL(n) {
  return `R$ ${Number(n || 0).toFixed(2).replace(".", ",")}`;
}

// minúsculas e sem acentos, para a busca achar "pao" em "Pão"
function normalizar(texto) {
  return String(texto)
    .toLowerCase()
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "");
}

export default function ProdutosContent() {
  const [produtos, setProdutos] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState("");
  const [busca, setBusca] = useState("");
  const [tipoFiltro, setTipoFiltro] = useState("todas");
  const [editandoId, setEditandoId] = useState(null);
  const [aviso, setAviso] = useState("");
  const [versaoForm, setVersaoForm] = useState(0);

  async function carregar() {
    try {
      setProdutos(await listarTodosProdutos());
      setErro("");
    } catch (e) {
      setErro(e.message || "Não foi possível carregar os produtos.");
    } finally {
      setCarregando(false);
    }
  }

  useEffect(() => {
    carregar();
  }, []);

  const produtoEditado = produtos.find((p) => p.id === editandoId) || null;

  const produtosFiltrados = useMemo(() => {
    const termo = normalizar(busca.trim());
    return produtos.filter((p) => {
      if (tipoFiltro !== "todas" && p.type !== tipoFiltro) return false;
      if (termo && !normalizar(`${p.name} ${nomeDoTipo(p.type)}`).includes(termo)) return false;
      return true;
    });
  }, [produtos, busca, tipoFiltro]);

  // nome + tipo já usados (menos o do produto em edição). O mesmo nome pode existir em tipos diferentes.
  const existentes = produtos
    .filter((p) => p.id !== editandoId)
    .map((p) => `${p.name.toLowerCase()}|${p.type}`);

  async function salvarProduto(dados) {
    const corpo = {
      name: dados.name,
      value: dados.value,
      type: dados.type,
      amount: dados.amount,
      description: dados.description,
    };
    if (dados.id) {
      await editarProduto(dados.id, corpo);
      setAviso(`"${dados.name}" foi atualizado.`);
    } else {
      await criarProduto(corpo);
      setAviso(`"${dados.name}" foi adicionado.`);
    }
    setEditandoId(null);
    setVersaoForm((v) => v + 1);
    await carregar();
  }

  function classeEstoque(estoque) {
    if (estoque === 0) return "produtos-estoque esgotado";
    if (estoque <= 5) return "produtos-estoque baixo";
    return "produtos-estoque";
  }

  return (
    <>
      <h1 className="admin-titulo">Produtos</h1>
      <p className="admin-subtitulo">Adicione ou edite os produtos da loja:</p>

      <div className="produtos-layout">
        <div className="produtos-principal">
          <div className="produtos-barra">
            <div className="produtos-busca">
              <i className="bi bi-search"></i>
              <input
                type="text"
                value={busca}
                onChange={(e) => setBusca(e.target.value)}
                placeholder="Buscar produto..."
                aria-label="Buscar produtos"
              />
            </div>

            <label className="produtos-categoria">
              <i className="bi bi-funnel"></i>
              <select
                value={tipoFiltro}
                onChange={(e) => setTipoFiltro(e.target.value)}
                aria-label="Filtrar por categoria"
              >
                <option value="todas">Categoria</option>
                {TIPOS.map((t) => (
                  <option key={t.valor} value={t.valor}>
                    {t.nome}
                  </option>
                ))}
              </select>
            </label>
          </div>

          {aviso && (
            <p className="produtos-aviso" role="status">
              <i className="bi bi-check-circle"></i> {aviso}
            </p>
          )}
          {erro && <p className="produtos-vazio">{erro}</p>}

          <div className="produtos-tabela">
            <div className="produtos-linha produtos-cabecalho">
              <span>Produto</span>
              <span>Categoria</span>
              <span>Preço</span>
              <span>Estoque</span>
              <span>Vendidos</span>
              <span>Status</span>
              <span>Ações</span>
            </div>

            {carregando ? (
              <p className="produtos-vazio">Carregando produtos...</p>
            ) : produtosFiltrados.length === 0 ? (
              <p className="produtos-vazio">Nenhum produto encontrado.</p>
            ) : (
              produtosFiltrados.map((p) => (
                <div
                  key={p.id}
                  className={`produtos-linha produtos-item ${p.id === editandoId ? "editando" : ""}`}
                >
                  <strong title={p.name}>{p.name}</strong>
                  <span>{nomeDoTipo(p.type)}</span>
                  <span>{formatarBRL(p.value)}</span>
                  <span className={classeEstoque(p.amount)}>{p.amount === 0 ? "Esgotado" : p.amount}</span>
                  <span>—</span>
                  <span>
                    <span className="produtos-status ativo">Ativo</span>
                  </span>
                  <span className="produtos-acoes">
                    <button
                      type="button"
                      onClick={() => setEditandoId(p.id)}
                      aria-label={`Editar ${p.name}`}
                      title="Editar"
                    >
                      <i className="bi bi-pencil"></i>
                    </button>
                    <button
                      type="button"
                      className="excluir"
                      disabled
                      style={{ opacity: 0.4, cursor: "not-allowed" }}
                      aria-label={`Inativar ${p.name} (indisponível)`}
                      title="Indisponível: o back-end ainda não tem a rota de inativar"
                    >
                      <i className="bi bi-trash"></i>
                    </button>
                  </span>
                </div>
              ))
            )}
          </div>
        </div>

        <ProdutoForm
          key={`${editandoId ?? "novo"}-${versaoForm}`}
          produto={produtoEditado}
          existentes={existentes}
          onSalvar={salvarProduto}
          onCancelar={() => setEditandoId(null)}
        />
      </div>
    </>
  );
}