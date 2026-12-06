"use client";

import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import Link from "next/link";
import { useCart } from "@/context/CartContext";
import { useSessao } from "@/hooks/useSessao";
import "./Header.css";

export default function Header() {
  const router = useRouter();
  const { totalItens, abrirCarrinho } = useCart();
  const { sessao, encerrar } = useSessao();

  const [busca, setBusca] = useState("");
  const [categoria, setCategoria] = useState("");
  const [menuAberto, setMenuAberto] = useState(false);
  const menuRef = useRef(null);

  useEffect(() => {
    function aoClicarFora(e) {
      if (menuRef.current && !menuRef.current.contains(e.target)) {
        setMenuAberto(false);
      }
    }
    function aoApertarEsc(e) {
      if (e.key === "Escape") setMenuAberto(false);
    }
    document.addEventListener("click", aoClicarFora);
    document.addEventListener("keydown", aoApertarEsc);
    return () => {
      document.removeEventListener("click", aoClicarFora);
      document.removeEventListener("keydown", aoApertarEsc);
    };
  }, []);

  function irParaBusca() {
    const params = new URLSearchParams();
    if (busca.trim()) params.set("q", busca.trim());
    if (categoria) params.set("categoria", categoria);
    router.push(`/produtos${params.toString() ? `?${params.toString()}` : ""}`);
  }

  function aoPressionarEnter(e) {
    if (e.key === "Enter") irParaBusca();
  }

  async function aoSair() {
    setMenuAberto(false);
    await encerrar();
    router.push("/");
  }

  return (
    <header>
      <div className="divHeader">
        <Link href="/">
          <img src="/img/logo_grande.png" title="Delícias da Tuty" className="logo" />
        </Link>

        <div className="pesquisa">
          <div className="barra-pesquisa">
            <div className="group">
              <select
                className="select"
                id="categoria"
                value={categoria}
                onChange={(e) => setCategoria(e.target.value)}
              >
                <option value="">Todas as categorias</option>
                <option value="doce">Doces</option>
                <option value="salgado">Salgados</option>
              </select>
              <svg viewBox="0 0 24 24" aria-hidden="true" className="search-icon" onClick={irParaBusca}>
                <g>
                  <path d="M21.53 20.47l-3.66-3.66C19.195 15.24 20 13.214 20 11c0-4.97-4.03-9-9-9s-9 4.03-9 9 4.03 9 9 9c2.215 0 4.24-.804 5.808-2.13l3.66 3.66c.147.146.34.22.53.22s.385-.073.53-.22c.295-.293.295-.767.002-1.06zM3.5 11c0-4.135 3.365-7.5 7.5-7.5s7.5 3.365 7.5 7.5-3.365 7.5-7.5 7.5-7.5-3.365-7.5-7.5z"></path>
                </g>
              </svg>
              <input
                id="buscar"
                className="buscar"
                type="text"
                placeholder="Saiba mais"
                name="buscar"
                value={busca}
                onChange={(e) => setBusca(e.target.value)}
                onKeyDown={aoPressionarEnter}
              />
            </div>
          </div>
        </div>

        <nav>
          <ul>
            <li className="botao">
              <Link href="/produtos">Produtos</Link>
            </li>

            <li className="botao">
              <Link href="/favoritos">
                <i className="bi bi-heart"></i>
              </Link>
            </li>

            <li className="usuario-menu" ref={menuRef}>
              <button
                id="usuarioBtn"
                className="botao"
                type="button"
                aria-haspopup="true"
                aria-expanded={menuAberto}
                onClick={() => setMenuAberto((v) => !v)}
              >
                <i className="bi bi-person"></i>
              </button>
              <div id="usuarioDropdown" className={`dropdown ${menuAberto ? "" : "hidden"}`}>
                {sessao ? (
                  <>
                    <Link href="/usuario">Minha conta</Link>
                    {sessao.role === "ADMIN" && <Link href="/admin">Painel admin</Link>}
                    <a
                      href="#"
                      onClick={(e) => {
                        e.preventDefault();
                        aoSair();
                      }}
                    >
                      Sair
                    </a>
                  </>
                ) : (
                  <>
                    <Link href="/login">Entrar</Link>
                    <Link href="/login?modo=cadastro">Cadastrar-se</Link>
                  </>
                )}
              </div>
            </li>

            <li className="botao">
              <button className="botao carrinho-btn" onClick={abrirCarrinho} aria-label="Abrir carrinho">
                <i className="bi bi-cart2"></i>
                {totalItens > 0 && <span className="contador-carrinho-badge">{totalItens}</span>}
              </button>
            </li>
          </ul>
        </nav>
      </div>
    </header>
  );
}