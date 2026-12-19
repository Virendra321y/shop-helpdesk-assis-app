# Chat API test and model-provider migration

## Test the chat endpoint

Start the application with `GEMINI_API_KEY` set in the environment. For example, in PowerShell:

```powershell
$env:GEMINI_API_KEY = "your-google-api-key"
.\mvnw.cmd spring-boot:run
```

Send a `POST` request to `http://localhost:8081/api/chat` with this JSON payload:

```json
{
  "message": "My order is delayed. What information do you need to help me?"
}
```

PowerShell example:

```powershell
$body = @{ message = "My order is delayed. What information do you need to help me?" } | ConvertTo-Json
Invoke-RestMethod -Uri "http://localhost:8081/api/chat" -Method Post -ContentType "application/json" -Body $body
```

The response is a JSON object with an `answer` field:

```json
{
  "answer": "Please share your order number so I can help check its status."
}
```

The answer text will vary by model response. Requests with a missing or blank `message` are invalid.

## Moving from one model provider to another

When switching providers (for example, OpenAI to Google Gemini), check these areas:

1. **Dependency:** Replace the provider-specific Spring AI starter in `pom.xml`. Confirm it is compatible with the project's Spring AI BOM; keep the BOM aligned with the starter.
2. **Credentials:** Obtain a key or credentials using the new provider's account and configure them through environment variables or a secret manager. Never commit API keys to source control.
3. **Application properties:** Replace the old provider's property prefix and model options with the new provider's names. Verify the selected model ID and supported options in the provider's current documentation.
4. **Application code:** Keep shared abstractions such as Spring AI's `ChatClient` where possible. If the new integration requires provider-specific code, update the service and its callers deliberately.
5. **Behavior and limits:** Check supported request/response features, token limits, rate limits, safety behavior, and error handling. Provider options and model behavior are not always interchangeable.
6. **Tests:** Ensure context tests do not require a real API key (use a test-only value or mock). Add or run a separate integration smoke test with a real key supplied through the environment.
7. **Cleanup and verification:** Remove old dependencies, settings, and obsolete environment variables. Run the tests, then send a real test request and verify the response shape.

For this project, the Gemini configuration is:

```properties
spring.ai.google.genai.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.chat.model=gemini-2.5-flash
```
