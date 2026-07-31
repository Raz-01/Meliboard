import os
from typing import Optional

from fastapi import FastAPI, Header, HTTPException
from google import genai
from pydantic import BaseModel

app = FastAPI(title="Meliboard Enhance API")

API_KEY = os.getenv("GEMINI_API_KEY")
MODEL_NAME = os.getenv("GEMINI_MODEL", "gemini-2.0-flash")

# Optional shared secret between the Android app and this backend. Unset by
# default (fine for local dev); set it once this is deployed somewhere
# publicly reachable so a stranger can't burn your Gemini quota.
BACKEND_API_TOKEN = os.getenv("BACKEND_API_TOKEN")

client = genai.Client(api_key=API_KEY) if API_KEY else None

MODE_PROMPTS = {
    "improve": (
        "Improve the clarity and quality of the following text while keeping "
        "its original meaning and language. Return only the improved text, "
        "nothing else:\n\n{text}"
    ),
    "grammar": (
        "Fix only the grammar and spelling mistakes in the following text. "
        "Do not change its tone or meaning. Return only the corrected text:\n\n{text}"
    ),
    "formal": (
        "Rewrite the following text in a more formal tone. Return only the "
        "rewritten text:\n\n{text}"
    ),
    "casual": (
        "Rewrite the following text in a more casual, friendly tone. Return "
        "only the rewritten text:\n\n{text}"
    ),
}


class EnhanceRequest(BaseModel):
    text: str
    mode: str = "improve"


class EnhanceResponse(BaseModel):
    result: str


def _check_auth(authorization: Optional[str]) -> None:
    if not BACKEND_API_TOKEN:
        return
    if authorization != f"Bearer {BACKEND_API_TOKEN}":
        raise HTTPException(status_code=401, detail="Missing or invalid Authorization header")


@app.get("/health")
def health():
    return {
        "status": "ok",
        "gemini_configured": bool(API_KEY),
        "auth_required": bool(BACKEND_API_TOKEN),
    }


@app.post("/enhance", response_model=EnhanceResponse)
def enhance(req: EnhanceRequest, authorization: Optional[str] = Header(None)):
    _check_auth(authorization)

    if not client:
        raise HTTPException(status_code=503, detail="GEMINI_API_KEY not configured on server")
    if not req.text.strip():
        raise HTTPException(status_code=400, detail="text must not be empty")

    prompt_template = MODE_PROMPTS.get(req.mode, MODE_PROMPTS["improve"])
    prompt = prompt_template.format(text=req.text)

    try:
        response = client.models.generate_content(model=MODEL_NAME, contents=prompt)
        result = (response.text or "").strip()
    except Exception as exc:
        message = str(exc)
        if "429" in message or "RESOURCE_EXHAUSTED" in message or "quota" in message.lower():
            raise HTTPException(
                status_code=429, detail="Gemini rate limit or quota exceeded, try again shortly"
            ) from exc
        raise HTTPException(status_code=502, detail=f"Gemini request failed: {message}") from exc

    if not result:
        raise HTTPException(status_code=502, detail="Gemini returned an empty response")

    return EnhanceResponse(result=result)
