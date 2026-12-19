# ShopAssist frontend

This React app provides a customer chat and complaint-classification interface
for the Shop Helpdesk Assistant API.

## API calls

`src/api.js` keeps the two POST requests separate:

- Chat: `/api/chat`
- Complaint classification: `/api/chat/classify`

The `.env` file sets `VITE_API_BASE_URL=/api`. Vite forwards these requests to
`http://localhost:8081`, so classification reaches
`http://localhost:8081/api/chat/classify`.

## Run locally

1. Start the Spring Boot backend on port `8081`. The chat features require
   `GEMINI_API_KEY` to be configured; see the repository's `HELP.md`.
2. In this directory, install dependencies and start Vite:

   ```powershell
   npm install
   npm run dev
   ```

3. Open the local URL printed by Vite, usually `http://localhost:5173`.

Vite proxies `/api` requests to `http://localhost:8081`. Use `npm run build` to
create a production build in `dist/`.
