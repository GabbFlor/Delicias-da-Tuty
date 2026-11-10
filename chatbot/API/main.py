import logging

import os

from dotenv import load_dotenv

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware

from schemas import ChatIn, ChatOut
from sessions import get_history, save_message
from app import responder_usuario

# mostra no terminal: data/hora, nível (INFO, ERROR...) e a mensagem
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s %(levelname)s %(name)s: %(message)s",
)
logger = logging.getLogger("little_tuty")


load_dotenv()  

ALLOWED_ORIGINS = [
    origem.strip()
    for origem in os.getenv("ALLOWED_ORIGINS", "http://localhost:3000").split(",")
]
logger.info("CORS liberado para: %s", ALLOWED_ORIGINS)

app = FastAPI(title="Little Tuty - Chatbot API", root_path="/chatbot")

# só o site pode chamar a API pelo navegador
app.add_middleware(
    CORSMiddleware,
    allow_origins=ALLOWED_ORIGINS,
    allow_methods=["GET", "POST"],
    allow_headers=["Content-Type"],
)


@app.get("/")
def home():
    return {"status": "API no ar"}


@app.post("/api/chat", response_model=ChatOut)
def chat(body: ChatIn):
    history = get_history(body.session_id)
    history.append({"role": "user", "content": body.message})

    try:
        reply = responder_usuario(history)
    except Exception:
        # registra o erro completo no terminal (com o "traceback")
        logger.exception("Falha ao gerar resposta da IA (sessão %s)", body.session_id)
        raise HTTPException(
            status_code=502,
            detail="A Little Tuty está indisponível no momento. Tente de novo em instantes. 💕",
        )

    # get_history devolve uma cópia, então salvamos as duas mensagens aqui
    save_message(body.session_id, "user", body.message)
    save_message(body.session_id, "assistant", reply)

    return {"reply": reply}