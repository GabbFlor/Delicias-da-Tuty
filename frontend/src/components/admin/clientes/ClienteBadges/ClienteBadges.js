import { PERFIS, iniciais } from "@/data/clientes";
import "./ClienteBadges.css";

// Etiqueta colorida com o perfil do cliente (Novo, Recorrente, Inativo...)
export function PerfilBadge({ perfil }) {
  return <span className={`cliente-perfil cliente-perfil-${perfil}`}>{PERFIS[perfil].rotulo}</span>;
}

// Bolinha com as iniciais do cliente
export function ClienteAvatar({ nome, grande = false }) {
  return <span className={`cliente-avatar ${grande ? "grande" : ""}`}>{iniciais(nome)}</span>;
}
