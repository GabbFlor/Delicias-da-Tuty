"use client";

import { useEffect, useState } from "react";
import { lerSessao, sair } from "@/lib/api";

// sessao: undefined = ainda lendo, null = sem login, objeto = logada
export function useSessao() {
  const [sessao, setSessao] = useState(undefined);

  useEffect(() => {
    setSessao(lerSessao());
  }, []);

  async function encerrar() {
    await sair();
    try {
      localStorage.removeItem("usuarioLogado");
    } catch {}
    setSessao(null);
  }

  return { sessao, carregando: sessao === undefined, encerrar };
}