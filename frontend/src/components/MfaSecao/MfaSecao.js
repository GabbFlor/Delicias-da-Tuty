"use client";

import { useState } from "react";
import { mfaIniciar, mfaConfirmar, mfaDesativar } from "@/lib/api";
import "./MfaSecao.css";

// O QRCode pode vir como imagem (data URI / base64) ou como link otpauth://
function fonteDaImagem(qr) {
  if (!qr || qr.startsWith("otpauth:")) return null;
  return qr.startsWith("data:image") ? qr : `data:image/png;base64,${qr}`;
}

function chaveManual(qr) {
  try {
    return new URL(qr).searchParams.get("secret");
  } catch {
    return null;
  }
}

export default function MfaSecao() {
  // etapas: inicio | qr | codigos | ativo | desativar
  const [etapa, setEtapa] = useState("inicio");
  const [qr, setQr] = useState("");
  const [codigo, setCodigo] = useState("");
  const [codigosRecuperacao, setCodigosRecuperacao] = useState([]);
  const [salvei, setSalvei] = useState(false);
  const [erro, setErro] = useState("");
  const [msg, setMsg] = useState("");
  const [carregando, setCarregando] = useState(false);

  async function iniciar() {
    setErro("");
    setMsg("");
    setCarregando(true);
    try {
      const resp = (await mfaIniciar()) || {};
      // aceita o nome do campo com qualquer grafia que o back use
      setQr(resp.QRCode || resp.qrCode || resp.qrcode || resp.qr_code || resp.otpauthUrl || "");
      setCodigo("");
      setEtapa("qr");
    } catch (e) {
      if (e.status === 409) {
        setEtapa("ativo");
        setMsg("A verificação em duas etapas já está ativa na sua conta.");
      } else {
        setErro(
          e.status === 401 || e.status === 403
            ? "Sua sessão expirou. Saia e entre de novo para ativar."
            : `${e.message || "Não foi possível iniciar a ativação."} (erro ${e.status})`
        );
      }
    } finally {
      setCarregando(false);
    }
  }

  async function confirmar(e) {
    e.preventDefault();
    setErro("");
    setCarregando(true);
    try {
      const resp = await mfaConfirmar(codigo.trim());
      setCodigosRecuperacao(resp.recoveryCodes || []);
      setSalvei(false);
      setCodigo("");
      setEtapa("codigos");
    } catch (e2) {
      if (e2.status === 429) setErro(e2.message || "Muitas tentativas. Aguarde alguns minutos.");
      else setErro(e2.message || "Código incorreto. Confira o aplicativo e tente de novo.");
    } finally {
      setCarregando(false);
    }
  }

  async function desativar(e) {
    e.preventDefault();
    setErro("");
    const valor = codigo.trim();
    const ehTotp = /^\d{6}$/.test(valor);
    const ehRecuperacao = /^[A-Za-z0-9]{4}-[A-Za-z0-9]{4}$/.test(valor);
    if (!ehTotp && !ehRecuperacao) {
      setErro("Digite o código de 6 dígitos do aplicativo ou um código de recuperação (XXXX-XXXX).");
      return;
    }
    setCarregando(true);
    try {
      await mfaDesativar(ehTotp ? { code: valor } : { recoveryCode: valor.toUpperCase() });
      setCodigo("");
      setEtapa("inicio");
      setMsg("Verificação em duas etapas desativada.");
    } catch (e2) {
      if (e2.status === 429) setErro(e2.message || "Muitas tentativas. Aguarde alguns minutos.");
      else setErro(e2.message || "Código inválido.");
    } finally {
      setCarregando(false);
    }
  }

  function copiarCodigos() {
    navigator.clipboard?.writeText(codigosRecuperacao.join("\n"));
    setMsg("Códigos copiados.");
  }

  function baixarCodigos() {
    const blob = new Blob(
      ["Delícias da Tuty - códigos de recuperação (cada um vale uma vez)\n\n" + codigosRecuperacao.join("\n") + "\n"],
      { type: "text/plain" }
    );
    const url = URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = "codigos-de-recuperacao.txt";
    a.click();
    URL.revokeObjectURL(url);
  }

  const imagem = fonteDaImagem(qr);
  const chave = chaveManual(qr);

  return (
    <section className="mfa-secao">
      <h2>
        <i className="bi bi-shield-lock"></i> Segurança da conta
      </h2>
      <div className="mfa-card">
        {msg && <p className="mfa-msg">{msg}</p>}
        {erro && <p className="mfa-erro">{erro}</p>}

        {etapa === "inicio" && (
          <>
            <p>
              <strong>Verificação em duas etapas.</strong> Além da senha, você confirma o login com um
              código de 6 dígitos gerado por um aplicativo autenticador no celular.
            </p>
            <div className="mfa-acoes">
              <button type="button" className="mfa-btn" onClick={iniciar} disabled={carregando}>
                {carregando ? "Aguarde..." : "Ativar verificação em duas etapas"}
              </button>
              <button
                type="button"
                className="mfa-btn secundario"
                onClick={() => {
                  setMsg("");
                  setErro("");
                  setCodigo("");
                  setEtapa("desativar");
                }}
              >
                Desativar
              </button>
            </div>
          </>
        )}

        {etapa === "qr" && (
          <>
            <ol className="mfa-passos">
              <li>Abra o aplicativo autenticador (Google Authenticator, Microsoft Authenticator...) e adicione uma conta.</li>
              <li>Escaneie o QR code abaixo{chave ? " ou digite a chave manualmente" : ""}.</li>
              <li>Digite o código de 6 dígitos que o aplicativo mostrar.</li>
            </ol>

            {imagem && <img className="mfa-qr" src={imagem} alt="QR code para o aplicativo autenticador" />}
            {!imagem && chave && (
              <p className="mfa-chave">
                Chave: <code>{chave}</code>
              </p>
            )}
            {!imagem && !chave && <p className="mfa-erro">Não foi possível exibir o QR code. Tente de novo.</p>}

            <form onSubmit={confirmar} className="mfa-form">
              <input
                type="text"
                inputMode="numeric"
                maxLength={6}
                placeholder="Código de 6 dígitos"
                value={codigo}
                onChange={(e) => setCodigo(e.target.value.replace(/\D/g, ""))}
                required
              />
              <button type="submit" className="mfa-btn" disabled={carregando || codigo.length !== 6}>
                {carregando ? "Confirmando..." : "Confirmar e ativar"}
              </button>
              <button type="button" className="mfa-btn secundario" onClick={() => setEtapa("inicio")}>
                Cancelar
              </button>
            </form>
          </>
        )}

        {etapa === "codigos" && (
          <>
            <p>
              <strong>Verificação ativada!</strong> Guarde estes códigos de recuperação em um lugar seguro.
              Eles aparecem <strong>só agora</strong> e cada um vale uma vez. Servem para entrar se você perder o celular.
            </p>
            <ul className="mfa-codigos">
              {codigosRecuperacao.map((c) => (
                <li key={c}>{c}</li>
              ))}
            </ul>
            <div className="mfa-acoes">
              <button type="button" className="mfa-btn secundario" onClick={copiarCodigos}>
                Copiar
              </button>
              <button type="button" className="mfa-btn secundario" onClick={baixarCodigos}>
                Baixar .txt
              </button>
            </div>
            <label className="mfa-check">
              <input type="checkbox" checked={salvei} onChange={(e) => setSalvei(e.target.checked)} />
              Já guardei meus códigos
            </label>
            <button
              type="button"
              className="mfa-btn"
              disabled={!salvei}
              onClick={() => {
                setCodigosRecuperacao([]);
                setMsg("Verificação em duas etapas ativa. No próximo login, será pedido o código.");
                setEtapa("ativo");
              }}
            >
              Concluir
            </button>
          </>
        )}

        {etapa === "ativo" && (
          <div className="mfa-acoes">
            <button
              type="button"
              className="mfa-btn secundario"
              onClick={() => {
                setMsg("");
                setErro("");
                setCodigo("");
                setEtapa("desativar");
              }}
            >
              Desativar
            </button>
          </div>
        )}

        {etapa === "desativar" && (
          <form onSubmit={desativar} className="mfa-form">
            <p>Para desativar, digite o código de 6 dígitos do aplicativo ou um código de recuperação.</p>
            <input
              type="text"
              placeholder="000000 ou XXXX-XXXX"
              value={codigo}
              onChange={(e) => setCodigo(e.target.value)}
              required
            />
            <button type="submit" className="mfa-btn" disabled={carregando}>
              {carregando ? "Aguarde..." : "Desativar"}
            </button>
            <button type="button" className="mfa-btn secundario" onClick={() => setEtapa("inicio")}>
              Cancelar
            </button>
          </form>
        )}
      </div>
    </section>
  );
}