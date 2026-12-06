import RotaProtegida from "@/components/RotaProtegida/RotaProtegida";
import AcompanhamentoPedido from "@/components/AcompanhamentoPedido/AcompanhamentoPedido";

export const metadata = {
  title: "Compra concluída | Delícias da Tuty",
};

export default function CompraConcluidaPage() {
  return (
    <RotaProtegida>
      <AcompanhamentoPedido titulo="Compra concluída!" agradecimento />
    </RotaProtegida>
  );
}