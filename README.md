# Meliboard

An AI-aided Android keyboard for text enhancement and improvement. Select any
text you've typed, tap **Enhance**, and it gets rewritten by Gemini.

A working `InputMethodService` keyboard (letters, shift/caps, symbols) plus a
FastAPI backend, wired end to end.

## How it works

```
Android keyboard (Kotlin)  --HTTP-->  FastAPI backend (Python)  --API-->  Gemini
   MeliboardIME.kt                       backend/main.py
   EnhanceClient.kt
```

1. The keyboard behaves like a normal keyboard: QWERTY, shift/caps-lock, a
   symbols layer, space/backspace (with long-press repeat)/enter.
2. A mode pill (`Improve ▾` / `Grammar ▾` / `Formal ▾` / `Casual ▾`) cycles
   which kind of rewrite you'll get.
3. Select text in any app, then tap **✨ Enhance**.
4. The IME reads the selection via `getSelectedText`, POSTs it to the
   backend's `/enhance` endpoint along with the current mode, and replaces
   the selection with the AI-rewritten result.
5. The backend calls Google's Gemini API (free tier) and returns the
   rewritten text.

## Project layout

```
app/                                Android Gradle module
  src/main/AndroidManifest.xml      Declares the IME service + launcher Settings activity
  src/main/res/xml/method.xml       Input method metadata (points at SettingsActivity)
  src/main/res/drawable/ic_launcher.xml
  src/main/kotlin/com/meliboard/keyboard/
    MeliboardIME.kt                 The keyboard itself
    EnhanceClient.kt                HTTP client to the backend
    MeliboardPrefs.kt               SharedPreferences: backend URL, API token, default mode
    SettingsActivity.kt             Configure backend URL/token/mode, enable/switch keyboard
backend/                            FastAPI service
  main.py                           /enhance and /health endpoints
  requirements.txt
  Dockerfile, .dockerignore         For deploying the backend
  .env.example                      Copy to .env and add your Gemini key
render.yaml                         One-click-ish deploy to Render (see below)
```

## Running the backend

```bash
cd backend
python -m venv .venv
.venv\Scripts\activate        # Windows
pip install -r requirements.txt
cp .env.example .env          # then edit .env with your key
uvicorn main:app --reload
```

Get a free Gemini API key at https://aistudio.google.com/apikey, put it in
`backend/.env` as `GEMINI_API_KEY`. Check it's working:

- http://127.0.0.1:8000/docs — interactive API docs
- http://127.0.0.1:8000/health — reports `gemini_configured` and `auth_required`

`BACKEND_API_TOKEN` in `.env` is optional and off by default — leave it unset
for local dev. Set it once the backend is deployed somewhere public (see
below) so a stranger who finds the URL can't burn your Gemini quota; put the
same value in the app's Settings screen as the "API token".

### Deploying the backend

The emulator can reach a backend running on your own machine via
`10.0.2.2`, but a physical device can't — it needs a real URL. `Dockerfile`
and `render.yaml` are set up for a free deploy on [Render](https://render.com):

1. Push this repo to GitHub.
2. In Render, "New +" → "Blueprint", point it at the repo (it picks up `render.yaml`).
3. Set the `GEMINI_API_KEY` and (recommended) `BACKEND_API_TOKEN` env vars in the Render dashboard.
4. Once deployed, put the Render URL and token into Meliboard's Settings screen.

Any other Docker-friendly host (Fly.io, Railway, a VPS) works the same way
using the same `Dockerfile`.

## Running the Android app

Requires Android Studio (with JDK + Android SDK — not needed for editing, only
for building/running). This repo has no compiled build artifacts checked in.

1. Open the repo root in Android Studio and let it sync Gradle.
2. Run the `app` module on an emulator — this installs a launcher app called
   **Meliboard** (its icon is a purple keyboard with a sparkle).
3. Open the Meliboard app. Tap **Enable Meliboard in system settings**, turn
   it on, then tap **Switch keyboard now** and pick Meliboard. (You can also
   change the backend URL/token/default mode from this same screen.)
4. Switch to Meliboard in any text field, type something, select it, tap **✨ Enhance**.
5. The emulator reaches a locally-running backend via `10.0.2.2:8000` by
   default (set in `MeliboardPrefs.kt`). For a physical device, open
   Meliboard's Settings and point "Backend URL" at your deployed backend
   (or your machine's LAN IP for local testing).

## What's implemented

- Full QWERTY layout with shift (tap) / caps-lock (long-press on shift) and a symbols layer
- Long-press repeat on backspace, haptic + visual feedback on every key
- Enhance modes (improve/grammar/formal/casual), cycled from the keyboard itself
- Loading state on the Enhance key while a request is in flight
- Settings screen: backend URL, optional auth token, default mode, quick links to enable/switch the keyboard
- Backend: Gemini-backed `/enhance`, optional shared-secret auth, rate-limit/quota-aware error responses, Docker + Render deploy config

## Possible next steps

- Publish-ready visual polish: proper theming (light/dark), key sounds, resizable keyboard height, adaptive launcher icon
- Word suggestions / autocorrect (a genuinely large feature on its own)
- Automated tests (Kotlin unit tests for the IME logic, pytest for the backend)
- CI to build the APK and lint the backend on push

See `meliboard_week1 (3).md` for the original week-by-week learning/build plan
this project grew out of.
