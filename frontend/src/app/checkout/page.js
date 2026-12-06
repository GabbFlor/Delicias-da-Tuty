import RotaProtegida from "@/components/RotaProtegida/RotaProtegida";
import AcompanhamentoPedido from "@/components/AcompanhamentoPedido/AcompanhamentoPedido";

export const metadata = {
  title: "Acompanhe seu pedido | Delícias da Tuty",
};

export default function CheckoutPage() {
  return (
    <RotaProtegida>
      <AcompanhamentoPedido />
    </RotaProtegida>
  );
}