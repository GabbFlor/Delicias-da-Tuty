// Converte o produto que vem do back para o formato que o site já usa.
const TIPOS_SALGADOS = ["SAVORY_PIE", "EMPADA"];

// Uma imagem por categoria. Troque pelos arquivos que existem em public/img.
const IMAGEM_PADRAO = "/img/logo_redonda-cortada.png";
const IMAGENS = {
  BRIGADEIRO: "/img/brigadeiro.jpg",
  TRUFFLE: "/img/trufa.png",
  ITALIAN_STRAW: "/img/palhaSemFundo.png",
  HONEY_BREAD: "/img/paoSemFundo.png",
  BROWNIE: "/img/brownie.png",
  POT_CAKE: "/img/boloDePote.png",
  CAKE: "/img/bolo_cadastro.png",
  SWEET_PIE: "/img/tortaMorango.png",
  SAVORY_PIE: "/img/tortaFrango.png",
  EMPADA: "/img/quiche.png", // provisório: não há foto de empada
};

const NOMES_TIPO = {
  SWEET_PIE: "Torta doce",
  CAKE: "Bolo",
  TRUFFLE: "Trufa",
  ITALIAN_STRAW: "Palha italiana",
  POT_CAKE: "Bolo de pote",
  BROWNIE: "Brownie",
  HONEY_BREAD: "Pão de mel",
  BRIGADEIRO: "Brigadeiro",
  SAVORY_PIE: "Torta salgada",
  EMPADA: "Empada",
};

function formatarPreco(valor) {
  return `R$${Number(valor).toFixed(2).replace(".", ",")}`;
}

export function produtoDaApi(p) {
  const nomeTipo = NOMES_TIPO[p.type] || "";
  return {
    id: p.id, // id real do back (texto), usado depois para criar o pedido
    titulo: nomeTipo ? `${nomeTipo} de ${p.name}` : p.name,
    descricao: p.description || "",
    preco: formatarPreco(p.value),
    valorNumerico: Number(p.value),
    imagem: p.imageUrl || IMAGENS[p.type] || IMAGEM_PADRAO,
    categoria: TIPOS_SALGADOS.includes(p.type) ? "salgado" : "doce",
    tipo: p.type,
    estoque: p.amount,
  };
}