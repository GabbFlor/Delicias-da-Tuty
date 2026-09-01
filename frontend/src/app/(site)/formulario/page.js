"use client";

import { useState } from "react";
import "./formulario.css";

const itensPedido = ["bolo", "torta", "brigadeiros", "salgados", "cupcakes", "doces"];

export default function FormularioPage() {
  const [enviado, setEnviado] = useState(false);
  const [nome, setNome] = useState("");

  function aoEnviar(e) {
    e.preventDefault();
    const email = e.target.email.value;
    const telefone = e.target.telefone.value;

    if (!email && !telefone) {
      alert("Por favor, informe um e-mail ou telefone para que possamos entrar em contato com você.");
      return;
    }

    setEnviado(true);
  }

  return (
    <div className="formulario-page">
      <main>
        <ul className="contatos-titulo">
          <li className="contatos-item">Formulário de Encomenda</li>
        </ul>

        {enviado && (
          <div id="formRetorno" className="divRetorno" style={{ display: "block" }}>
            <p id="textoRetorno" className="texto-contatos">
              {nome}, obrigada por nos escrever! Vamos analisar com carinho suas considerações e logo entraremos em
              contato.
            </p>
          </div>
        )}

        {!enviado && (
          <div id="formulario">
            <p className="texto-formulario">
              Faça sua encomenda com carinho e sabor!
              <br />
              Aqui na Delícias da Tuty, tudo é feito sob medida para tornar sua comemoração ainda mais especial! Para
              garantir que tudo saia do jeitinho que você imaginou, pedimos que preencha o formulário abaixo com o
              máximo de detalhes possível. Assim que recebermos sua solicitação, entraremos em contato para
              confirmar os detalhes, prazos, formas de pagamento e entrega.
              <br />
              Pedimos pelo menos 3 dias de antecedência para encomendas simples e 7 dias para bolos temáticos ou
              grandes volumes.
              <br />
              Vamos adoçar a sua festa?
            </p>

            <form id="frmContato" onSubmit={aoEnviar}>
              <fieldset>
                <legend>Informações da Encomenda</legend>
                <h3>Informações do Cliente</h3>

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

                <div className="alinhamento">
                  <label htmlFor="telefone">
                    Telefone
                    <input type="tel" id="telefone" name="telefone" className="input-padrao" placeholder="(xx)xxxx-xxxx" />
                  </label>

                  <label htmlFor="data">
                    Data do Evento
                    <input type="date" id="data" name="data-evento" className="input-padrao" required />
                  </label>
                </div>

                <label htmlFor="endereco">Endereço</label>
                <input type="text" id="endereco" name="endereco" className="input-padrao" required placeholder="Ex.: Rua xxxxxx xxxxxxx" />

                <label htmlFor="detalhes">
                  <h3>Detalhes do Pedido</h3>
                </label>

                <div className="checkbox-grid">
                  {itensPedido.map((item) => (
                    <label className="check-label" key={item}>
                      <input type="checkbox" name={item} /> {item[0].toUpperCase() + item.slice(1)}
                    </label>
                  ))}
                </div>

                <label htmlFor="descricao">Descrição</label>
                <textarea id="descricao" name="descricao" cols="70" rows="10" className="input-padrao" placeholder="Sabores, temas, recheios, cores, etc." />

                <div className="alinhamento">
                  <label htmlFor="quantidade">
                    Quantidade:
                    <input type="number" name="quantidade" min="0" className="input-padrao" placeholder="Ex.: 100" />
                  </label>
                  <label htmlFor="peso">
                    Peso do bolo/torta (em kg):
                    <input type="text" name="peso" placeholder="Ex: 2,5 kg" className="input-padrao" />
                  </label>
                  <label htmlFor="convidados">
                    N° estimado de convidados:
                    <input type="number" name="convidados" min="1" className="input-padrao" placeholder="Ex.: 50" />
                  </label>
                </div>

                <label htmlFor="restricoes">Restrições alimentares:</label>
                <input type="text" name="restricoes" placeholder="Ex: sem lactose, sem glúten..." className="input-padrao" />

                <label>Entrega ou Retirada?</label>
                <select defaultValue="">
                  <option value="">Selecione</option>
                  <option>Retirada</option>
                  <option>Entrega no endereço informado</option>
                </select>

                <legend>Observações adicionais:</legend>
                <textarea name="observacoes" rows="4" placeholder="Nome no bolo, horário desejado, embalagens, etc." />
              </fieldset>

              <input type="submit" value="Enviar" id="enviar" className="enviar" />
            </form>
          </div>
        )}
      </main>
    </div>
  );
}
