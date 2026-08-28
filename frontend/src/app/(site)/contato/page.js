"use client";

import { useState } from "react";
import "./contato.css";

export default function ContatoPage() {
  const [enviado, setEnviado] = useState(false);
  const [nome, setNome] = useState("");
  const [msgRetorno, setMsgRetorno] = useState("");

  function aoEnviar(e) {
    e.preventDefault();
    const email = e.target.email.value;
    const telefone = e.target.telefone.value;

    if (!email && !telefone) {
      alert("Por favor, informe um e-mail ou telefone para que possamos entrar em contato com você.");
      return;
    }

    setMsgRetorno(`${nome}, obrigada por nos escrever! Vamos analisar com carinho suas considerações e logo entraremos em contato.`);
    setEnviado(true);
  }

  return (
    <div className="contato-page">
      <main>
        <ul className="contatos-titulo">
          <li className="contatos-item">Contato</li>
        </ul>

        {enviado && (
          <div id="formRetorno" className="divRetorno" style={{ display: "block" }}>
            <p id="textoRetorno" className="texto-contatos">
              {msgRetorno}
            </p>
          </div>
        )}

        {!enviado && (
          <div id="formulario">
            <p className="texto-contatos">
              Será um prazer te atender e oferecer o conforto que você merece. Aqui, cada detalhe é pensado para que
              você se sinta em casa com o mesmo carinho de um doce feito à mão.
              <br />
              <br />
              Fale com a gente pelo Instagram, WhatsApp ou envie sua dúvida aqui pelo formulário. Vai ser um prazer
              te atender. Estamos à disposição para te ajudar e adoçar ainda mais o seu dia :)
            </p>

            <form id="frmContato" onSubmit={aoEnviar}>
              <fieldset>
                <legend>Dados Pessoais</legend>

                <label htmlFor="nome">Nome Completo</label>
                <input
                  type="text"
                  id="nome"
                  name="nome"
                  className="input-padrao"
                  required
                  placeholder="Digite seu nome aqui"
                  value={nome}
                  onChange={(e) => setNome(e.target.value)}
                />

                <label htmlFor="email">Email</label>
                <input type="email" id="email" name="email" className="input-padrao" placeholder="seuemail@gmail.com" />

                <label htmlFor="telefone">Telefone</label>
                <input type="tel" id="telefone" name="telefone" className="input-padrao" placeholder="(xx)xxxx-xxxx" />

                <label htmlFor="mensagem">Mensagem</label>
                <textarea id="mensagem" name="mensagem" cols="70" rows="10" className="input-padrao" placeholder="Digite sua Mensagem"></textarea>

                <label>
                  Como prefere o nosso contato?
                  <input type="radio" name="contato" /> E-Mail
                  <input type="radio" name="contato" /> Telefone
                  <input type="radio" name="contato" /> WhatsApp
                </label>
                <br />
                <br />
                <label>Qual o motivo do seu contato?</label>
                <select defaultValue="">
                  <option value="">Selecione</option>
                  <option>Dúvida</option>
                  <option>Sugestão</option>
                  <option>Reclamação</option>
                </select>
              </fieldset>

              <label className="chk">
                <input type="checkbox" name="novidades" />
                Gostaria de receber nossas novidades e lançamentos por E-mail?
              </label>

              <input type="submit" value="Enviar" id="enviar" className="enviar" />
            </form>
          </div>
        )}
      </main>
    </div>
  );
}
