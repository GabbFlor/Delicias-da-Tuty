import Header from "@/components/Header/Header";
import Footer from "@/components/Footer/Footer";
import CartModal from "@/components/CartModal/CartModal";
import ChatWidget from "@/components/ChatWidget/ChatWidget";

// Esse layout é aplicado só às rotas dentro da pasta (site) — o "(site)" no
// nome da pasta não aparece na URL, ele só serve para agrupar as páginas
// que compartilham Header/Footer/Carrinho (Home, Produtos, etc).
// A página de Login, por exemplo, fica FORA desse grupo e não recebe
// Header/Footer, exatamente como no HTML original.
export default function SiteLayout({ children }) {
  return (
    <>
      <Header />
      {children}
      <Footer />
      <CartModal />
      <ChatWidget />
    </>
  );
}
