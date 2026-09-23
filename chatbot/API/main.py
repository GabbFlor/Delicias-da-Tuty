from fastapi import FastAPI

app = FastAPI()

@app.get("/")
def home():
    return {"status": "API no ar"}

@app.post("/api/chat")
def chat(body: dict):
    mensagem = body.get("message", "")
    return {"reply": f"Você disse: {mensagem}"}