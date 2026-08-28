import "./ProductModal.css";

export default function ProductModal({ produto, onFechar }) {
  if (!produto) return null;

  return (
    <div className="modal">
      <div className="modal-content">
        <span className="fechar" onClick={onFechar}>
          &times;
        </span>
        <img className="modal-produto-img" src={produto.imagem} alt={produto.titulo} />
        <h2>{produto.titulo}</h2>
        <p>{produto.descricao}</p>
        <span className="preco">{produto.preco}</span>
      </div>
    </div>
  );
}
