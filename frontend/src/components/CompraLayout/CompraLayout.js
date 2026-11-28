import Link from "next/link";
import "./CompraLayout.css";

const ETAPAS = ["Entrega", "Pagamento", "Acompanhamento"];

export default function CompraLayout({ etapa = 0, titulo, children }) {
  return (
    <div className="cp-page">
      <header className="cp-topo">
        <Link href="/">
          <img src="/img/logo_grande.png" alt="Delícias da Tuty" />
        </Link>
        <Link href="/produtos" className="cp-voltar">
          <i className="bi bi-arrow-left"></i> Continuar comprando
        </Link>
      </header>

      <ol className="cp-etapas">
        {ETAPAS.map((nome, i) => (
          <li
            key={nome}
            className={`cp-etapa ${i === etapa ? "ativa" : i < etapa ? "feita" : ""}`}
          >
            <span className="cp-num">
              {i < etapa ? <i className="bi bi-check-lg"></i> : i + 1}
            </span>
            {nome}
          </li>
        ))}
      </ol>

      <h1 className="cp-titulo">{titulo}</h1>
      {children}
    </div>
  );
}