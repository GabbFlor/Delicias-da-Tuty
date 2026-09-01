// No JS original, "editar" trocava o <p> por um <input> na unha (replaceWith).
// Em React isso vira só: um booleano "editando" que decide se renderiza
// <p> ou <input>, sem tocar no DOM manualmente.
export default function CampoEditavel({ valor, editando, onChange }) {
  if (!editando) return <p>{valor}</p>;
  return <input type="text" value={valor} onChange={(e) => onChange(e.target.value)} />;
}
