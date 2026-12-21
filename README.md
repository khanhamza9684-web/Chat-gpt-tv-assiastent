# NOVA TV Assistant

Android TV starter app and a small Node.js API backend.

## Free-tier AI backend (Hugging Face)

The API is in `api/` and uses the Hugging Face Inference Providers OpenAI-compatible chat-completions endpoint.

- `GET /health` checks the service.
- `POST /api/chat` accepts `{"message":"Hello, NOVA!"}` and returns `{"reply":"..." }`.
- Configure `HF_TOKEN` as a **server-side secret** in the hosting provider. Never put it in the APK or commit it.
- Optional `HF_MODEL` defaults to `Qwen/Qwen2.5-7B-Instruct`. Provider/model availability and free-tier limits can change; requests may fail if the account has no provider credits or the model is unavailable.

## Deploy on Render

1. Create a free Web Service on Render and connect this GitHub repository.
2. Set **Root Directory** to `api`, **Build Command** to `npm install`, and **Start Command** to `npm start`.
3. Add environment variable `HF_TOKEN` using a Hugging Face token with permission to make inference-provider calls. Keep it private.
4. Optionally set `HF_MODEL` to a model currently supported by your Hugging Face account.
5. Deploy, then open `https://YOUR-SERVICE.onrender.com/health`.

Free hosting may sleep when idle and can have usage limits. This repository update does not create the hosting service or add your private token.

## Local run

Use Node.js 20 or newer:

```sh
cd api
npm install
# Set HF_TOKEN in your shell, then:
npm start
```

## Android TV integration status

The backend is a separate service. The Android app still needs to be configured to call the deployed `/api/chat` URL, and voice input/output and remote-button activation must be tested on the TV. Screen-aware features depend on Android permissions and DRM restrictions.
