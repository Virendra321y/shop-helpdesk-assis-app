# Generative AI Learning Roadmap: Level 0 to Level 8

## Goal

Learn to build Generative AI applications with Java and Spring Boot, starting with a basic chat endpoint and progressing to retrieval-augmented generation (RAG), tools, and agentic workflows.

The goal is to build applications that call existing AI models. Training a foundation model from scratch is not part of this learning path.

## Learning Project

Build one project incrementally: **Shop Helpdesk Assistant**.

It will begin by answering simple questions, then learn to use shop documents, check order status through controlled tools, and complete limited workflows with appropriate human approval.

CRUD is a useful introductory analogy for some application concepts, but an AI chat endpoint is not the same as CRUD. The first chat endpoint is a foundation for an AI application; it does not need a database, entity, or repository.

## Current Progress

- **Level 0 — Setup and basic concepts: Complete**
- **Level 1 — Simple chat endpoint: Complete**
- **Level 2 — Prompting: Implemented**
- **Level 3 — Structured output: Basic implementation (validation later)**
- **Level 4 — Conversation memory: Implemented (in-memory, per application run)**
- **Levels 5–8: Not started**

The application has a `POST /api/chat` endpoint with in-memory conversation history. Its request flow is:

`Client → Spring Boot controller → chat service / ChatClient → AI model → JSON response`

Conversation history is currently limited to the last 10 exchanges and is cleared when the application restarts. RAG, tools, and agents are not implemented yet.

> **Credential reminder:** Keep model-provider API keys out of source code, screenshots, and messages. Use an environment variable or a secret manager, and check the application configuration before sharing or committing the project.

## Roadmap

### Level 0 — Setup and Basic Concepts

**Learn**

- How a Spring Boot application sends a request to an AI model and receives a response.
- What Spring AI provides in the application.
- How to configure an API key securely.

**Build**

- A Spring Boot project with Spring Web and the appropriate Spring AI provider integration.
- A successful test request to the model.

**Complete this level when**

- The application runs successfully and receives a model response.
- The API key is supplied securely and is not hard-coded in source code.

### Level 1 — Simple Chat Endpoint

**Learn**

Understand the request flow:

`Client → Controller → ChatClient → AI model → ChatClient → JSON response`

The application sends a user's message to the model and returns the model's answer.

**Build**

- A `POST /api/chat` endpoint.
- A request DTO containing `message`.
- A response DTO containing `answer`.
- A service that calls the model.

Example request:

```json
{
  "message": "What is RAG?"
}
```

Example response:

```json
{
  "answer": "RAG is a technique that retrieves relevant information and provides it to a model..."
}
```

**Complete this level when**

- You can send a message using Postman or another HTTP client.
- The endpoint returns the model's answer.
- You understand the roles of the controller, request DTO, response DTO, and service.
- Blank or missing messages are rejected appropriately.

**Keep in mind:** This first version does not require a database, entity, or repository.

### Level 2 — Prompting

**Learn**

- The difference between a user's message and a system instruction.
- How clear instructions affect a model's response.
- Why model responses need to be reviewed rather than automatically trusted.

**Build**

Add a helpdesk instruction, for example:

> Answer customers politely and in simple language. If you do not have enough information to answer, say so clearly.

**Complete this level when**

- You have tested the same question with different prompts.
- You can explain how and why the responses changed.

### Level 3 — Structured Output

**Learn**

Some application features need fields rather than free-form text, such as a complaint's category, priority, and summary.

**Build**

Try to map a customer complaint into a Java record or DTO.

**Complete this level when**

- You can read the model's output as a Java object.
- You handle missing or invalid fields.

**Keep in mind:** Asking a model for JSON does not guarantee valid JSON. Parsing and validation are still necessary.

### Level 4 — Conversation Memory

**Learn**

A model does not automatically retain application conversation history. The application must keep relevant messages and provide them with later requests.

**Build**

- Assign a `conversationId` to each conversation.
- Store and retrieve messages using that ID.
- Include the relevant history in later model requests.
- The current learning version uses an in-memory map; persistent storage can be added later.

**Implemented in this project**

- `POST /api/chat` accepts an optional `conversationId`. If omitted, the response returns a newly generated ID.
- The application keeps up to 10 exchanges per conversation in memory and sends that history with later requests.
- This learning implementation is not persistent: restarting the application clears all conversations. It does not authenticate users; production applications must bind conversations to an authorized user.

### Level 3 implementation note

