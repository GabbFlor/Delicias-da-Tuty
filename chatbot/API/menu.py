import logging
import os
import time

import httpx

logger = logging.getLogger("little_tuty")

# o cardápio fica guardado por 5 minutos antes de buscar de novo
CACHE_SECONDS = 300
_cache = {"produtos": None, "hora": 0.0}

# o backend manda o tipo em inglês; aqui vira o nome que o cliente entende
TIPOS = {
    "SWEET_PIE": "Tortas doces",
    "CAKE": "Bolos",
    "TRUFFLE": "Trufas",
    "ITALIAN_STRAW": "Palha italiana",
    "POT_CAKE": "Bolos de pote",
    "BROWNIE": "Brownies",
    "HONEY_BREAD": "Pães de mel",
    "BRIGADEIRO": "Brigadeiros",
    "SAVORY_PIE": "Tortas salgadas",
    "EMPADA": "Empadas",
}


def get_products() -> list[dict]:
    agora = time.time()

    # 1. se o cardápio guardado ainda está novo, usa ele sem chamar o backend
    if _cache["produtos"] is not None and agora - _cache["hora"] < CACHE_SECONDS:
        return _cache["produtos"]

    # 2. senão, busca no backend
    url = os.getenv("BACKEND_URL", "http://localhost/api") + "/v1/product"
    try:
        resposta = httpx.get(url, params={"size": 100}, timeout=10)
        resposta.raise_for_status()  # erro se o backend devolver 4xx ou 5xx
        produtos = resposta.json()["content"]
    except Exception:
        logger.exception("Não consegui buscar o cardápio em %s", url)
        # 3. se o backend caiu, usa o último cardápio que deu certo
        if _cache["produtos"] is not None:
            return _cache["produtos"]
        raise  # nunca deu certo: deixa o erro subir (vira 502 na rota)

    produtos = [p for p in produtos if p.get("active", True)]
    _cache["produtos"] = produtos
    _cache["hora"] = agora
    logger.info("Cardápio atualizado do backend: %d produtos", len(produtos))
    return produtos


def preco(valor: float) -> str:
    # 8.0 vira "R$ 8,00"
    return f"R$ {valor:.2f}".replace(".", ",")


def format_menu(products: list[dict]) -> str:
    if not products:
        return "(Nenhum produto disponível no momento.)"

    # agrupa as linhas por tipo: {"Doces": [...], "Salgados": [...]}
    por_tipo = {}
    for p in products:
        linha = f"- {p['name']}: {preco(p['value'])}"
        if p.get("description"):
            linha += f" ({p['description']})"

        if p.get("amount") == 0:
            linha += " — esgotado no momento"
        tipo = TIPOS.get(p["type"], p["type"])
        por_tipo.setdefault(tipo, []).append(linha)


    # monta o texto final, um bloco por tipo
    blocos = []
    for tipo, linhas in por_tipo.items():
        blocos.append(f"{tipo}:\n" + "\n".join(linhas))
    return "\n".join(blocos)