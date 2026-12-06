// Todas as chamadas ao back passam por aqui.
// Dentro do Docker, usa "/api" (o nginx encaminha). Com "npm run dev", vem do .env.local.
const API_URL = process.env.NEXT_PUBLIC_API_URL || "/api";
const CHAVE_SESSAO = "dt_sessao";

// dados que pertencem a quem está logado (não podem sobrar para o próximo usuário)
const CHAVES_LOCAIS = ["carrinho", "carrinhoImagens", "favoritos", "pedidos", "pedidoAtual", "dadosEntrega", "usuarioLogado"];

export class ApiError extends Error {
  constructor(status, message, details) {
    super(message);
    this.status = status;
    this.details = details;
  }
}

// ---------- Sessão ----------
export function salvarSessao({ token, expires_in, role }) {
  try {
    localStorage.setItem(
      CHAVE_SESSAO,
      JSON.stringify({ token, role, expiraEm: Date.now() + expires_in * 1000 })
    );
  } catch {}
}

export function lerSessao() {
  try {
    const bruto = localStorage.getItem(CHAVE_SESSAO);
    if (!bruto) return null;
    const sessao = JSON.parse(bruto);
    if (!sessao.token || Date.now() >= sessao.expiraEm) {
      localStorage.removeItem(CHAVE_SESSAO);
      return null;
    }
    return sessao;
  } catch {
    return null;
  }
}

export function limparSessao() {
  try {
    localStorage.removeItem(CHAVE_SESSAO);
  } catch {}
}

export function limparDadosLocais() {
  try {
    CHAVES_LOCAIS.forEach((k) => localStorage.removeItem(k));
  } catch {}
}

// ---------- Requisição base ----------
async function requisicao(caminho, { metodo = "GET", corpo, autenticado = false } = {}) {
  const ehArquivo = typeof FormData !== "undefined" && corpo instanceof FormData;
  const headers = ehArquivo ? {} : { "Content-Type": "application/json" };
  if (autenticado) {
    const sessao = lerSessao();
    if (sessao) headers.Authorization = `Bearer ${sessao.token}`;
  }

  let resposta;
  try {
    resposta = await fetch(`${API_URL}${caminho}`, {
      method: metodo,
      headers,
      body: corpo ? (ehArquivo ? corpo : JSON.stringify(corpo)) : undefined,
    });
  } catch {
    throw new ApiError(0, "Não foi possível falar com o servidor. Tente de novo em instantes.");
  }

  const dados = await resposta.json().catch(() => null);
  if (!resposta.ok) {
    throw new ApiError(resposta.status, dados?.message || "Algo deu errado.", dados?.details);
  }
  return { status: resposta.status, dados };
}

// ---------- Autenticação ----------
export async function login(email, password) {
  const { status, dados } = await requisicao("/v1/auth/login", {
    metodo: "POST",
    corpo: { email, password },
  });
  if (status === 202) return { mfaRequired: true, ...dados }; // precisa do 2º passo (código do app)
  salvarSessao(dados);
  return dados;
}

export async function registrar({ name, cpf, email, phone, password }) {
  const { dados } = await requisicao("/v1/auth/register", {
    metodo: "POST",
    corpo: { name, cpf, email, phone, password },
  });
  salvarSessao(dados); // o register já devolve o token
  return dados;
}

export async function sair() {
  try {
    await requisicao("/v1/auth/logout", { metodo: "POST", autenticado: true });
  } catch {}
  limparSessao();
  limparDadosLocais();
}

export async function desafioMfa(mfaToken, code) {
  const { dados } = await requisicao("/v1/auth/login/mfa/challenge", {
    metodo: "POST",
    corpo: { mfaToken, code },
  });
  salvarSessao(dados);
  return dados;
}

export async function recuperarComCodigo(mfaToken, recoveryCode) {
  const { dados } = await requisicao("/v1/auth/mfa/recovery", {
    metodo: "POST",
    corpo: { mfaToken, recoveryCode },
  });
  salvarSessao(dados);
  return dados;
}

// ---------- MFA ----------
export async function mfaIniciar() {
  const { dados } = await requisicao("/v1/auth/mfa/setup", {
    metodo: "POST",
    autenticado: true,
  });
  return dados; // { QRCode }
}

export async function mfaConfirmar(code) {
  const { dados } = await requisicao("/v1/auth/mfa/confirm", {
    metodo: "POST",
    corpo: { code },
    autenticado: true,
  });
  return dados; // { recoveryCodes: [...] }
}

// envie só "code" (6 dígitos) OU só "recoveryCode" (XXXX-XXXX)
export async function mfaDesativar({ code, recoveryCode }) {
  const corpo = code ? { code } : { recoveryCode };
  await requisicao("/v1/auth/mfa/disable", {
    metodo: "POST",
    corpo,
    autenticado: true,
  });
}

