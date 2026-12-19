const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "/api";

async function post(path, body) {
  const response = await fetch(`${API_BASE_URL}${path}`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });

  const result = await response.json();
  if (!response.ok) {
    throw new Error(result.message || `Request failed (${response.status})`);
  }

  return result;
}

export async function sendChatMessage(message, conversationId) {
  const body = { message };
  if (conversationId) body.conversationId = conversationId;

  const result = await post("/chat", body);
  if (typeof result.answer !== "string" || typeof result.conversationId !== "string") {
    throw new Error("The chat service returned an unexpected response.");
  }
  return result;
}

export async function classifyComplaint(complaint) {
  const result = await post("/chat/classify", { complaint });
  if (
    typeof result.category !== "string" ||
    typeof result.priority !== "string" ||
    typeof result.summary !== "string"
  ) {
    throw new Error("The classification service returned an unexpected response.");
  }
  return result;
}
