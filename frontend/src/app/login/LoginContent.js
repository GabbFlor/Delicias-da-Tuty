"use client";

import { useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import "./login.css";

// Auth "de mentira": como ainda não existe backend, só simulamos o login/cadastro
// salvando um usuário no localStorage. Quando o backend chegar, é só trocar
// essas duas funções (aoEnviarSignIn/aoEnviarSignUp) por chamadas fetch/API reais —
// o resto da tela (JSX e CSS) não precisa mudar.
export default function LoginContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const modoInicial = searchParams.get("modo") === "cadastro" ? "cadastro" : "entrar";

  const [modo, setModo] = useState(modoInicial);
  const [senha, setSenha] = useState("");
  const [confirmar, setConfirmar] = useState("");
  const [msgSenha, setMsgSenha] = useState("");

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

  function aoEnviarSignIn(e) {
    e.preventDefault();
    const email = e.target.email.value;
    localStorage.setItem("usuarioLogado", JSON.stringify({ email }));
    router.push("/usuario");
  }

  function aoEnviarSignUp(e) {
    e.preventDefault();
    if (senha !== confirmar) {
      setMsgSenha("Senhas diferentes!");
      return;
    }
    const email = e.target.email.value;
    localStorage.setItem("usuarioLogado", JSON.stringify({ email }));
    router.push("/usuario");
  }

  return (
    <div className={`login-page ${modo === "cadastro" ? "modo-cadastro" : ""}`}>
      <img src="/img/logo_grande_branco.png" className="logoLogin" alt="Delícias da Tuty" />

      <div className="container">
        <div className="botaoForm">
          <div className="btnCor"></div>
          <button type="button" id="btnSignIn" onClick={() => setModo("entrar")}>
            Sign in
          </button>
          <button type="button" id="btnSignUp" onClick={() => setModo("cadastro")}>
            Sign Up
          </button>
        </div>

        <form id="signIn" onSubmit={aoEnviarSignIn}>
          <input type="email" name="email" placeholder="E-mail" required />
          <i className="fa-solid fa-envelope iEmail" style={{ color: "#9e5e5b" }}></i>

          <input type="password" name="senha" placeholder="Senha" required />
          <i className="fa-solid fa-lock iPass" style={{ color: "#9e5e5b" }}></i>

          <div className="divCheck">
            <input type="checkbox" />
            <span>Lembrar senha</span>
          </div>

          <button type="submit">Sign In</button>
        </form>

        <form id="signUp" onSubmit={aoEnviarSignUp}>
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

          <button type="submit">Sign Up</button>
        </form>
      </div>
    </div>
  );
}
