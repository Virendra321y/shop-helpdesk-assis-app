# Generative AI Learning Roadmap in Python: Level 0 to Level 8

## Goal

Learn to build the same **Shop Helpdesk Assistant** using Python, progressing from a basic chat API to document search, controlled tools, and agentic workflows.

This is the Python companion to [roadmap-0-to-8learing.md](./roadmap-0-to-8learing.md). The Java/Spring Boot roadmap remains a separate learning path. You can compare the two implementations while keeping the features and API behavior similar.

The goal is to build applications that call existing AI models. Training a foundation model from scratch is not part of this roadmap.

## What “Python for Generative AI” Means Here

This roadmap focuses on building the application around an AI model—not on training neural networks or building a model from scratch.

The Python application will use:

- **Python** for application logic.
- **FastAPI** for HTTP endpoints.
- **Pydantic** for validating request and response data.
- An **official provider SDK** to call the selected model.
- **pytest** and an HTTP test client for automated tests.

Python does not have one built-in equivalent to Spring AI's `ChatClient`. Start with the selected provider's supported Python SDK so the request and response flow is easy to understand. Check the provider's current official documentation before choosing package names, versions, model IDs, or configuration. Add a higher-level AI framework only when a later learning goal needs it.

## How Python Concepts Map to the Java Project

| Java / Spring Boot concept | Python approach in this roadmap |
|---|---|
| Spring Boot application | Python application started by an ASGI server |
| Spring MVC controller | FastAPI route function |
| Request/response DTO | Pydantic model |
| Service class | Python service module or function |
| Dependency injection / configuration | FastAPI dependencies and application settings |
| Spring AI `ChatClient` | Selected provider's Python SDK (or a framework added later) |
| Bean validation | Pydantic validation and explicit application checks |
| JUnit tests | pytest tests |

These are useful comparisons, not exact one-to-one replacements. Python does not require Java-style classes for every component; use modules and functions where they keep the code clear.

## Project Shape

Keep the Python implementation separate from the existing Java application. A small initial layout could be:

```text
shop-helpdesk-python/
  pyproject.toml
  .env.example
  .gitignore
  app/
    main.py
    api/
      chat.py
    schemas/
      chat.py
    services/
      chat_service.py
    core/
      config.py
  tests/
    test_chat.py
```

Add folders only when they help organize code for a level. Do not build the complete final architecture before the first endpoint works.

## Current Progress

- **Java roadmap Levels 0–1:** Complete, as recorded in the Java roadmap.
- **Python roadmap Levels 0–8:** Not started; this roadmap describes the steps to implement and learn them in Python.

The intended Python request flow for Level 1 is:

`Client → FastAPI route → chat service → provider SDK / AI model → JSON response`

Start stateless: one request in and one answer out. Do not add a database, conversation memory, RAG, tools, or agents until their levels.

> **Credential reminder:** Never put API keys in Python source files, screenshots, or messages. Read secrets from environment variables or a secret manager. Keep local secret files out of source control, and commit only a placeholder such as `.env.example`.

## Before Level 0: Python Basics to Review

If Python is new or rusty, learn these as they become useful:

- Running Python and using the terminal.
- Creating and activating a virtual environment (`venv`).
- Installing and recording dependencies.
- Importing modules and organizing a small package.
- Functions, exceptions, dictionaries, and basic classes.
- Type hints.
- Reading environment variables without printing their secret values.
- The difference between synchronous and asynchronous functions.

You do not need to master all of Python before starting. Learn a concept when the current step needs it. In particular, understand whether the chosen provider SDK is synchronous or asynchronous before calling it from a FastAPI route; do not block an asynchronous route with a long-running synchronous call.

## Roadmap

### Level 0 — Python Setup and AI Connection

**Learn**

- How Python runs an application and imports packages.
- Why a virtual environment keeps this project's dependencies separate.
- How FastAPI serves HTTP requests.
- What Pydantic validates.
- How the provider SDK sends a prompt to an existing model and returns a response.
- How to keep an API key outside the source code.

