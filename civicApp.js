// server.js — Express backend for CivicApp Chatbot using OpenAI API

const express = require("express");
const cors = require("cors");
const axios = require("axios");
require("dotenv").config(); // load environment variables from .env

const app = express();
const PORT = process.env.PORT || 3000;

// Load OpenAI API key from environment
const OPENAI_API_KEY = process.env.OPENAI_API_KEY;

// Warn if the API key is missing (important: never commit this key to GitHub)
if (!OPENAI_API_KEY) {
  console.warn("WARNING: OPENAI_API_KEY is not set in .env");
}

app.use(cors()); // allow cross-origin requests (from your mobile app)
app.use(express.json()); // parse JSON request bodies

// Simple health check endpoint
app.get("/", (req, res) => {
  res.json({ status: "ok", message: "CivicApp OpenAI backend running" });
});

/**
 * POST /chat
 * Handles user messages and returns a chatbot reply using OpenAI API.
 * Expects JSON body: { userId?: string, message: string }
 */
app.post("/chat", async (req, res) => {
  try {
    const { userId, message } = req.body;

    // Validation: message is required
    if (!message) {
      return res.status(400).json({ error: "message is required" });
    }

    const apiUrl = "https://api.openai.com/v1/chat/completions";

    // Construct request payload for OpenAI
    const payload = {
      model: "gpt-4o-mini", // selected OpenAI model
      messages: [
        {
          role: "system",
          content:
            "You are a civic engagement assistant for a mobile app. Answer briefly and clearly.",
        },
        {
          role: "user",
          content: message,
        },
      ],
      max_tokens: 256,
      temperature: 0.7, // controls randomness
    };

    // Call OpenAI API
    const response = await axios.post(apiUrl, payload, {
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${OPENAI_API_KEY}`, // sensitive key, do NOT commit
      },
    });

    // Extract chatbot reply
    const reply =
      response.data?.choices?.[0]?.message?.content ||
      "Sorry, I could not generate a reply.";

    // Return chatbot reply to client
    return res.json({
      reply,
      userId: userId || null,
    });
  } catch (err) {
    console.error("Error in /chat:", err?.response?.data || err.message);

    return res.status(500).json({
      error: "Failed to get chatbot reply",
      details: err?.response?.data || err.message,
    });
  }
});

// Start the server
app.listen(PORT, () => {
  console.log(`Chatbot server listening on http://localhost:${PORT}`);
});
