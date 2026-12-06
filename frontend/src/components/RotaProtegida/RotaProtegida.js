"use client";

import { useEffect } from "react";
import { useRouter, usePathname } from "next/navigation";
import { useSessao } from "@/hooks/useSessao";

export default function RotaProtegida({ roles, children }) {
  const router = useRouter();
  const pathname = usePathname();
  const { sessao, carregando } = useSessao();

  const autorizado = !!sessao && (!roles || roles.includes(sessao.role));

  useEffect(() => {
    if (carregando) return;
    if (!sessao) router.replace(`/login?next=${encodeURIComponent(pathname)}`);
    else if (!autorizado) router.replace("/");
  }, [carregando, sessao, autorizado, router, pathname]);

  if (!autorizado) return null;
  return children;
}