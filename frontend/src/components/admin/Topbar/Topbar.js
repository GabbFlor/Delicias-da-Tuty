"use client";

import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import { useSessao } from "@/hooks/useSessao";
import "./Topbar.css";

// Notificações de exemplo. Depois virão da API.
const notificacoesIniciais = [
  { id: 1, texto: "Novo pedido #4863 de Mariana Silva", tempo: "há 5 min", lida: false },
  { id: 2, texto: "Pagamento do pedido #4862 confirmado", tempo: "há 1 h", lida: false },
  { id: 3, texto: "Pedido #4861 aguardando pagamento", tempo: "ontem", lida: true },
];

export default function Topbar() {
  const router = useRouter();
  const { encerrar } = useSessao();
  const [menuAberto, setMenuAberto] = useState(null);
  const [notificacoes, setNotificacoes] = useState(notificacoesIniciais);
  const areaRef = useRef(null);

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

  const naoLidas = notificacoes.filter((n) => !n.lida).length;

  function alternarMenu(nome) {
    setMenuAberto((atual) => (atual === nome ? null : nome));
  }

  function marcarComoLida(id) {
    setNotificacoes((lista) => lista.map((n) => (n.id === id ? { ...n, lida: true } : n)));
  }

  function marcarTodasComoLidas() {
    setNotificacoes((lista) => lista.map((n) => ({ ...n, lida: true })));
  }

  async function aoSair() {
    setMenuAberto(null);
    await encerrar();
    router.push("/login");
  }

  return (
    <header className="admin-topbar" ref={areaRef}>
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

      <div className="admin-topbar-item">
        <button
          type="button"
          className="admin-topbar-botao admin-topbar-usuario"
          onClick={() => alternarMenu("admin")}
        >
          <i className="bi bi-person-circle"></i>
          <span>Admin</span>
        </button>

        {menuAberto === "admin" && (
          <div className="admin-dropdown">
            <button type="button" className="admin-botao-sair" onClick={aoSair}>
              <i className="bi bi-box-arrow-right"></i> Sair
            </button>
          </div>
        )}
      </div>
    </header>
  );
}