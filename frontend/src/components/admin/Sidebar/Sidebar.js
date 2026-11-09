"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import "./Sidebar.css";

const itensMenu = [
  { texto: "Dashboard", caminho: "/admin" },
  { texto: "Pedidos", caminho: "/admin/pedidos" },
  { texto: "Produtos", caminho: "/admin/produtos" },
  { texto: "Clientes", caminho: "/admin/clientes" },
];

export default function Sidebar() {
  const pathname = usePathname();

  function estaAtivo(caminho) {
    if (caminho === "/admin") return pathname === "/admin";
    return pathname.startsWith(caminho);
  }

  return (
    <aside className="admin-sidebar">
      <img src="/img/logo_grande_branco.png" alt="Delícias da Tuty" className="admin-sidebar-logo" />

      <nav>
        {itensMenu.map((item) => (
          <Link
            key={item.caminho}
            href={item.caminho}
            className={`admin-sidebar-link ${estaAtivo(item.caminho) ? "ativo" : ""}`}
          >
            {item.texto}
          </Link>
        ))}
      </nav>
    </aside>
  );
}