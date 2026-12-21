import express from "express";
import cors from "cors";
import helmet from "helmet";
import rateLimit from "express-rate-limit";

const app = express();
const port = Number(process.env.PORT || 3000);
const allowedOrigins = (process.env.ALLOWED_ORIGINS || "")
  .split(",").map((value) => value.trim()).filter(Boolean);

app.disable("x-powered-by");
app.use(helmet());
app.use(cors({
  origin(origin, callback) {
    if (!origin || allowedOrigins.length === 0 || allowedOrigins.includes(origin)) return callback(null, true);
    return callback(new Error("Origin not allowed"));
  }
}));
app.use(express.json({ limit: "32kb" }));

app.get("/health", (_req, res) => {
  res.json({ ok: true, service: "nova-tv-api", provider: "huggingface", version: "1.1.0" });
});

app.use("/api/", rateLimit({ windowMs: 60 * 1000, limit: 20, standardHeaders: "draft-7", legacyHeaders: false }));

app.post("/api/chat", async (req, res) => {
  const message = typeof req.body?.message === "string" ? req.body.message.trim() : "";
  if (!message) return res.status(400).json({ error: "A message is required." });
  if (message.length > 4000) return res.status(413).json({ error: "Message is too long (4,000 characters maximum)." });
  if (!process.env.HF_TOKEN) return res.status(503).json({ error: "NOVA needs the server owner to add an HF_TOKEN secret." });

  try {
    const response = await fetch("https://router.huggingface.co/v1/chat/completions", {
      method: "POST",
      headers: {
        "Authorization": `Bearer ${process.env.HF_TOKEN}`,
        "Content-Type": "application/json"
      },
      body: JSON.stringify({
        model: process.env.HF_MODEL || "Qwen/Qwen2.5-7B-Instruct",
        messages: [
          { role: "system", content: "You are a helpful, concise voice assistant for a television. Keep replies clear and easy to understand when spoken aloud. Do not claim to see the TV screen unless an image was actually provided." },
          { role: "user", content: message }
        ],
        max_tokens: 350,
        stream: false
      }),
      signal: AbortSignal.timeout(60000)
    });

    const data = await response.json().catch(() => ({}));
    if (!response.ok) {
      console.error("Hugging Face request failed:", response.status, data?.error || data?.message || "provider error");
      return res.status(502).json({ error: "NOVA's AI provider is unavailable or the selected model is not ready. Please try again later." });
    }
    const reply = data?.choices?.[0]?.message?.content;
    return res.json({ reply: typeof reply === "string" && reply.trim() ? reply.trim() : "I couldn't create a reply. Please try again." });
  } catch (error) {
    console.error("NOVA chat request failed:", error?.name || "unknown error");
    return res.status(502).json({ error: "NOVA couldn't reach its AI service. Please try again." });
  }
});

app.use((error, _req, res, _next) => {
  if (error?.type === "entity.too.large") return res.status(413).json({ error: "Request is too large." });
  if (error?.message === "Origin not allowed") return res.status(403).json({ error: "Origin not allowed." });
  console.error("NOVA API error:", error?.name || "unknown error");
  return res.status(500).json({ error: "An unexpected server error occurred." });
});

app.listen(port, "0.0.0.0", () => console.log(`NOVA API listening on port ${port}`));
