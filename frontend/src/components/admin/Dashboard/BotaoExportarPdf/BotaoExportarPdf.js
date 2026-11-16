"use client";

import "./BotaoExportarPdf.css";

export default function BotaoExportarPdf() {
  async function exportar() {
    // 1) Trava a largura do conteúdo num tamanho que cabe na página A4.
    //    Isso faz os gráficos se redesenharem com a largura certa.
    document.body.classList.add("admin-imprimindo");

    // 2) Espera meio segundo para os gráficos terminarem de se redesenhar.
    await new Promise((resolve) => setTimeout(resolve, 500));

    // 3) Troca o título da aba (vira o nome do arquivo PDF) e imprime.
    const tituloOriginal = document.title;
    const hoje = new Date().toLocaleDateString("pt-BR").replaceAll("/", "-");
    document.title = `Relatorio-Delicias-da-Tuty-${hoje}`;

    window.print();

    // 4) Depois da impressão, devolve tudo ao normal.
    document.title = tituloOriginal;
    document.body.classList.remove("admin-imprimindo");
  }

  return (
    <div className="admin-exportar">
      <button type="button" className="admin-exportar-botao" onClick={exportar}>
        <i className="bi bi-file-earmark-pdf"></i> Exportar pdf
      </button>
    </div>
  );
}
