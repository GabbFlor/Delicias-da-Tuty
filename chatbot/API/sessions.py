# Histórico de conversa por sessão, guardado em memória.
# Para trocar por SQLite/Redis no futuro, basta manter estas duas funções.

sessions: dict[str, list] = {}


def get_history(session_id: str) -> list:
    return sessions.setdefault(session_id, [])[-10:]  # últimas 10 mensagens


def save_message(session_id: str, role: str, content: str):
    sessions.setdefault(session_id, []).append({"role": role, "content": content})