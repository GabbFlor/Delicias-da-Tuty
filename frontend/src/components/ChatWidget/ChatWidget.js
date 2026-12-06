"use client";
import { useEffect, useRef, useState } from "react";
import "./ChatWidget.css";

// Endereço da Little Tuty (a API do chatbot).
// No servidor fica "/api/chat" (o nginx encaminha para o chatbot).
// No computador, vem do arquivo .env.local (NEXT_PUBLIC_CHAT_URL).

const CHAT_URL = process.env.NEXT_PUBLIC_CHAT_URL || "/chatbot/api/chat";
const CHAVE_SESSAO = "littletuty_session_id";
const LIMITE_CARACTERES = 1000;
const TEMPO_LIMITE_MS = 60000;

const BOAS_VINDAS =
  "Oi! Eu sou a Little Tuty 🧁 Posso te ajudar com o cardápio, os preços e as informações da loja. O que você gostaria de saber?";
const ERRO_CONEXAO =
  "Ops, não consegui falar com a Little Tuty agora. Tente de novo em instantes. 💕";
const ERRO_422 = "Não consegui entender sua mensagem. Pode escrever de novo?";

// Gera um id único para a conversa deste visitante.
function gerarId() {
  if (typeof crypto !== "undefined" && crypto.randomUUID) {
    return crypto.randomUUID();
  }
  return `s-${Date.now()}-${Math.random().toString(36).slice(2, 10)}`;
}

// Usa sempre o mesmo id neste navegador, para a Little Tuty lembrar da conversa.
function pegarSessionId() {
  try {
    let id = localStorage.getItem(CHAVE_SESSAO);
    if (!id) {
      id = gerarId();
      localStorage.setItem(CHAVE_SESSAO, id);
    }
    return id;
  } catch {
    // aba anônima ou armazenamento bloqueado: id só para esta visita
    return gerarId();
  }
}

// Transforma **texto** em negrito sem usar HTML (seguro contra injeção de código).
function TextoFormatado({ texto }) {
  const partes = String(texto).split(/\*\*(.+?)\*\*/g);
  return partes.map((parte, i) =>
    i % 2 === 1 ? <strong key={i}>{parte}</strong> : parte
  );
}

export default function ChatWidget() {
  const [aberto, setAberto] = useState(false);
  const [mensagens, setMensagens] = useState([{ autor: "tuty", texto: BOAS_VINDAS }]);
  const [texto, setTexto] = useState("");
  const [carregando, setCarregando] = useState(false);
  const sessionId = useRef(null);
  const fimDaLista = useRef(null);
  const campoTexto = useRef(null);

  // rola até a última mensagem sempre que chega uma nova
  useEffect(() => {
    fimDaLista.current?.scrollIntoView({ behavior: "smooth" });
  }, [mensagens, carregando, aberto]);

  // ao abrir o chat, o cursor já vai para o campo de texto
  useEffect(() => {
    if (aberto) campoTexto.current?.focus();
  }, [aberto]);

  // tecla Esc fecha o chat
  useEffect(() => {
    if (!aberto) return;
    function aoApertarTecla(evento) {
      if (evento.key === "Escape") setAberto(false);
    }
    window.addEventListener("keydown", aoApertarTecla);
    return () => window.removeEventListener("keydown", aoApertarTecla);
  }, [aberto]);

  function adicionarMensagem(autor, conteudo, erro = false) {
    setMensagens((lista) => [...lista, { autor, texto: conteudo, erro }]);
  }

  async function enviar(evento) {
    evento.preventDefault();
    const mensagem = texto.trim();
    if (!mensagem || carregando) return;

    if (!sessionId.current) sessionId.current = pegarSessionId();

    adicionarMensagem("cliente", mensagem);
    setTexto("");
    setCarregando(true);

    const controle = new AbortController();
    const relogio = setTimeout(() => controle.abort(), TEMPO_LIMITE_MS);

    try {
      const resposta = await fetch(CHAT_URL, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ session_id: sessionId.current, message: mensagem }),
        signal: controle.signal,
      });
      const dados = await resposta.json().catch(() => ({}));

      if (resposta.ok && dados.reply) {
        adicionarMensagem("tuty", dados.reply);
      } else {
        let erro = ERRO_CONEXAO;
        if (resposta.status === 422) erro = ERRO_422;
        else if (typeof dados.detail === "string") erro = dados.detail; // o 502 já vem com texto amigável
        adicionarMensagem("tuty", erro, true);
        setTexto(mensagem); // devolve o texto para o cliente não perder o que escreveu
      }
    } catch {
      adicionarMensagem("tuty", ERRO_CONEXAO, true);
      setTexto(mensagem);
    } finally {
      clearTimeout(relogio);
      setCarregando(false);
      campoTexto.current?.focus();
    }
  }

  return (
    <>
      {aberto && (
        <section className="chat-janela" role="dialog" aria-label="Chat com a Little Tuty">
          <header className="chat-cabecalho">
            <div className="chat-identidade">
              <span className="chat-avatar" aria-hidden="true">
                <i className="bi bi-chat-heart-fill"></i>
              </span>
              <div>
                <h2>Little Tuty</h2>
                <p>Assistente da Delícias da Tuty</p>
              </div>
            </div>
            <button
              type="button"
              className="chat-fechar"
              onClick={() => setAberto(false)}
              aria-label="Fechar chat"
            >
              <i className="bi bi-x-lg"></i>
            </button>
          </header>

          <div className="chat-mensagens" aria-live="polite">
            {mensagens.map((m, i) => (
              <div key={i} className={`chat-bolha ${m.autor}${m.erro ? " erro" : ""}`}>
                <TextoFormatado texto={m.texto} />
              </div>
            ))}
            {carregando && (
              <div className="chat-bolha tuty digitando">
                Little Tuty está digitando
                <span className="chat-pontos" aria-hidden="true">
                  <span>.</span>
                  <span>.</span>
                  <span>.</span>
                </span>
              </div>
            )}
            <div ref={fimDaLista} />
          </div>

          <form className="chat-entrada" onSubmit={enviar}>
            <input
              ref={campoTexto}
              type="text"
              value={texto}
              onChange={(e) => setTexto(e.target.value)}
              maxLength={LIMITE_CARACTERES}
              placeholder="Escreva sua mensagem..."
              aria-label="Sua mensagem"
            />
            <button
              type="submit"
              disabled={carregando || !texto.trim()}
              aria-label="Enviar mensagem"
            >
              <i className="bi bi-send-fill"></i>
            </button>
          </form>
        </section>
      )}

      <button
        type="button"
        className={`chat-botao${aberto ? " aberto" : ""}`}
        onClick={() => setAberto((estado) => !estado)}
        aria-label={aberto ? "Fechar chat" : "Abrir chat com a Little Tuty"}
      >
        <i className={`bi ${aberto ? "bi-x-lg" : "bi-chat-heart-fill"}`}></i>
      </button>
    </>
  );
}
