"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import "./formlocal.css";

const camposIniciais = {
  nome: "",
  cep: "",
  bairro: "",
  endereco: "",
  numero: "",
  complemento: "",
  telefone: "",
};

export default function FormLocalPage() {
  const router = useRouter();
  const [dados, setDados] = useState(camposIniciais);

  function aoMudarCampo(campo, valor) {
    setDados((d) => ({ ...d, [campo]: valor }));
  }

  function aoEnviar(e) {
    e.preventDefault();

    if (!dados.nome || !dados.cep || !dados.endereco || !dados.numero || !dados.telefone) {
      alert("Por favor, preencha os campos obrigatórios do endereço.");
      return;
    }

    localStorage.setItem("dadosEntrega", JSON.stringify(dados));
    router.push("/pagamento");
  }

  return (
    <div className="formlocal-page">
      <div className="container">
        <div className="form-image">
          <img src="/img/logo_grande_branco.png" alt="" />
        </div>

        <div className="form">
          <h2>Check-out</h2>
          <form onSubmit={aoEnviar}>
            <label htmlFor="nome">Nome:</label>
            <input
              type="text"
              id="nome"
              placeholder="Nome"
              value={dados.nome}
              onChange={(e) => aoMudarCampo("nome", e.target.value)}
              required
            />

            <label htmlFor="cep">CEP:</label>
            <input
              type="text"
              id="cep"
              placeholder="CEP"
              value={dados.cep}
              onChange={(e) => aoMudarCampo("cep", e.target.value)}
              required
            />

            <label htmlFor="bairro">Bairro:</label>
            <input
              type="text"
              id="bairro"
              placeholder="Bairro"
              value={dados.bairro}
              onChange={(e) => aoMudarCampo("bairro", e.target.value)}
              required
            />

            <label>Endereço e Número:</label>
            <div className="endereco-container">
              <input
                type="text"
                id="endereco"
                placeholder="Endereço"
                value={dados.endereco}
                onChange={(e) => aoMudarCampo("endereco", e.target.value)}
                required
              />
              <input
                type="text"
                id="numero"
                placeholder="Nº"
                value={dados.numero}
                onChange={(e) => aoMudarCampo("numero", e.target.value)}
                required
              />
            </div>

            <label htmlFor="complemento">Complemento:</label>
            <input
              type="text"
              id="complemento"
              placeholder="Complemento"
              value={dados.complemento}
              onChange={(e) => aoMudarCampo("complemento", e.target.value)}
            />

            <label htmlFor="telefone">Número para contato:</label>
            <input
              type="tel"
              id="telefone"
              placeholder="(XX) XXXXX-XXXX"
              value={dados.telefone}
              onChange={(e) => aoMudarCampo("telefone", e.target.value)}
              required
            />

            <button type="submit">Enviar</button>
          </form>
        </div>
      </div>
    </div>
  );
}
