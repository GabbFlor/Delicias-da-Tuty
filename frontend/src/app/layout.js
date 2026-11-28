import "bootstrap-icons/font/bootstrap-icons.css";
import "./globals.css";
import { CartProvider } from "@/context/CartContext";
import ChatWidget from "@/components/ChatWidget/ChatWidget";

export const metadata = {
  title: "Delícias da Tuty",
  description: "Confeitaria artesanal Delícias da Tuty",
};

// O layout.js do Next.js é o equivalente ao <head> + estrutura repetida
// que antes ficava copiada e colada em CADA arquivo .html (index, produtos,
// login, etc). Aqui só existe uma vez.
// Header/Footer/Carrinho NÃO ficam mais aqui — foram para o layout do grupo
// (site), porque nem toda página do site tem esses elementos (o Login, por
// exemplo, é uma tela cheia sem menu).
export default function RootLayout({ children }) {
  return (
    <html lang="pt-br">
      <body>
        <CartProvider>{children}</CartProvider>
        <ChatWidget />
      </body>
    </html>
  );
}