// ---------- Produtos ----------
export async function listarProdutos({ name, type, minValue, maxValue, page = 0, size = 50 } = {}) {
  const params = new URLSearchParams({ page, size });
  if (name) params.set("name", name);
  if (type) params.set("type", type);
  if (minValue != null) params.set("minValue", minValue);
  if (maxValue != null) params.set("maxValue", maxValue);
  const { dados } = await requisicao(`/v1/product?${params}`);
  return dados; // { content: [...], page: { size, number, totalElements, totalPages } }
}

export async function listarTodosProdutos() {
  const primeira = await listarProdutos({ page: 0, size: 100 });
  let todos = [...primeira.content];
  const paginas = primeira.page?.totalPages || 1;
  for (let p = 1; p < paginas; p++) {
    const resp = await listarProdutos({ page: p, size: 100 });
    todos = todos.concat(resp.content);
  }
  return todos;
}

export async function criarProduto({ name, value, type, amount, description }) {
  const { dados } = await requisicao("/v1/product", {
    metodo: "POST",
    corpo: { name, value, type, amount, description },
    autenticado: true,
  });
  return dados;
}

export async function editarProduto(id, { name, value, type, amount, description }) {
  const { dados } = await requisicao(`/v1/product/${id}`, {
    metodo: "PUT",
    corpo: { name, value, type, amount, description },
    autenticado: true,
  });
  return dados;
}

export async function buscarProduto(id) {
  const { dados } = await requisicao(`/v1/product/${encodeURIComponent(id)}`);
  return dados;
}

export async function enviarImagemProduto(id, arquivo) {
  const formulario = new FormData();
  formulario.append("file", arquivo);
  const { dados } = await requisicao(`/v1/product/${encodeURIComponent(id)}/image`, {
    metodo: "PATCH",
    corpo: formulario,
    autenticado: true,
  });
  return dados;
}

// ---------- Endereços ----------
export async function listarEnderecos() {
  const { status, dados } = await requisicao("/v1/address", { autenticado: true });
  return status === 204 || !dados ? [] : dados;
}

export async function buscarEndereco(id) {
  const { dados } = await requisicao(`/v1/address/${encodeURIComponent(id)}`, { autenticado: true });
  return dados;
}

export async function criarEndereco(endereco) {
  const { dados } = await requisicao("/v1/address", {
    metodo: "POST",
    corpo: endereco,
    autenticado: true,
  });
  return dados;
}

// ---------- Carrinho (guardado na conta, no Redis do back) ----------
// Todas devolvem { items: [{ productId, name, imageUrl, unitPrice, quantity, subtotal }], total }
export async function buscarCarrinho() {
  const { dados } = await requisicao("/v1/cart", { autenticado: true });
  return dados;
}

// soma "quantity" ao que já existe no carrinho
export async function adicionarItemCarrinho(productId, quantity = 1) {
  const { dados } = await requisicao("/v1/cart/items", {
    metodo: "POST",
    corpo: { productId: String(productId), quantity },
    autenticado: true,
  });
  return dados;
}

// define a quantidade final (0 remove o item)
export async function alterarItemCarrinho(productId, quantity) {
  const { dados } = await requisicao(`/v1/cart/items/${encodeURIComponent(productId)}`, {
    metodo: "PUT",
    corpo: { quantity },
    autenticado: true,
  });
  return dados;
}

export async function removerItemCarrinho(productId) {
  const { dados } = await requisicao(`/v1/cart/items/${encodeURIComponent(productId)}`, {
    metodo: "DELETE",
    autenticado: true,
  });
  return dados;
}

export async function esvaziarCarrinho() {
  await requisicao("/v1/cart", { metodo: "DELETE", autenticado: true });
}

// ---------- Frete e pedidos ----------
export async function calcularFrete(addressId) {
  const { dados } = await requisicao("/v1/shipping/calculate", {
    metodo: "POST",
    corpo: { addressId: String(addressId) },
    autenticado: true,
  });
  return dados; // { deliveryFee, distance, duration }
}

export async function criarPedido({ itens, deliveryType, addressId }) {
  const corpo = {
    data: itens.map((i) => ({ id: String(i.id), amount: i.quantidade || 1 })),
    deliveryType,
  };
  if (deliveryType === "DELIVERY") corpo.address_id = String(addressId);
  const { dados } = await requisicao("/v1/order", {
    metodo: "POST",
    corpo,
    autenticado: true,
  });
  return dados; // { orderId, status, totalAmount, shippingValue, paymentUrl, ... }
}

export async function buscarPedido(id) {
  const { dados } = await requisicao(`/v1/order/${encodeURIComponent(id)}`, { autenticado: true });
  return dados;
}

export async function avancarStatusPedido(id) {
  const { dados } = await requisicao(`/v1/order/${encodeURIComponent(id)}/advance-status`, {
    metodo: "PATCH",
    autenticado: true,
  });
  return dados;
}

// ---------- Dashboard (ADMIN) ----------
export async function buscarDashboard({ date, months = 5 }) {
  const params = new URLSearchParams({ date, months });
  const { dados } = await requisicao(`/v1/dashboard?${params}`, { autenticado: true });
  return dados;
}