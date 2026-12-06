export const TIPOS = [
  { valor: "TRUFFLE", nome: "Trufa" },
  { valor: "BRIGADEIRO", nome: "Brigadeiro" },
  { valor: "BROWNIE", nome: "Brownie" },
  { valor: "HONEY_BREAD", nome: "Pão de mel" },
  { valor: "ITALIAN_STRAW", nome: "Palha italiana" },
  { valor: "CAKE", nome: "Bolo" },
  { valor: "POT_CAKE", nome: "Bolo de pote" },
  { valor: "SWEET_PIE", nome: "Torta doce" },
  { valor: "SAVORY_PIE", nome: "Torta salgada" },
  { valor: "EMPADA", nome: "Empada" },
];

export function nomeDoTipo(valor) {
  return TIPOS.find((t) => t.valor === valor)?.nome || valor;
}