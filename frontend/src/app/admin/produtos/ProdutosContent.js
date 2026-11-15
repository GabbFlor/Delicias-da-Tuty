"use client";

import { useMemo, useState } from "react";
import ProdutoForm from "@/components/admin/Produtos/ProdutoForm/ProdutoForm";
import { listarProdutos, CATEGORIAS } from "@/data/produtos";
import { formatarBRL } from "@/data/dashboard";
import "./produtos.css";

// Deixa o texto em minúsculas e sem acentos, para a busca achar "pao" em "Pão"
function normalizar(texto) {
  return texto
    .toLowerCase()
    .normalize("NFD")
    .replace(/[\u0300-\u036f]/g, "");
}

export default function ProdutosContent() {
  // ---------- Estados ----------
  const [produtos, setProdutos] = useState(() => listarProdutos());
  const [busca, setBusca] = useState("");
  const [categoriaFiltro, setCategoriaFiltro] = useState("todas");
  const [editandoId, setEditandoId] = useState(null);
  const [aviso, setAviso] = useState("");
  const [versaoForm, setVersaoForm] = useState(0); // muda a cada salvamento, para limpar o formulário

  const produtoEditado = produtos.find((p) => p.id === editandoId) || null;

  // Os 3 produtos mais vendidos ganham uma etiqueta na tabela
  const idsMaisVendidos = useMemo(
    () =>
      produtos
        .filter((p) => p.vendidos > 0)
        .sort((a, b) => b.vendidos - a.vendidos)
        .slice(0, 3)
        .map((p) => p.id),
    [produtos]
  );

  const produtosFiltrados = useMemo(() => {
    const termo = normalizar(busca.trim());
    return produtos.filter((p) => {
      if (categoriaFiltro !== "todas" && p.categoria !== categoriaFiltro) return false;
      if (termo && !normalizar(`${p.nome} ${p.categoria}`).includes(termo)) return false;
      return true;
    });
  }, [produtos, busca, categoriaFiltro]);

  // Nomes que já existem (menos o do produto que está sendo editado), para barrar duplicados
  const nomesExistentes = produtos.filter((p) => p.id !== editandoId).map((p) => p.nome.toLowerCase());

  // ---------- Ações ----------
  function salvarProduto(dados) {
    if (dados.id) {
      // Edição: troca só o produto com esse id, mantendo as vendas
      setProdutos((lista) => lista.map((p) => (p.id === dados.id ? { ...p, ...dados } : p)));
      setAviso(`"${dados.nome}" foi atualizado.`);
    } else {
      // Novo produto: id = maior id atual + 1, entra no topo da lista
      const novoId = Math.max(0, ...produtos.map((p) => p.id)) + 1;
      setProdutos((lista) => [{ ...dados, id: novoId, vendidos: 0 }, ...lista]);
      setAviso(`"${dados.nome}" foi adicionado.`);
    }
    setEditandoId(null);
    setVersaoForm((v) => v + 1);
  }

  function excluirProduto(produto) {
    if (!window.confirm(`Excluir "${produto.nome}"?`)) return;
    setProdutos((lista) => lista.filter((p) => p.id !== produto.id));
    if (editandoId === produto.id) setEditandoId(null);
    setAviso(`"${produto.nome}" foi excluído.`);
  }

  function classeEstoque(estoque) {
    if (estoque === 0) return "produtos-estoque esgotado";
    if (estoque <= 5) return "produtos-estoque baixo";
    return "produtos-estoque";
  }

  return (
    <>
      <h1 className="admin-titulo">Produtos</h1>
      <p className="admin-subtitulo">Adicione, edite ou exclua produtos:</p>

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
              <select value={categoriaFiltro} onChange={(e) => setCategoriaFiltro(e.target.value)} aria-label="Filtrar por categoria">
                <option value="todas">Categoria</option>
                {CATEGORIAS.map((categoria) => (
                  <option key={categoria} value={categoria}>
                    {categoria}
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

            {produtosFiltrados.length === 0 ? (
              <p className="produtos-vazio">Nenhum produto encontrado.</p>
            ) : (
              produtosFiltrados.map((p) => (
                <div key={p.id} className={`produtos-linha produtos-item ${p.id === editandoId ? "editando" : ""}`}>
                  <strong title={p.nome}>{p.nome}</strong>
                  <span>{p.categoria}</span>
                  <span>
                    {p.precoPromocional ? (
                      <>
                        <s className="produtos-preco-antigo">{formatarBRL(p.preco)}</s> {formatarBRL(p.precoPromocional)}
                      </>
                    ) : (
                      formatarBRL(p.preco)
                    )}
                  </span>
                  <span className={classeEstoque(p.estoque)}>{p.estoque === 0 ? "Esgotado" : p.estoque}</span>
                  <span>
                    {p.vendidos}
                    {idsMaisVendidos.includes(p.id) && (
                      <i className="bi bi-fire produtos-destaque" title="Entre os mais vendidos"></i>
                    )}
                  </span>
                  <span>
                    <span className={`produtos-status ${p.ativo ? "ativo" : "inativo"}`}>{p.ativo ? "Ativo" : "Inativo"}</span>
                  </span>
                  <span className="produtos-acoes">
                    <button type="button" onClick={() => setEditandoId(p.id)} aria-label={`Editar ${p.nome}`} title="Editar">
                      <i className="bi bi-pencil"></i>
                    </button>
                    <button
                      type="button"
                      className="excluir"
                      onClick={() => excluirProduto(p)}
                      aria-label={`Excluir ${p.nome}`}
                      title="Excluir"
                    >
                      <i className="bi bi-trash"></i>
                    </button>
                  </span>
                </div>
              ))
            )}
          </div>
        </div>

        {/* O "key" faz o formulário recomeçar do zero quando trocamos de produto ou salvamos */}
        <ProdutoForm
          key={`${editandoId ?? "novo"}-${versaoForm}`}
          produto={produtoEditado}
          nomesExistentes={nomesExistentes}
          onSalvar={salvarProduto}
          onCancelar={() => setEditandoId(null)}
        />
      </div>
    </>
  );
}
