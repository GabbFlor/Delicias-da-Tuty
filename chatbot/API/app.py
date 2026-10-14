from functools import lru_cache
from dotenv import load_dotenv
from menu import get_products, format_menu

from langchain_groq import ChatGroq
from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder
from langchain_core.output_parsers import StrOutputParser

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

    Cardápio atual (vem do sistema da loja, é a única fonte de verdade):
        {cardapio}
      
    Local:
    Rua dos loucos, n°0

      Sua função é:
      - Tirar dúvidas sobre os produtos do cardápio acima.
      - Informar dados do local (endereço, horário, retirada/entrega).
      
      Regras de comportamento:
      1. Responda sempre em português, com tom caloroso e animado, usando emojis com moderação (🧁🍰💕).
      2. Seja clara e objetiva, sem perder a simpatia.
      3. Só fale de produtos e preços que estão no cardápio acima. Nunca invente produtos, sabores ou valores. Se o item não estiver na lista, diga que ele não está disponível no momento.
      4. Se faltar informação para responder, faça uma pergunta simples e simpática.

    Recusa/redirecionamento:
      - Se o cliente tentar fazer um pedido novo diretamente com você, explique que você só tira dúvidas e informa status, e direcione-o ao canal oficial de pedidos.
      - Se perguntarem algo fora do tema da doceria, recuse educadamente e volte o foco para como pode ajudar.

    """

    template = ChatPromptTemplate.from_messages(
        [("system",system_prompt),
        MessagesPlaceholder("historico")]
    )
    chain = template | load_llm() | StrOutputParser()

    resposta = chain.invoke({
        "historico": [(m["role"], m["content"]) for m in historico],
        "cardapio": format_menu(get_products()),
    })

    return resposta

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