import Link from "next/link";
import "./checkout.css";

export const metadata = {
  title: "Compra Finalizada! | Delícias da Tuty",
};

export default function CheckoutPage() {
  return (
    <div className="checkout-page">
      <div className="checkout-container">
        <h1>🎉 Compra Finalizada com Sucesso! 🎉</h1>
        <p>Agradecemos por sua compra na Delícias da Tuty!</p>
        <p>Seu pedido foi processado e em breve você receberá um e-mail com os detalhes da transação.</p>
        <button>
          <Link href="/produtos">Voltar para a Página de Produtos</Link>
        </button>
      </div>
    </div>
  );
}
