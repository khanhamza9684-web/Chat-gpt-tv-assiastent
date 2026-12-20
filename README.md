# NOVA TV Assistant

This repository contains the Android TV starter app and the NOVA API backend.

## API backend

The Node.js API is in `api/`.

- `GET /health` — checks whether the API server is running.
- `POST /api/chat` — sends a text message to the OpenAI Responses API and returns `{ "reply": "..." }`.
- The OpenAI key is read only from the server environment as `OPENAI_API_KEY`. Never put it in the APK or commit a real key.
- The default model can be changed with the server environment variable `OPENAI_MODEL`.

### Run locally

1. Install Node.js 20 or newer.
2. Open a terminal in the `api` folder and run `npm install`.
3. Set `OPENAI_API_KEY` in your shell or hosting provider's environment settings. You can use `.env.example` as a reference, but do not commit a real `.env` file.
4. Run `npm start`.
5. Open `http://localhost:3000/health` to check the server.

### API request example

Send a POST request to `/api/chat` with JSON:

```json
{ "message": "Hello, NOVA!" }
```

The response is JSON:

```json
{ "reply": "Hello! How can I help?" }
```

### Important status

Adding these files does **not** deploy the server or connect the Android app automatically. Hosting, the server-side API key, and the Android app's API URL/integration still need to be configured. API usage is billed separately from a ChatGPT subscription. Check the account owner's billing and usage limits before enabling live requests.

## Android app

The Android TV starter app is in the existing project files. It is not yet a finished, fully integrated TV assistant.

Still to do:
- Connect the Android app to the deployed `/api/chat` endpoint.
- Configure and test voice input/output on the TV.
- Add remote-button activation and any screen-aware features only where Android TV permissions and DRM allow them.

Do not put API secrets in the APK. A production app should call a secure backend.