**Build**

- Create a separate Python project and virtual environment.
- Record project dependencies using the Python packaging setup you choose (for example, `pyproject.toml`).
- Choose the model provider. Using the same provider as the Java project can make behavior easier to compare.
- Read the provider's current official Python documentation and select a supported SDK, model, and secure configuration method.
- Make a minimal test call to the model from a small Python module before adding the HTTP endpoint.

**Complete this level when**

- You can create and activate the project's virtual environment.
- The model call succeeds using a key supplied outside source code.
- You can explain the difference between calling an existing model and training a model.
- You know which SDK call is synchronous or asynchronous and how you will call it safely.

### Level 1 — Stateless Chat Endpoint

**Learn**

Understand the request flow:

`Client → FastAPI route → chat service → provider SDK → AI model → JSON response`

The route handles HTTP input and output. A service function handles the model call. Pydantic models describe and validate the JSON shape.

**Build**

- A `POST /api/chat` FastAPI route.
- A Pydantic request model with a non-empty `message`.
- A Pydantic response model with an `answer`.
- A small service function that sends the message to the model.
- Explicit handling for invalid input and provider errors; do not return a made-up answer when the model call fails.

Example request:

```json
{
  "message": "What is RAG?"
}
```

Example response:

```json
{
  "answer": "RAG retrieves relevant information and provides it to a model..."
}
```

**Run and test**

- Start the FastAPI application with the chosen ASGI server.
- Send a `POST` request using FastAPI's interactive API page, an HTTP client, or a test.
- Confirm the response is JSON with an `answer` field. The model's wording will vary.
- Send an empty or missing `message` and confirm it is rejected.

**Complete this level when**

- The endpoint returns a real model response.
- You can describe the roles of the route, Pydantic models, service, and provider SDK.
- You can test both a valid request and invalid input.
- The endpoint remains stateless: it does not depend on prior requests.

**Keep in mind:** This first version does not require a database, ORM, repository, memory, RAG, tools, or agents.

### Level 2 — Prompting

**Learn**

- The difference between a system instruction and the user's message.
- How clear instructions affect the response.
- Why model answers must be checked rather than assumed correct.

**Build**

Add a helpdesk instruction, for example:

> Answer customers politely and in simple language. If you do not have enough information to answer, say so clearly.

Keep the instruction separate from the user-provided message in the model request.

**Complete this level when**

- You test the same question with different instructions.
- You can explain how the instruction changed the response.
- You can identify when the assistant should ask a follow-up question or state uncertainty.

### Level 3 — Structured Output

**Learn**

Some tasks need predictable fields instead of free-form text, such as a complaint's category, priority, and summary.

**Build**

- Define a Pydantic model for the desired result.
- Ask the model for structured data using a method supported by the selected provider.
- Validate the result and handle malformed, missing, or out-of-range values.

**Complete this level when**

- You can use the validated result as a Python object.
- Invalid or incomplete output is handled explicitly.
- You understand that requesting JSON alone does not guarantee valid or safe data.

### Level 4 — Conversation Memory

**Learn**

A model does not automatically remember earlier application requests. The application must keep relevant conversation history and provide it on a later request.

**Build**

- Give each conversation a `conversation_id`.
- Store and retrieve its messages.
- Include only the relevant history in the next model request.
- Begin with a simple local store for learning; choose persistent storage separately if the application needs to survive restarts.

**Test**

1. Say: “My order number is 123.”
2. Then ask: “What is its status?”
3. Check whether the assistant uses the earlier context.
4. Start a second conversation and verify it cannot see the first conversation's messages.

**Complete this level when**

- Relevant context is carried across requests.
- Conversations remain isolated.
- You can explain storage lifetime, data ownership, and what happens when history is unavailable.

### Level 5 — RAG: Answering from Your Documents

**Learn**

Retrieval-augmented generation (RAG) retrieves relevant information from your documents and gives it to the model as context for answering a question.

**Build**

