from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from schemas import ChatIn, ChatOut
from sessions import get_history, save_message

app = FastAPI(title="Little Tuty - Chatbot API")

# só o site pode chamar a API pelo navegador
app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:3000"],
    allow_methods=["GET", "POST"],
    allow_headers=["Content-Type"],
)


# IA FALSA: só devolve o que recebeu. Sai daqui na Etapa 6.
def get_ai_reply(history: list) -> str:
    return f"[mock] Você disse: {history[-1]['content']}"


@app.get("/")
def home():
    return {"status": "API no ar"}


@app.post("/api/chat", response_model=ChatOut)
def chat(body: ChatIn):
    history = get_history(body.session_id)
    history.append({"role": "user", "content": body.message})

    reply = get_ai_reply(history)

    # get_history devolve uma cópia, então salvamos as duas mensagens aqui
    save_message(body.session_id, "user", body.message)
    save_message(body.session_id, "assistant", reply)

    return {"reply": reply}