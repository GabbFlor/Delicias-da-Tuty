"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useSessao } from "@/hooks/useSessao";

// <RotaProtegida>...</RotaProtegida>              só exige login
// <RotaProtegida roles={["ADMIN"]}>...</...>      exige login e perfil
export default function RotaProtegida({ roles, children }) {
  const router = useRouter();
  const { sessao, carregando } = useSessao();

  const autorizado = !!sessao && (!roles || roles.includes(sessao.role));

  useEffect(() => {
    if (carregando) return;
    if (!sessao) router.replace("/login");
    else if (!autorizado) router.replace("/");
  }, [carregando, sessao, autorizado, router]);

  if (!autorizado) return null;
  return children;
}