The complaint endpoint asks Spring AI to map the model response to a Java record. Detailed validation and error handling are intentionally deferred for this learning version.

**Test**

1. Say: “My order number is 123.”
2. Then ask: “What is its status?”
3. Check whether the assistant uses the earlier context.

**Complete this level when**

- The assistant uses relevant prior messages.
- Separate users' conversations do not get mixed together.

### Level 5 — RAG: Answering from Your Documents

**Learn**

Retrieval-augmented generation (RAG) finds relevant information in documents and provides it to the model as context for answering a question.

**Build**

- Start with shop return policies and FAQs.
- Retrieve information relevant to a question.
- Send that context to the model with the user's question.

**Test**

- Ask questions answered by the documents.
- Ask questions whose answers are not in the documents.

**Complete this level when**

- The assistant answers using the document context.
- It reports uncertainty instead of inventing an answer when the documents do not provide enough information.

### Level 6 — Tool Calling

**Learn**

A model can request that the application use a limited tool. The Java application—not the model—executes the actual method.

**Build**

Start with a read-only tool, such as:

```text
getOrderStatus(orderId)
```

**Complete this level when**

- The assistant can use an order ID to request an order status.
- The application handles invalid IDs safely.
- The tool receives only the data and permissions it needs.

**Safety rule:** Start with read-only tools. Require confirmation and appropriate safeguards before actions that change data, such as refunds, cancellations, or payments.

### Level 7 — Workflows and Agentic AI

**Learn**

A workflow combines model calls, tools, and multiple defined steps to complete a task. Learn agentic patterns after you understand prompting, memory, RAG, and tools.

**Build**

A helpdesk workflow could:

1. Understand the complaint.
2. Check the order status.
3. Draft a response.
4. Request human approval when needed.

**Complete this level when**

- The workflow's steps and stopping conditions are defined.
- Tool calls and retries are limited.
- Sensitive actions cannot proceed without the required approval.

### Level 8 — Testing, Evaluation, and Production Readiness

**Learn**

- How to evaluate answer quality and find failure cases.
- How to monitor safety, reliability, latency, and cost.
- How to protect user privacy and handle errors.

**Build**

- Create 20–30 test questions and document the expected behavior.
- Rerun the tests after each relevant change.
- Ensure logs do not contain API keys or sensitive user data.

**Complete this level when**

- You know which questions the assistant handles well.
- You can explain its failure cases and how the application handles them.
- You have a repeatable way to assess quality, safety, reliability, latency, and cost.

## How to Learn with AI

Use an AI tutor as a guide, not as a substitute for understanding:

- Ask for a simple explanation, then a small task.
- Ask for code one small part at a time, with an explanation of the important lines.
- Run and test each step yourself.
- Do not blindly copy and paste code.
- Do not ask for a complete project dump when learning a new concept.
- Never share API keys or private company data.
- Learn the Java application-development side first. Python and FastAPI can be explored later if useful.
- Learn ANN, RNN, or Transformer concepts when they help explain a topic; implementing or training them is not a prerequisite for building your first AI application.

## Progress Tracker

- [x] Level 0 — Setup and basic concepts
- [x] Level 1 — Simple chat endpoint
- [x] Level 2 — Prompting
- [x] Level 3 — Structured output (basic; validation deferred)
- [x] Level 4 — Conversation memory
- [ ] Level 5 — RAG
- [ ] Level 6 — Tool calling
- [ ] Level 7 — Workflows and agentic AI
- [ ] Level 8 — Testing, evaluation, and production readiness

Move to Level 2 only when you are ready. Continue one small step at a time, with a clear task and test at each step.


========================In Hindi=============own word==================0 to 8===

# Java Developer ke liye Generative AI Learning Roadmap

## Mera goal

Java aur Spring Boot use karke Generative AI applications banana seekhna—basic chat endpoint se shuru karke RAG, tools aur agentic workflows tak.

## Learning project

Ek hi project ko step-by-step banayenge:

**Shop Helpdesk Assistant**

Pehle ye simple sawalon ka jawab dega. Baad mein shop ke documents se jawab dega, order status check karega, aur limited workflows chalayega.

> CRUD se comparison ek starting analogy hai, exact same concept nahi.
> Simple chat endpoint AI application ka pehla foundation hai.

---

## Level 0 — Setup aur basic concepts

### Kya seekhna hai
- Spring Boot application mein AI model provider se request aur response kaise hota hai.
- Spring AI kya kaam karta hai.
- API key ko secret rakhna aur configuration mein set karna.

