"use client";

import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from "recharts";
import { receitaMensal, formatarBRL } from "@/data/dashboard";
import "./GraficoReceita.css";

export default function GraficoReceita() {
  return (
    <div className="admin-grafico-card">
      <h2 className="admin-grafico-titulo">Receita por mês</h2>

      <div className="admin-grafico-area">
        <ResponsiveContainer width="100%" height="100%">
          <LineChart data={receitaMensal}>
            <CartesianGrid stroke="#eeeeee" vertical={false} />
            <XAxis dataKey="mes" />
            <YAxis />
            <Tooltip formatter={(valor) => [formatarBRL(valor), "Receita"]} />
            <Line
              type="monotone"
              dataKey="receita"
              stroke="#8b677d"
              strokeWidth={3}
              dot={{ r: 5, fill: "#2f1c24" }}
            />
          </LineChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}
