# Delícias da Tuty — versão React (Next.js)

Refatoração do projeto original (HTML + CSS + JS + Bootstrap) para **Next.js 14 (App Router)**.

## Como rodar

```bash
npm install
npm run dev
```

Depois abra http://localhost:3000

## Estrutura

```
src/
  app/
    layout.js          -> "esqueleto" comum a todas as páginas (Header, Footer, Carrinho)
    globals.css         -> reset básico + fontes
    page.js              -> Home (/)
    page.css              -> CSS específico da Home
    produtos/
      page.js              -> wrapper de Suspense (exigência do Next p/ useSearchParams)
      ProdutosContent.js    -> a página de Produtos de fato (client component)
      produtos.css          -> CSS específico de Produtos (escopado em .produtos-page)
  components/
    Header/            -> menu, busca, dropdown de usuário
    Footer/
    CartModal/         -> modal do carrinho
    Carousel/           -> banner da Home (sem depender do JS do Bootstrap)
    LancamentosSwiper/  -> carrossel de lançamentos (usa swiper/react)
    ProductCard/         -> card de produto (Produtos)
    ProductModal/        -> modal de detalhes do produto
    OrcamentoModal/      -> modal de orçamento (produto "Orçamento para Festas")
  context/
    CartContext.js      -> substitui o antigo carrinhoGlobal.js (Context API + localStorage)
  hooks/
    useFavoritos.js     -> favoritos via localStorage (Home/Produtos/Favoritos)
  data/
    produtos.json        -> ex-produtolista.json (adicionei o campo "categoria",
                             que faltava no JSON mas existia via data-category no HTML)
public/
  img/                  -> todas as imagens do projeto original
```

## Status: projeto completo ✅
Todas as páginas do site original foram migradas para React (Next.js).

## Páginas
- `/` — Home
- `/produtos` — Produtos (busca, filtro por categoria, favoritos, modal de detalhes/orçamento)
- `/favoritos` — Meus Favoritos
- `/login` — Login / Cadastro (uma tela, alterna entre os dois modos)
- `/usuario` — Dados pessoais, endereços e histórico de pedidos
- `/formlocal` — Endereço de entrega (1º passo do checkout)
- `/pagamento` — Formas de pagamento (cartão ou Pix) + resumo do pedido
- `/checkout` — Tela de "compra finalizada" (estática, igual ao HTML original)
- `/formulario` — Formulário de encomenda personalizada
- `/contato` — Fale conosco
- `/sobrenos` — Sobre Nós
- `/avaliacoes` — Minhas Avaliações + Recomendações

## Fluxo de compra
Carrinho (modal) → **Finalizar Compra** → `/formlocal` (endereço) → `/pagamento` → gera o
pedido no `localStorage` (`pedidos`) → redireciona para `/usuario`, onde o pedido aparece no
histórico com um modal de detalhes (igual ao comportamento original em `pagamento.js` +
`usuario.js`).

## Carrinho, favoritos e avaliações — tudo com Context/hooks, sem backend ainda
Como o projeto ainda não tem backend, mantive a mesma estratégia do HTML original: tudo é
salvo no `localStorage` do navegador (carrinho, favoritos, avaliações, pedidos, dados de
entrega, "usuário logado"). A diferença é que agora isso é gerenciado por:
- `CartContext` (carrinho)
- `useFavoritos` (favoritos)
- `localStorage` direto nas páginas de Avaliações/Usuário/Pagamento (ainda não valia a pena
  criar um Context pra isso, já que só uma página usa cada um)

Quando vocês tiverem a API pronta, a ideia é trocar essas leituras/escritas de `localStorage`
por chamadas `fetch`/`axios` para o backend — o JSX das páginas não precisa mudar muito.

## Decisões que fugiram um pouco do "1 para 1" com o HTML original
- **Login, FormLocal, Pagamento e Checkout** ficam fora do grupo `(site)` porque são telas
  cheias sem Header/Footer, igual no HTML original.
- **Contato, Formulário de encomenda e Avaliações** usam o Header/Footer padrão do site (com
  busca, carrinho, menu de usuário) em vez do cabeçalho simplificado que essas páginas tinham
  no HTML original (só "Home" / "Produtos"). Achei mais consistente para o usuário — mas é
  fácil reverter se vocês preferirem o cabeçalho simples original.
- Os estilos **`.titulo1`** e **`.titulo3`** (usados em vários lugares: Home, Sobre Nós,
  Avaliações...) foram centralizados no `globals.css` em vez de duplicados em cada CSS de
  página, já que eram idênticos.

## O que ficou "de mentira" (esperando o backend)
- Login/Cadastro: qualquer e-mail/senha "loga" o usuário (só salva no localStorage).
- Dados pessoais/endereços da página Usuário: valores fixos de exemplo, editáveis na tela mas
  não persistidos entre sessões (o HTML original também era assim).
- Formulário de encomenda e Contato: ao enviar, só mostra a mensagem de agradecimento (não
  envia e-mail nem salva em lugar nenhum ainda).



## Observação sobre CSS
O CSS foi mantido "puro" (sem Tailwind/CSS Modules), só reorganizado por componente/página.
Como CSS puro importado no Next.js é **global**, páginas diferentes que usam os mesmos nomes de
classe (ex: `.card`, `.container`) são isoladas com um wrapper por página (ex: `.produtos-page`)
pra evitar que um estilo vaze pro outro.
