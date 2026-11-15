"use client";

import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  LabelList,
  ResponsiveContainer,
} from "recharts";
import { vendasPorProduto } from "@/data/dashboard";
import "../GraficoReceita/GraficoReceita.css";

// Ordena do mais vendido para o menos vendido e pega só os 10 primeiros.
// [...vendasPorProduto] cria uma cópia, porque .sort() altera a lista original.
const top10 = [...vendasPorProduto].sort((a, b) => b.vendidos - a.vendidos).slice(0, 10);

export default function GraficoTopProdutos() {
  return (
    <div className="admin-grafico-card">
      <h2 className="admin-grafico-titulo">Top 10 produtos mais vendidos</h2>

      <div className="admin-grafico-area">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={top10} layout="vertical" margin={{ right: 30 }}>
            <CartesianGrid stroke="#eeeeee" horizontal={false} />
            <XAxis type="number" allowDecimals={false} />
            <YAxis type="category" dataKey="nome" width={190} tick={{ fontSize: 12 }} />
            <Tooltip formatter={(valor) => [valor, "Vendidos"]} />
            <Bar dataKey="vendidos" fill="#7b2640" radius={[0, 6, 6, 0]}>
              <LabelList dataKey="vendidos" position="right" />
            </Bar>
          </BarChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}
