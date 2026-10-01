from pydantic import BaseModel, ConfigDict, Field


class ChatIn(BaseModel):
    # tira os espaços das pontas antes de validar,
    # então "   " vira "" e cai no min_length (erro 422)
    model_config = ConfigDict(str_strip_whitespace=True)

    session_id: str = Field(..., min_length=1, max_length=64)
    message: str = Field(..., min_length=1, max_length=1000)


class ChatOut(BaseModel):
    reply: str