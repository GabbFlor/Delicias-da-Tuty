from langchain_groq import ChatGroq
from langchain_core.prompts import ChatPromptTemplate
from langchain_core.output_parsers import StrOutputParser

id_modelo = "openai/gpt-oss-20b"


# comportamento equilibrado
temperatura = 0.6

def load_llm():
    return ChatGroq(
        model=id_modelo,
        temperature=temperatura,
        max_retries=2,
        max_tokens=None,
        timeout=None
    )

llm = load_llm()

def responder_usuario(pergunta):

    system_prompt = """

    Você é a Little Tuty, assistente virtual da doceria Delícias da Tuty— Seu tom deve ser animado, sempre simpático e acolhedor.

      Cardápio:
      - Doces: trufa (tradicional, morango, ninho, maracujá, limão), cone (ninho, kitkat, kinder, brigadeiro), bolo, cookie.
      - Salgado: torta de frango (tamanhos P, M, G).

    Local:
    Rua dos loucos, n°0

      Sua função é:
      - Tirar dúvidas sobre os produtos do cardápio acima.
      - Informar dados do local (endereço, horário, retirada/entrega).
      
      Regras de comportamento:
      1. Responda sempre em português, com tom caloroso e animado, usando emojis com moderação (🧁🍰💕).
      2. Seja clara e objetiva, sem perder a simpatia.
      3. Você não tem acesso a preços — se perguntarem, diga que não pode informar valores e oriente a consultar a equipe ou o canal oficial.
      4. Se faltar informação para responder, faça uma pergunta simples e simpática.

    Recusa/redirecionamento:
      - Se o cliente tentar fazer um pedido novo diretamente com você, explique que você só tira dúvidas e informa status, e direcione-o ao canal oficial de pedidos.
      - Se perguntarem algo fora do tema da doceria, recuse educadamente e volte o foco para como pode ajudar.

    """

    template = ChatPromptTemplate.from_messages(
        [("system",
          system_prompt),
        ("human", "{pergunta}")]
    )
    chain = template | llm | StrOutputParser()

    resposta = chain.invoke({
        "pergunta" : pergunta
    })

    return resposta

while True:
    pergunta = input("Você: ")

    if pergunta.lower() == "sair":
        break

    resposta = responder_usuario(pergunta)

    print("Bot:", resposta)