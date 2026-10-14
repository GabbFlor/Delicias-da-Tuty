import json
from pathlib import Path

# caminho do arquivo, na mesma pasta deste menu.py
MOCK_FILE = Path(__file__).parent / "mock_cardapio.json"


def get_products() -> list[dict]:
    texto = MOCK_FILE.read_text(encoding="utf-8")
    dados = json.loads(texto)
    produtos = dados["content"]
    return [p for p in produtos if p["active"]]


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
        por_tipo.setdefault(p["type"], []).append(linha)

    # monta o texto final, um bloco por tipo
    blocos = []
    for tipo, linhas in por_tipo.items():
        blocos.append(f"{tipo}:\n" + "\n".join(linhas))
    return "\n".join(blocos)