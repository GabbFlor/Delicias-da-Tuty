"use client";

import { useState } from "react";
import { useSearchParams } from "next/navigation";
import { login, registrar, desafioMfa, recuperarComCodigo, limparDadosLocais } from "@/lib/api";
import "./login.css";

export default function LoginContent() {
  const searchParams = useSearchParams();
  const modoInicial = searchParams.get("modo") === "cadastro" ? "cadastro" : "entrar";

  const [modo, setModo] = useState(modoInicial);
  const [senha, setSenha] = useState("");
  const [confirmar, setConfirmar] = useState("");
  const [msgSenha, setMsgSenha] = useState("");
  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(false);
  const [mfaToken, setMfaToken] = useState(null);
  const [emailMfa, setEmailMfa] = useState("");
  const [codigoMfa, setCodigoMfa] = useState("");
  const [usandoRecuperacao, setUsandoRecuperacao] = useState(false);

  function aoDigitarConfirmar(valor) {
    setConfirmar(valor);
    if (!valor) {
      setMsgSenha("");
    } else if (senha === valor) {
      setMsgSenha("Senhas iguais!");
    } else {
      setMsgSenha("Senhas diferentes!");
    }
  }

  // Se OUTRA pessoa estava logada neste navegador, apaga os dados dela
  // (carrinho, favoritos, pedidos...) antes de entrar com a nova conta.
  // Se ninguém estava logado, mantém o carrinho do visitante: ele vai para a conta ao entrar.
  function limparSeTrocouDeUsuario(email) {
    try {
      const anterior = JSON.parse(localStorage.getItem("usuarioLogado") || "null");
      if (anterior && anterior.email !== email) limparDadosLocais();
    } catch {
      limparDadosLocais();
    }
  }

  // Guarda os dados que as telas leem em "usuarioLogado" e vai para a página certa.
  // "extras" traz nome, CPF e telefone, que só temos logo após o cadastro.
  function finalizar(email, sessao, extras = {}) {
    try {
      localStorage.setItem(
        "usuarioLogado",
        JSON.stringify({ email, role: sessao.role, ...extras })
      );
    } catch {}

    // "next" só é aceito se for um caminho interno (começa com "/" e não com "//")
    const next = searchParams.get("next");
    const destinoSeguro = next && next.startsWith("/") && !next.startsWith("//");
    const destino = destinoSeguro ? next : sessao.role === "ADMIN" ? "/admin" : "/usuario";

    // Recarrega a página inteira para nenhum dado do usuário anterior ficar na memória
    window.location.assign(destino);
  }

  function mensagemDeErro(err, padrao) {
    if (err.status === 401) {
      if (mfaToken) return usandoRecuperacao ? "Código de recuperação inválido." : "Código incorreto.";
      return "E-mail ou senha incorretos.";
    }
    if (err.status === 409) return "Já existe um usuário com esse e-mail ou CPF.";
    if (err.status === 429) return err.message || "Muitas tentativas. Aguarde alguns minutos.";
    if (err.status === 0) return err.message;
    return err.message || padrao;
  }

  function alternarRecuperacao() {
    setUsandoRecuperacao((v) => !v);
    setCodigoMfa("");
    setErro("");
  }

  function voltarParaEmail() {
    setMfaToken(null);
    setEmailMfa("");
    setCodigoMfa("");
    setUsandoRecuperacao(false);
    setErro("");
  }

  async function aoEnviarSignIn(e) {
    e.preventDefault();
    setErro("");
    setCarregando(true);
    try {
      // 2ª etapa: código do aplicativo autenticador ou código de recuperação
      if (mfaToken) {
        const codigo = codigoMfa.trim();
        const sessao = usandoRecuperacao
          ? await recuperarComCodigo(mfaToken, codigo.toUpperCase())
          : await desafioMfa(mfaToken, codigo);
        finalizar(emailMfa, sessao);
        return;
      }

      // 1ª etapa: e-mail e senha
      const email = e.target.email.value.trim();
      limparSeTrocouDeUsuario(email);
      const resultado = await login(email, e.target.senha.value);
      if (resultado.mfaRequired) {
        setEmailMfa(email);
        setMfaToken(resultado.mfaToken);
        return;
      }
      finalizar(email, resultado);
    } catch (err) {
      setErro(mensagemDeErro(err, "Não foi possível entrar."));
    } finally {
      setCarregando(false);
    }
  }

  async function aoEnviarSignUp(e) {
    e.preventDefault();
    setErro("");
    if (senha !== confirmar) {
      setMsgSenha("Senhas diferentes!");
      return;
    }
    setCarregando(true);
    try {
      const email = e.target.email.value.trim();
      const nome = e.target.nome.value.trim();
      const cpf = e.target.cpf.value.trim();
      const telefone = e.target.telefone.value.trim();

      limparSeTrocouDeUsuario(email);
      const sessao = await registrar({ name: nome, cpf, phone: telefone, email, password: senha });
      finalizar(email, sessao, { nome, cpf, telefone });
    } catch (err) {
      setErro(mensagemDeErro(err, "Não foi possível cadastrar."));
    } finally {
      setCarregando(false);
    }
  }

  return (
    <div className={`login-page ${modo === "cadastro" ? "modo-cadastro" : ""}`}>
      <img src="/img/logo_grande_branco.png" className="logoLogin" alt="Delícias da Tuty" />

      <div className="container">
        <div className="botaoForm">
          <div className="btnCor"></div>
          <button type="button" id="btnSignIn" onClick={() => { setModo("entrar"); setErro(""); }}>
            Sign in
          </button>
          <button type="button" id="btnSignUp" onClick={() => { setModo("cadastro"); setErro(""); }}>
            Sign Up
          </button>
        </div>

        <form id="signIn" onSubmit={aoEnviarSignIn}>
          {mfaToken ? (
            <>
              <input
                type="text"
                inputMode={usandoRecuperacao ? "text" : "numeric"}
                autoCapitalize={usandoRecuperacao ? "characters" : "off"}
                autoComplete="one-time-code"
                maxLength={usandoRecuperacao ? 9 : 6}
                placeholder={usandoRecuperacao ? "Código de recuperação (XXXX-XXXX)" : "Código do aplicativo (6 dígitos)"}
                value={codigoMfa}
                onChange={(e) => setCodigoMfa(e.target.value)}
                required
              />
              <button type="button" className="linkRecuperacao" onClick={alternarRecuperacao}>
                {usandoRecuperacao ? "Usar o aplicativo autenticador" : "Perdi o celular"}
              </button>
              <button type="button" className="linkRecuperacao" onClick={voltarParaEmail}>
                Entrar com outra conta
              </button>
            </>
          ) : (
            <>
              <input type="email" name="email" placeholder="E-mail" required />
              <i className="fa-solid fa-envelope iEmail" style={{ color: "#9e5e5b" }}></i>

              <input type="password" name="senha" placeholder="Senha" required />
              <i className="fa-solid fa-lock iPass" style={{ color: "#9e5e5b" }}></i>
            </>
          )}

          <div className="divCheck">
            <input type="checkbox" />
            <span>Lembrar senha</span>
          </div>

          {modo === "entrar" && erro && <p style={{ color: "#8a3b3b", fontSize: 14 }}>{erro}</p>}

          <button type="submit" disabled={carregando}>
            {carregando ? "Aguarde..." : mfaToken ? "Confirmar código" : "Sign In"}
          </button>
        </form>

        <form id="signUp" onSubmit={aoEnviarSignUp}>
          <input type="text" name="nome" placeholder="Nome completo" required />
          <input type="text" name="cpf" placeholder="CPF" required />
          <input type="tel" name="telefone" placeholder="Telefone com DDD" required />

          <input type="email" name="email" placeholder="E-mail" required />
          <i className="fa-solid fa-envelope iEmail" style={{ color: "#9e5e5b" }}></i>

          <input
            type="password"
            placeholder="Senha"
            id="senha"
            value={senha}
            onChange={(e) => setSenha(e.target.value)}
            required
          />
          <i className="fa-solid fa-lock iPass" style={{ color: "#9e5e5b" }}></i>

          <input
            type="password"
            placeholder="Confirme Sua Senha"
            id="confirmar"
            value={confirmar}
            onChange={(e) => aoDigitarConfirmar(e.target.value)}
            required
          />
          <i className="fa-solid fa-lock iPass2" style={{ color: "#9e5e5b" }}></i>
          <p id="msg">{msgSenha}</p>

          {modo === "cadastro" && erro && <p style={{ color: "#8a3b3b", fontSize: 14 }}>{erro}</p>}

          <button type="submit" disabled={carregando}>
            {carregando ? "Aguarde..." : "Sign Up"}
          </button>
        </form>
      </div>
    </div>
  );
}