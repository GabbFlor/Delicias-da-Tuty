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
import { formatarBRL } from "@/data/dashboard";
import "../GraficoReceita/GraficoReceita.css";

export default function GraficoFaturamentoCategoria({ dados = [], meses }) {
  return (
    <div className="admin-grafico-card">
      <h2 className="admin-grafico-titulo">
        Faturamento por categoria (R$){meses ? `, últimos ${meses} meses` : ""}
      </h2>

      <div className="admin-grafico-area">
        <ResponsiveContainer width="100%" height="100%">
          <BarChart data={dados} margin={{ top: 20 }}>
            <CartesianGrid stroke="#eeeeee" vertical={false} />
            <XAxis
              dataKey="categoria"
              interval={0}
              angle={-35}
              textAnchor="end"
              height={70}
              tick={{ fontSize: 11 }}
            />
            <YAxis width={80} tickFormatter={(v) => `R$ ${v.toLocaleString("pt-BR")}`} />
            <Tooltip formatter={(valor) => [formatarBRL(valor), "Faturamento"]} />
            <Bar dataKey="valor" fill="#a4324c" radius={[6, 6, 0, 0]}>
              <LabelList
                dataKey="valor"
                position="top"
                content={({ x, y, width, value }) => (
                  <text x={x + width / 2} y={y - 6} textAnchor="middle" fontSize={10} fill="#666">
                    {formatarBRL(value)}
                  </text>
                )}
              />
            </Bar>
          </BarChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
}