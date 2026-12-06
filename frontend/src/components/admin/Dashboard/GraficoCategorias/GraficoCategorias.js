"use client";

import { PieChart, Pie, Cell, Tooltip, Legend, ResponsiveContainer } from "recharts";
import { formatarBRL } from "@/data/dashboard";
import "../GraficoReceita/GraficoReceita.css";

const cores = ["#b8696b", "#f2b66d", "#a98ef2", "#7fb7be", "#8f5d7a", "#d9a5a5", "#c9a27e", "#9aa86b", "#e8d27a", "#6f8fb3"];

export default function GraficoCategorias({ dados = [], meses }) {
  const comValor = dados.filter((item) => item.valor > 0);

  return (
    <div className="admin-grafico-card">
      <h2 className="admin-grafico-titulo">
        Faturamento por categoria{meses ? ` (últimos ${meses} meses)` : ""}
      </h2>

      <div className="admin-grafico-area">
        <ResponsiveContainer width="100%" height="100%">
          <PieChart>
            <Pie
              data={comValor}
              dataKey="valor"
              nameKey="categoria"
              outerRadius={100}
              label={({ percent }) => `${(percent * 100).toFixed(0)}%`}
            >
              {comValor.map((item, i) => (
                <Cell key={item.categoria} fill={cores[i % cores.length]} />
              ))}
            </Pie>
            <Tooltip formatter={(valor) => formatarBRL(valor)} />
            <Legend />
          </PieChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}