### Kya banana hai
- Spring Boot project.
- Spring Web aur Spring AI ka setup.
- Model ko ek basic test request bhejna.

### Level complete jab
- App successfully run ho.
- Model se response mil jaaye.
- API key code mein hard-code na ho.

---

## Level 1 — Simple chat endpoint

### Kya seekhna hai
Request ka flow:

`Client → Controller → ChatClient → AI model → ChatClient → JSON response`

Is level par model ko ek message bhejna hai aur uska jawab lena hai.

### Kya banana hai
`POST /api/chat` endpoint.

Request:

```json
{
  "message": "RAG kya hota hai?"
}

Response:

{
  "answer": "RAG ek technique hai jisme..."
}

Level complete jab
Postman se message bhej pao.
Endpoint AI ka jawab return kare.
Controller, request DTO aur response DTO ka role samajh aaye.
Yaad rakho
Is pehle version mein database, Entity aur Repository ki zaroorat nahi.


----

Level 2 — Prompting
Kya seekhna hai
User message aur system instruction mein farq.
Clear instructions dene se response kaise badalta hai.
Model ke jawab ko verify karna.
Kya banana hai
Helpdesk assistant ke liye instruction, jaise:

"Customer ko politely aur simple Hindi mein jawab do. Agar jawab ki information nahi hai, toh clearly batao."

Level complete jab
Ek hi sawal ko alag prompts ke saath test karo.
Samjha pao ki prompt badalne se response kyun badla.
Level 3 — Structured output
Kya seekhna hai
Kabhi plain text ke bajay Java object ke fields chahiye hote hain. Jaise:

category
priority
summary
Kya banana hai
Customer complaint ko ek Java record ya DTO mein convert karne ki koshish karo.

Level complete jab
Model ka output Java object mein read kar pao.
Missing ya invalid fields ko handle kar pao.
Yaad rakho
Model se JSON maangne se har baar valid JSON ki guarantee nahi hoti. Parsing aur validation bhi zaroori hain.

Level 4 — Conversation memory
Kya seekhna hai
Model ko pichhli baat yaad dilane ke liye conversation history app ko sambhalni aur agle request ke saath bhejni hoti hai.

Kya banana hai
Har conversation ke liye conversationId.
Us ID ke saath messages ko store aur retrieve karna.
Test
User kahe: "Mera order number 123 hai."
User kahe: "Uska status batao."
Assistant pehli baat ka context use karke jawab de.
Level complete jab
Assistant pichhle messages ka relevant context use kare.
Do alag users ki conversations aapas mein mix na hon.
Level 5 — RAG: apne documents se jawab
Kya seekhna hai
RAG mein app relevant documents dhoondhti hai aur unki information model ko deti hai, taaki model us context ke basis par jawab de.

Kya banana hai
Shop ki return policy aur FAQs ke documents lo.
Documents se relevant information retrieve karo.
User ke sawal ke saath relevant context model ko bhejo.
Test
Documents mein maujood sawal pucho.
Documents mein na milne wala sawal bhi pucho.
Level complete jab
Assistant documents ke context par jawab de.
Jaankari na mile toh jawab invent karne ke bajay uncertainty bataye.
Level 6 — Tool calling
Kya seekhna hai
Model tumhare Java code mein diye gaye limited tools ko call karne ki request kar sakta hai. Actual Java method tumhari application chalati hai.

Kya banana hai
Ek read-only tool, jaise:

getOrderStatus(orderId)

Level complete jab
Assistant order ID lekar status check kar sake.
Invalid ID par app safe response de.
Tool ko sirf zaroori data aur permission mile.
Safety rule
Refund, order cancel ya payment jaise data badalne wale actions par confirmation lo. Pehle read-only tools se practice karo.

Level 7 — Workflows aur agentic AI
Kya seekhna hai
Workflow mein model, tools aur multiple steps milkar task complete karte hain. Agentic workflows par tab jao jab prompts, memory, RAG aur tools samajh aa jaayein.

Kya banana hai
Helpdesk workflow:

Complaint samjho.
Order status check karo.
Jawab draft karo.
Zaroorat ho toh insaan se approval lo.
Level complete jab
Workflow ke steps defined hon.
Tool calls aur retries par limits hon.
Sensitive action bina approval ke na ho.
Level 8 — Testing, evaluation aur production readiness
Kya seekhna hai
Jawab ki quality test karna.
Galat jawab aur edge cases dhoondhna.
Cost, response time, privacy aur errors par nazar rakhna.
Kya karna hai
20–30 test questions ki list banao.
Expected behavior likho.
Har change ke baad tests dobara chalao.
Logs mein API keys ya sensitive user data save na karo.
Level complete jab
Tumhe pata ho assistant kin sawalon ka achha jawab deta hai.
Tum failure cases aur unke handling ko explain kar sako.
AI ko apni padhai mein kaise use karna hai
AI se kaho:

"Pehle concept simple words mein samjhao. Phir chhota task do. Code ek hissa karke explain karo. Mujhse test karwao. Seedha poora project mat bana dena."

Code ko blindly copy-paste mat karo.
Har step khud run karo.
AI se code ka har important hissa explain karwao.
API keys ya private company data share mat karo.
Mera agla step
Level 0 ka Spring Boot setup complete karna.
Level 1 ka POST /api/chat endpoint banana.
Postman se message bhejkar response verify karna.
Ye clear hone ke baad hi Level 2 par jaana.
Progress tracker
Level 0 — Setup
Level 1 — Simple chat endpoint
Level 2 — Prompting
Level 3 — Structured output
Level 4 — Conversation memory
Level 5 — RAG
Level 6 — Tool calling
Level 7 — Workflows / agents
Level 8 — Testing and production readiness



------Prompt for all------------------------------------------------=================================================================

Bilkul. Yeh raha tumhare liye ek poora prompt. Isse poora copy karke kisi bhi nayi AI chat mein paste kar do: "Act as my patient, step-by-step Generative AI tutor. MY BACKGROUND: I am an experienced Java software developer. I know Java, Spring Boot, microservices, REST APIs, CRUD, databases, and common controller/service/repository patterns. I am new to building Generative AI applications. I already have an API key. Never ask me to paste or reveal it. Help me configure it securely as an environment variable or secret. Teach me in simple Hinglish. Use Java and Spring Boot examples and relate new ideas to concepts I already know. My main goal: I want to understand how Generative AI applications work and eventually build an agentic AI application in Java. I want to first learn the application development side: connecting to an existing model, sending prompts, handling responses, adding memory, RAG, tools, workflows, testing, and safety. I am not currently trying to train a foundation model from scratch. Explain ANN, RNN, and Transformer concepts only when useful. Do not make implementing or training them a prerequisite for my first AI application. I may learn Python and FastAPI later, after the Java concepts are clear. My roadmap: level zero: set up a Java Spring Boot project and securely connect to an AI model. Level one: build a simple, stateless chat endpoint that accepts a message and returns the model’s answer. Level two: improve prompts and understand system instructions versus user messages. Level three: request structured output and map it to Java objects with validation and error handling. Level four: add conversation memory using a conversation ID. Level five: build RAG so the application can answer from my documents. Level six: let the model request carefully controlled Java tools, starting with read-only tools. Level seven: combine tools and steps into workflows, then learn agents and human approval. Level eight: test answer quality, safety, reliability,


====================Promt 0 and 1 ---------promt------------100%------------------

latency, and cost. What I want to learn right now: focus only on level zero and level one. Do not start level two or later unless I say I am ready. First, explain the goal and data flow in plain language: client to Spring Boot controller to AI client/model call to model response to API response. Then guide me through a small working chat endpoint. Explain each required part, why it is needed, how to run it, and how I can test it. For the first version, keep it stateless: one request in, one answer out. Do not add a database, conversation memory, RAG, tools, or agents yet. How to teach me: teach one small step at a time. Begin each step with the concept and a CRUD/Spring Boot analogy where useful. Give me a small task before showing too much code. Show only the code needed for the current step, and explain it line by line. Do not dump a complete project or many files all at once. After each step, give me a clear test and explain what successful output should look like. Wait for me to say I have completed or understood the step before moving on. If I get an error, help me debug that exact step instead of restarting the whole lesson. Ask only for setup details you actually need, one question at a time. Before giving dependency names or configuration, check the Spring AI version and model provider I am using. Prefer current official documentation. Do not invent APIs or configuration. Remind me never to put API keys in source code, screenshots or messages. Be clear about the difference between calling an existing model and training a model. If I ask to skip ahead, briefly explain any prerequisite and let me choose. Start now. Begin by briefly explaining level zero and level one, then, ask me only the first setup question you need. Do not give me the whole project yet."


