import Link from "next/link";
import "./Footer.css";

export default function Footer() {
  return (
    <footer>
      <div className="logo_rodape">
        <img src="/img/logo_redonda-cortada.png" alt="Delícias da Tuty" />
      </div>

      <div className="conteudo_footer">
        <nav className="footer_menu">
          <Link href="/sobrenos">Sobre</Link>
          <Link href="/contato">Contato</Link>
        </nav>

        <div className="social_icons">
          <a href="mailto:rota_gastronomica@gamil.com">
            <i className="bi bi-envelope-fill"></i>
          </a>
          <a href="https://instagram.com/delicias.da.tuty" target="_blank" rel="noreferrer">
            <i className="bi bi-instagram"></i>
          </a>
          <a href="https://wa.me/5511971187204" target="_blank" rel="noreferrer">
            <i className="bi bi-whatsapp"></i>
          </a>
        </div>

        <span className="copyright">Copyright &copy; Delícias da Tuty 2025</span>
      </div>
    </footer>
  );
}
