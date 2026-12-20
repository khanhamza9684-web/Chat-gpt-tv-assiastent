import express from "express";
import cors from "cors";
import helmet from "helmet";
import rateLimit from "express-rate-limit";
import OpenAI from "openai";

const app = express();
const port = Number(process.env.PORT || 3000);
const allowedOrigins = (process.env.ALLOWED_ORIGINS || "")
  .split(",")
  .map((value) => value.trim())
  .filter(Boolean);

app.disable("x-powered-by");
app.use(helmet());
app.use(cors({
  origin(origin, callback) {
    // Native Android clients commonly send no Origin header.
    if (!origin || allowedOrigins.length === 0 || allowedOrigins.includes(origin)) {
      return callback(null, true);
    }
    return callback(new Error("Origin not allowed"));
  }
}));
app.use(express.json({ limit: "32kb" }));

app.get("/health", (_req, res) => {
  res.json({ ok: true, service: "nova-tv-api", version: "1.0.0" });
});

app.use("/api/", rateLimit({
  windowMs: 60 * 1000,
  limit: 20,
  standardHeaders: "draft-7",
  legacyHeaders: false
}));

app.post("/api/chat", async (req, res) => {
  const message = typeof req.body?.message === "string"
    ? req.body.message.trim()
    : "";

  if (!message) {
    return res.status(400).json({ error: "A message is required." });
  }
  if (message.length > 4000) {
    return res.status(413).json({ error: "Message is too long (4,000 characters maximum)." });
  }
  if (!process.env.OPENAI_API_KEY) {
    return res.status(503).json({ error: "NOVA is not configured yet. The server owner must add its API key." });
  }

  try {
    const client = new OpenAI({ apiKey: process.env.OPENAI_API_KEY });
    const response = await client.responses.create({
      model: process.env.OPENAI_MODEL || "gpt-6.3-astra",
      instructions: "You are NOVA, a helpful, clear voice assistant for a television. Keep replies concise and easy to understand when spoken aloud. Do not claim to see the TV screen unless an image was actually provided.",
      input: message,
      max_output_tokens: 350
    });

    return res.json({ reply: response.output_text || "I couldn't create a reply. Please try again." });
  } catch (error) {
    // Keep credentials and provider details out of client responses.
    console.error("NOVA chat request failed:", error?.status || error?.name || "unknown error");
    return res.status(502).json({ error: "NOVA couldn't reach its AI service. Please try again." });
  }
});

app.use((error, _req, res, _next) => {
  if (error?.type === "entity.too.large") {
    return res.status(413).json({ error: "Request is too large." });
  }
  if (error?.message === "Origin not allowed") {
    return res.status(403).json({ error: "Origin not allowed." });
  }
  console.error("NOVA API error:", error?.name || "unknown error");
  return res.status(500).json({ error: "An unexpected server error occurred." });
});

app.listen(port, "0.0.0.0", () => {
  console.log(`NOVA API listening on port ${port}`);
});
