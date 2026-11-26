"use client";

import { useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { login, registrar, desafioMfa } from "@/lib/api";
import "./login.css";

export default function LoginContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const modoInicial = searchParams.get("modo") === "cadastro" ? "cadastro" : "entrar";

  const [modo, setModo] = useState(modoInicial);
  const [senha, setSenha] = useState("");
  const [confirmar, setConfirmar] = useState("");
  const [msgSenha, setMsgSenha] = useState("");
  const [erro, setErro] = useState("");
  const [carregando, setCarregando] = useState(false);
  const [mfaToken, setMfaToken] = useState(null);
  const [codigoMfa, setCodigoMfa] = useState("");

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

  // guarda o e-mail para as telas que já leem "usuarioLogado" e vai para a página certa
  function finalizar(email, sessao) {
    try {
      localStorage.setItem("usuarioLogado", JSON.stringify({ email, role: sessao.role }));
    } catch {}
    router.push(sessao.role === "ADMIN" ? "/admin" : "/usuario");
  }

  function mensagemDeErro(err, padrao) {
    if (err.status === 401) return "E-mail ou senha incorretos.";
    if (err.status === 409) return "Já existe um usuário com esse e-mail ou CPF.";
    if (err.status === 429) return err.message || "Muitas tentativas. Aguarde alguns minutos.";
    if (err.status === 0) return err.message;
    return err.message || padrao;
  }

  async function aoEnviarSignIn(e) {
    e.preventDefault();
    setErro("");
    setCarregando(true);
    try {
      if (mfaToken) {
        const sessao = await desafioMfa(mfaToken, codigoMfa.trim());
        finalizar(e.target.dataset.email || "", sessao);
        return;
      }
      const email = e.target.email.value.trim();
      const resultado = await login(email, e.target.senha.value);
      if (resultado.mfaRequired) {
        e.target.dataset.email = email;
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
      const sessao = await registrar({
        name: e.target.nome.value.trim(),
        cpf: e.target.cpf.value.trim(),
        phone: e.target.telefone.value.trim(),
        email,
        password: senha,
      });
      finalizar(email, sessao);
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
                inputMode="numeric"
                maxLength={6}
                placeholder="Código do aplicativo (6 dígitos)"
                value={codigoMfa}
                onChange={(e) => setCodigoMfa(e.target.value)}
                required
              />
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