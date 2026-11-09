import "./StatCard.css";

export default function StatCard({ icone, titulo, valor, variacao }) {
  return (
    <div className="admin-stat-card">
      <i className={`bi ${icone} admin-stat-icone`}></i>
      <div>
        <p className="admin-stat-titulo">{titulo}</p>
        <p className="admin-stat-valor">{valor}</p>
        {variacao && (
          <p className="admin-stat-variacao">
            <i className="bi bi-arrow-up"></i> {variacao} em relação ao mês anterior
          </p>
        )}
      </div>
    </div>
  );
}