- Start with shop return policies and FAQs.
- Load and split documents into useful chunks.
- Create embeddings and store them in a suitable vector store.
- Retrieve relevant chunks for a question.
- Send the retrieved context and question to the model.
- Keep document identity or source details so answers can be traced back to the material used.

**Test**

- Ask questions clearly answered by the documents.
- Ask questions that are not answered by the documents.
- Check that retrieved content is relevant and that unsupported answers are not invented.

**Complete this level when**

- Answers are grounded in retrieved document content.
- The assistant communicates when the documents do not provide enough information.
- You can inspect which sources supported an answer.

### Level 6 — Tool Calling

**Learn**

The model may request that the application use a tool, but the Python application validates and executes the actual function. A model request is not authorization to access data or perform an action.

**Build**

Start with a read-only function such as:

```text
get_order_status(order_id)
```

- Define the tool's input and output.
- Validate its arguments.
- Check application permissions before accessing order data.
- Return only the information needed for the response.

**Complete this level when**

- The assistant can request an order status using an order ID.
- Unknown or unauthorized IDs are handled safely.
- Tool errors are explicit and do not expose private data.

**Safety rule:** Begin with read-only tools. Require explicit confirmation and appropriate authorization for changes such as refunds, cancellations, or payments.

### Level 7 — Workflows and Agentic AI

**Learn**

A workflow combines model calls, tools, and multiple steps. Start with a defined workflow; consider agentic behavior only after prompting, structured output, memory, RAG, and tools are understood.

**Build**

A helpdesk workflow could:

1. Understand and classify the complaint.
2. Check order status using an authorized read-only tool.
3. Draft a response using available evidence.
4. Ask a human to review or approve when needed.

**Complete this level when**

- Steps, allowed tools, and stopping conditions are defined.
- Tool calls, retries, and execution time are bounded.
- Sensitive actions require the right human approval.
- You can explain what happens when a step fails or returns uncertain information.

### Level 8 — Testing, Evaluation, and Production Readiness

**Learn**

- How to test application behavior separately from model quality.
- How to evaluate answer quality, safety, and failure cases.
- How to monitor latency, cost, provider errors, and reliability.
- How to protect user data and secrets.

**Build**

- Add pytest tests for request validation, service behavior, and error handling.
- Mock the provider in ordinary automated tests so they do not require a real API key or incur model charges.
- Keep a separate, optional integration smoke test for a real provider call.
- Create 20–30 helpdesk questions, document expected behavior, and rerun the evaluation after relevant changes.
- Add appropriate timeouts and bounded retries.
- Ensure logs do not contain API keys, private customer data, or full conversation content unless there is a justified, protected need.

**Complete this level when**

- You know which questions the assistant handles well and where it fails.
- You can explain how invalid input, provider outages, timeouts, and unsafe requests are handled.
- You have a repeatable way to assess quality, safety, reliability, latency, and cost.
- Secrets and customer data are handled according to the application's privacy requirements.

## How to Learn with AI

Use an AI tutor as a guide, not as a substitute for understanding:

- Ask for a simple explanation, then a small task.
- Build one small step at a time; ask for only the code needed for that step.
- Ask for important lines to be explained.
- Run and test each step yourself before moving on.
- Do not blindly copy and paste code or request a complete project dump.
- If an error occurs, debug that exact step instead of restarting the whole project.
- Check current official documentation before choosing a provider SDK, model, or configuration.
- Never share API keys or private company data.
- Learn Python application development first. Neural-network theory and model training are not prerequisites for this project.

Do not move to the next level until you understand the current level and can complete its test. Keep the Java and Python implementations comparable, but do not assume their libraries or APIs work the same way.

## Progress Tracker

- [ ] Level 0 — Python setup and AI connection
- [ ] Level 1 — Stateless chat endpoint
- [ ] Level 2 — Prompting
- [ ] Level 3 — Structured output
- [ ] Level 4 — Conversation memory
- [ ] Level 5 — RAG
- [ ] Level 6 — Tool calling
- [ ] Level 7 — Workflows and agentic AI
- [ ] Level 8 — Testing, evaluation, and production readiness
