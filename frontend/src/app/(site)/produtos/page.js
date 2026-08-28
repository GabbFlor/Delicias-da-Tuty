import { Suspense } from "react";
import ProdutosContent from "./ProdutosContent";

export const metadata = {
  title: "Produtos | Delícias da Tuty",
};

export default function ProdutosPage() {
  return (
    <Suspense fallback={null}>
      <ProdutosContent />
    </Suspense>
  );
}
