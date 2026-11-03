import logging
import unicodedata

from langchain_core.tools import tool

from menu import get_products, format_menu

logger = logging.getLogger("little_tuty")


def normalizar(texto: str) -> str:
    # "Maracujá" vira "maracuja": sem acento e minúsculo, para a busca achar
    sem_acento = unicodedata.normalize("NFKD", texto).encode("ascii", "ignore").decode()
    return sem_acento.lower()


@tool
def ver_cardapio() -> str:
    """Mostra o cardápio completo da Delícias da Tuty: todos os produtos
    disponíveis, com preço e descrição, agrupados por categoria.
    Use quando o cliente perguntar o que tem, pedir sugestão ou
    perguntar por uma categoria (doces, salgados, trufas...)."""
    logger.info("Tool chamada: ver_cardapio")
    return format_menu(get_products())


@tool
def buscar_produto(nome: str) -> str:
    """Busca um produto específico pelo nome ou parte do nome
    (ex.: 'trufa de maracujá', 'brigadeiro') e devolve preço,
    descrição e se está esgotado.
    Use quando o cliente perguntar sobre um produto específico."""
    logger.info("Tool chamada: buscar_produto(nome=%r)", nome)
    palavras = normalizar(nome).split()
    encontrados = [
        p for p in get_products()
        if all(palavra in normalizar(p["name"]) for palavra in palavras)
    ]
    if not encontrados:
        return f"Nenhum produto com '{nome}' no cardápio."
    return format_menu(encontrados)


# a lista que a IA recebe: só o que estiver aqui ela consegue usar
FERRAMENTAS = [ver_cardapio, buscar_produto]