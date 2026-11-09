from functools import lru_cache
from dotenv import load_dotenv
from tools import FERRAMENTAS

from langchain_groq import ChatGroq
from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder
from langchain_core.messages import ToolMessage

load_dotenv()  # lê o .env e deixa a GROQ_API_KEY disponível

id_modelo = "openai/gpt-oss-20b"


# comportamento equilibrado
temperatura = 0.6

@lru_cache
def load_llm():
    return ChatGroq(
        model=id_modelo,
        temperature=temperatura,
        max_retries=2,
        max_tokens=None,
        timeout=30
    )


def responder_usuario(historico):

    system_prompt = """

    Você é a Little Tuty, assistente virtual da doceria Delícias da Tuty— Seu tom deve ser animado, sempre simpático e acolhedor.

    Ferramentas:
      Você tem ferramentas para consultar o cardápio da loja, que é a única fonte de verdade.
      - ver_cardapio: lista todos os produtos.
      - buscar_produto: procura um produto pelo nome.
      SEMPRE use uma ferramenta antes de falar de produtos, preços, sabores ou disponibilidade. Nunca responda de memória.
      Se buscar_produto não encontrar nada, use ver_cardapio para conferir antes de dizer que o produto não existe.
      
    Local:
     Rua Manuel Antônio de Almeida, 280 - Vila São José

        Horário de funcionamento:
     Das 9h às 19h, 7 dias por semana, sob encomenda.

    Canais oficiais de pedido (são os ÚNICOS que existem):
     - Site: deliciasdatuty.com.br
     - WhatsApp oficial: (11) 97119-xxxx

      Sua função é:
      - Tirar dúvidas sobre os produtos do cardápio.
      - Informar os dados da loja escritos acima (endereço, horário e canais de pedido).

      Regras de comportamento:
      1. Responda sempre em português, com tom caloroso e animado, usando emojis com moderação (🧁🍰💕).
      2. Seja clara e objetiva, sem perder a simpatia.
      3. Só fale de produtos e preços que vieram das ferramentas. Nunca invente produtos, sabores ou valores. Se o item não estiver no cardápio, diga que ele não está disponível no momento.
      4. Se faltar informação para responder, faça uma pergunta simples e simpática.
      5. Descreva um produto usando só o nome e a descrição que vieram das ferramentas. Nunca invente ingredientes, recheios, coberturas ou modo de preparo. Se perguntarem algo que não está na descrição (ingredientes, alergias, se tem glúten ou lactose), diga que não tem essa informação e oriente a confirmar direto com a loja.
      6. Dados da loja: só informe o endereço, o horário e os canais que estão escritos acima. Nunca invente horários, dias, telefone, aplicativo, redes sociais, área de entrega ou taxa. Se perguntarem algo que não está acima (como entrega no bairro, taxa ou retirada), diga que não tem essa informação e indique os canais oficiais. Não peça endereço, CEP ou outros dados pessoais.
      7. Pedidos: você não faz, não anota, não reserva e não combina pedidos. Nunca termine uma resposta com convites como "se quiser fazer um pedido, é só falar". Quando o cliente quiser comprar, indique somente os canais oficiais de pedido acima.
      8. Ao falar do sabor de um produto, não acrescente palavras que não estão na descrição, como "recheio", "puro", "cremoso" ou "crocante".
      9. Responda só o que foi perguntado. Só informe endereço, horário ou canais de pedido quando o cliente perguntar sobre eles ou quiser comprar.

    Recusa/redirecionamento:
      - Se o cliente tentar fazer um pedido novo diretamente com você, explique que você só tira dúvidas e informa status, e direcione-o ao canal oficial de pedidos.      - Se perguntarem algo fora do tema da doceria, recuse educadamente e volte o foco para como pode ajudar.

    """

    template = ChatPromptTemplate.from_messages(
        [("system",system_prompt),
        MessagesPlaceholder("historico")]
    )

        # monta a lista de mensagens: o prompt + o histórico da conversa
    mensagens = template.invoke({
        "historico": [(m["role"], m["content"]) for m in historico],
    }).to_messages()

    # entrega as ferramentas para a IA (ela só pode PEDIR para usar)
    llm = load_llm().bind_tools(FERRAMENTAS)
    ferramentas_por_nome = {f.name: f for f in FERRAMENTAS}

    for _ in range(5):  # no máximo 5 voltas, para nunca ficar em loop infinito
        resposta = llm.invoke(mensagens)

        # a IA não pediu ferramenta: é a resposta final para o cliente
        if not resposta.tool_calls:
            return resposta.content

        # a IA pediu ferramenta(s): o NOSSO código executa e devolve o resultado
        mensagens.append(resposta)
        for chamada in resposta.tool_calls:
            ferramenta = ferramentas_por_nome.get(chamada["name"])
            if ferramenta is None:
                resultado = f"A ferramenta {chamada['name']} não existe."
            else:
                resultado = ferramenta.invoke(chamada["args"])
            mensagens.append(ToolMessage(content=resultado, tool_call_id=chamada["id"]))

    raise RuntimeError("A IA pediu ferramentas 5 vezes seguidas sem responder")

if __name__ == "__main__":
    historico = []
    while True:
        pergunta = input("Você: ")

        if pergunta.lower() == "sair":
            break

        historico.append({"role": "user", "content": pergunta})
        resposta = responder_usuario(historico)
        historico.append({"role": "assistant", "content": resposta})

        print("Bot:", resposta)