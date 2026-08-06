# Spring AI Agent (Gemini via native Google GenAI)

The same AI **agent** as the hand-built [MiniAgent](https://github.com/YOUR-USERNAME/miniagent),
rebuilt on **Spring AI** using its **native Google GenAI integration**. It asks
Gemini a question it can't answer alone ("what time and weather is it in Tokyo
and London?"), lets the model call local Java **tools**, and returns the final
answer — but the tool declarations, the agent loop, and the HTTP/JSON plumbing
are all handled by the Spring instead of by hand.

This version demonstrates two things: how much code a framework removes, and why
the **native** provider integration succeeds at multi-turn tool calling where an
OpenAI-compatibility shim fails (see [Why native, not the OpenAI shim](#why-native-not-the-openai-shim)).

---

## What it does

- Declares two tools with a single annotation each (`@Tool`).
- Sends one question that needs both tools, for two cities.
- Spring AI runs the full agent loop internally: model asks for tools → framework
  runs them → results go back → model produces the final answer.
- The tools print a line when they run, so the otherwise-hidden loop is visible.

---

## Requirements

- **Java 17** (Amazon Corretto 17)
- **Maven**
- **A Google Gemini API key** (free) from Google AI Studio: <https://aistudio.google.com> → *Get API key*. No credit card, no Google Cloud project.
- Internet access

Built on **Spring Boot 3.5.14** and **Spring AI 1.1.5** (the stable Boot-3 line).

---

## Project structure

```
src/main/java/io/dino/springai/
├── SpringaiApplication.java   # Spring Boot entry point; a CommandLineRunner
│                              # builds a ChatClient and runs one prompt
└── AgentTools.java            # the two tools, each marked with @Tool

src/main/resources/
└── application.properties     # Gemini model + API key config
```

---

## Configuration

`src/main/resources/application.properties`:

```properties
spring.ai.google.genai.api-key=${GEMINI_API_KEY}
spring.ai.google.genai.chat.options.model=gemini-3.5-flash
spring.main.web-application-type=none
```

**Important — free-tier trap:** do **not** add a `project-id` or `location`
property. Setting either one silently switches the client into Vertex AI (Google
Cloud) mode, which rejects a Developer API key with a confusing auth error. For
the free tier, use **only** the API key.

The API key is read from an environment variable, never hard-coded.

---

## How to run

1. Set `GEMINI_API_KEY` on the run configuration.
    - **IntelliJ:** *Run → Edit Configurations →* select `SpringaiApplication` *→
      Environment variables →* add `GEMINI_API_KEY=your-key-here`.
2. Run `SpringaiApplication`.

### Expected output

```
   [tool ran: getTimeInZone(Asia/Tokyo)]
   [tool ran: getTimeInZone(Europe/London)]
   [tool ran: getWeather(Tokyo)]
   [tool ran: getWeather(London)]

=== FINAL ANSWER ===
**Tokyo**: It is **12:55 PM** (Thursday, August 6, 2026). The weather is **18°C and cloudy**.
**London**: It is **4:55 AM** (Thursday, August 6, 2026). The weather is also **18°C and cloudy**.
```

The free tier allows only ~20 requests/day for `gemini-3.5-flash`, and each run
is several requests. A `429 RESOURCE_EXHAUSTED` means the daily quota is spent,
not that anything is broken — it resets daily (Pacific time).

---

## How this compares to MiniAgent

Both projects are the **same agent**: same two tools, same question, same
multi-turn tool-calling behavior, same free Gemini key, both talking to Gemini's
**native** API. What differs is who writes the machinery.

### Similarities

- Identical concept: `agent = model + tools + a loop`.
- Same tools: `getTimeInZone` (returns the real time) and `getWeather` (returns a
  hardcoded demo string).
- Same behavior: the model chooses which tools to call, calls several in one
  turn, and only answers once it has the results.
- Both preserve Gemini's per-call `thought_signature`, which is what makes
  multi-turn tool calling work (see below).

### Differences

| Aspect              | MiniAgent (hand-built)                          | This project (Spring AI)                         |
| ------------------- | ----------------------------------------------- | ------------------------------------------------ |
| Tool declaration    | Hand-written JSON (`declareTool` method)         | `@Tool` annotation on a plain method             |
| The agent loop      | Hand-written `for` loop you control              | Hidden inside `ChatClient.call()`                |
| HTTP + JSON         | `java.net.http` + Jackson, by hand               | Handled by the framework                         |
| `thought_signature` | Preserved manually by echoing the full response  | Handled by Google's SDK under the framework      |
| Lines of your code  | ~130                                             | ~40                                              |
| What you learn      | *how* an agent works, mechanism by mechanism     | *how little* you write once you understand it    |

The point of building MiniAgent first: this project's one line —
`.tools(new AgentTools())` — looks like magic until you've written the raw loop
yourself, after which you know exactly what it hides.

---

## Why native, not the OpenAI shim

Spring AI can also reach Gemini through an **OpenAI-compatibility** adapter
(`spring-ai-starter-model-openai` pointed at Google's OpenAI-compatible
endpoint). That path is convenient but **leaky**: its translation layer discards
provider-specific fields. Gemini 3.x "thinking" models attach an encrypted
`thought_signature` to each function call that must be sent back on the next turn;
the shim drops it, so multi-turn tool calls fail with:

```
400 INVALID_ARGUMENT — Function call is missing a thought_signature in functionCall parts
```

This project uses the **native** starter (`spring-ai-starter-model-google-genai`),
which wraps Google's official Gen AI SDK and preserves the signature — so the
exact model and code that failed through the shim succeed here.

The principle, proven end to end across both projects: **the native path keeps a
provider's own fields; a compatibility shim drops them.** MiniAgent kept the
signature by hand (echoing the full model response); this project keeps it via
the SDK. When you need full fidelity with a specific model, prefer the provider's
native integration over the lowest-common-denominator shim.

---

## Security note

Uses the **free** Gemini tier, where Google may use submitted prompts to improve
its products. Do **not** send proprietary or confidential data through it. For
real work, use a paid tier or a company-approved setup. Never commit your API key
— it stays in your run configuration / environment, not in source control.