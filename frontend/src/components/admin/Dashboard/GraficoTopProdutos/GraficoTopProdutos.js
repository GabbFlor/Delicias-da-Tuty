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
import "../GraficoReceita/GraficoReceita.css";

export default function GraficoTopProdutos({ dados = [], meses }) {
  return (
    <div className="admin-grafico-card">
      <h2 className="admin-grafico-titulo">
        Top 10 produtos mais vendidos{meses ? ` (últimos ${meses} meses)` : ""}
      </h2>

      <div className="admin-grafico-area">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={dados} layout="vertical" margin={{ right: 30 }}>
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