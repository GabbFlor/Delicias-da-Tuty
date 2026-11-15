import { STATUS } from "@/data/pedidos";
import "./StatusBadge.css";

// Etiqueta colorida com o status do pedido
export default function StatusBadge({ status }) {
  return <span className={`admin-badge admin-badge-${status}`}>{STATUS[status].rotulo}</span>;
}
