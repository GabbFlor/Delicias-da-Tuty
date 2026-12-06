import "./StatCard.css";

export default function StatCard({ icone, titulo, valor, variacao }) {
  const temVariacao = typeof variacao === "number" && Number.isFinite(variacao);
  const positiva = temVariacao && variacao >= 0;

  return (
    <div className="admin-stat-card">
      <i className={`bi ${icone} admin-stat-icone`}></i>
      <div>
        <p className="admin-stat-titulo">{titulo}</p>
        <p className="admin-stat-valor">{valor}</p>
        {temVariacao && (
          <p className="admin-stat-variacao" style={positiva ? undefined : { color: "#b3261e" }}>
            <i className={`bi ${positiva ? "bi-arrow-up" : "bi-arrow-down"}`}></i>{" "}
            {Math.abs(variacao).toFixed(1).replace(".", ",")}% em relação ao mês anterior
          </p>
        )}
      </div>
    </div>
  );
}