"use client";

import { useEffect, useRef, useState } from "react";
import "./Topbar.css";

// TEMPORÁRIO: senha de teste só para simular o login.
// Qualquer pessoa consegue ler isso no navegador, então NÃO é segurança de verdade.
// Quando o backend (Spring Boot) estiver pronto, a senha será validada lá.
const SENHA_ADMIN = "admin123";

// Notificações de exemplo. Depois virão da API.
const notificacoesIniciais = [
  { id: 1, texto: "Novo pedido #4863 de Mariana Silva", tempo: "há 5 min", lida: false },
  { id: 2, texto: "Pagamento do pedido #4862 confirmado", tempo: "há 1 h", lida: false },
  { id: 3, texto: "Pedido #4861 aguardando pagamento", tempo: "ontem", lida: true },
];

export default function Topbar() {
  // Qual dropdown está aberto: null (nenhum), "notificacoes" ou "admin"
  const [menuAberto, setMenuAberto] = useState(null);
  const [notificacoes, setNotificacoes] = useState(notificacoesIniciais);
  const [logado, setLogado] = useState(false);
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const areaRef = useRef(null);

  // Ao abrir a página, vê se o admin já estava logado
  useEffect(() => {
    setLogado(localStorage.getItem("adminLogado") === "true");
  }, []);

  // Fecha os dropdowns ao clicar fora ou apertar Esc
  useEffect(() => {
    function aoClicarFora(e) {
      if (areaRef.current && !areaRef.current.contains(e.target)) {
        setMenuAberto(null);
      }
    }
    function aoApertarEsc(e) {
      if (e.key === "Escape") setMenuAberto(null);
    }
    document.addEventListener("click", aoClicarFora);
    document.addEventListener("keydown", aoApertarEsc);
    return () => {
      document.removeEventListener("click", aoClicarFora);
      document.removeEventListener("keydown", aoApertarEsc);
    };
  }, []);

  // Quantas notificações ainda não foram lidas (vira o número vermelho no sino)
  const naoLidas = notificacoes.filter((n) => !n.lida).length;

  function alternarMenu(nome) {
    // Se já está aberto, fecha; se não, abre esse (e fecha o outro)
    setMenuAberto((atual) => (atual === nome ? null : nome));
  }

  function marcarComoLida(id) {
    setNotificacoes((lista) => lista.map((n) => (n.id === id ? { ...n, lida: true } : n)));
  }

  function marcarTodasComoLidas() {
    setNotificacoes((lista) => lista.map((n) => ({ ...n, lida: true })));
  }

  function aoEntrar(e) {
    e.preventDefault();
    if (senha === SENHA_ADMIN) {
      localStorage.setItem("adminLogado", "true");
      setLogado(true);
      setSenha("");
      setErro("");
      setMenuAberto(null);
    } else {
      setErro("Senha incorreta.");
    }
  }

  function aoSair() {
    localStorage.removeItem("adminLogado");
    setLogado(false);
    setMenuAberto(null);
  }

  return (
    <header className="admin-topbar" ref={areaRef}>
      {/* ---------- Notificações ---------- */}
      <div className="admin-topbar-item">
        <button
          type="button"
          className="admin-topbar-botao"
          onClick={() => alternarMenu("notificacoes")}
          aria-label="Notificações"
        >
          <i className="bi bi-bell"></i>
          {naoLidas > 0 && <span className="admin-topbar-badge">{naoLidas}</span>}
        </button>

        {menuAberto === "notificacoes" && (
          <div className="admin-dropdown">
            <div className="admin-dropdown-topo">
              <strong>Notificações</strong>
              {naoLidas > 0 && (
                <button type="button" className="admin-dropdown-link" onClick={marcarTodasComoLidas}>
                  Marcar todas como lidas
                </button>
              )}
            </div>

            {notificacoes.length === 0 ? (
              <p className="admin-dropdown-vazio">Nenhuma notificação.</p>
            ) : (
              <ul className="admin-notificacoes">
                {notificacoes.map((n) => (
                  <li
                    key={n.id}
                    className={`admin-notificacao ${n.lida ? "" : "nao-lida"}`}
                    onClick={() => marcarComoLida(n.id)}
                  >
                    <span>{n.texto}</span>
                    <small>{n.tempo}</small>
                  </li>
                ))}
              </ul>
            )}
          </div>
        )}
      </div>

      {/* ---------- Admin (entrar / sair) ---------- */}
      <div className="admin-topbar-item">
        <button
          type="button"
          className="admin-topbar-botao admin-topbar-usuario"
          onClick={() => alternarMenu("admin")}
        >
          <i className="bi bi-person-circle"></i>
          <span>{logado ? "Admin" : "Entrar"}</span>
        </button>

        {menuAberto === "admin" && (
          <div className="admin-dropdown">
            {logado ? (
              <button type="button" className="admin-botao-sair" onClick={aoSair}>
                <i className="bi bi-box-arrow-right"></i> Sair
              </button>
            ) : (
              <form className="admin-form-login" onSubmit={aoEntrar}>
                <label htmlFor="senhaAdmin">Senha do administrador</label>
                <input
                  id="senhaAdmin"
                  type="password"
                  value={senha}
                  onChange={(e) => setSenha(e.target.value)}
                  placeholder="Digite a senha"
                  required
                />
                {erro && <p className="admin-erro">{erro}</p>}
                <button type="submit" className="admin-botao-entrar">
                  Entrar
                </button>
              </form>
            )}
          </div>
        )}
      </div>
    </header>
  );
}