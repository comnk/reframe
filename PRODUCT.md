# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

Individual people who want to practice real conversations out loud: job and system-design interviews, debates, presentations, salary negotiations, reviews of their own work. They use a desktop browser and a microphone. Verbal is not a social, collaborative or mobile-first product.

## Product Purpose

Verbal is a voice-first, AI-powered conversational simulation platform. The user describes a situation in their own words, Verbal builds a structured simulation from it, plays the other participant by voice, and helps the user improve afterward. Success means the user practices more of the conversations that matter to them and gets specific, useful feedback.

## Positioning

Verbal does not offer a fixed library of scenarios. The user describes what they want to practice, and an AI that holds a role, a personality and an objective challenges them through spoken conversation, then evaluates the result against criteria that fit that scenario.

## Operating Context

- Desktop web app. Speech goes in through the microphone and the AI answers with text-to-speech.
- Three main areas: a dashboard of saved simulations with an entry point to create a new one, a simulation workspace (microphone controls, AI audio, live transcript, scenario context), and an evaluation view.
- Only one simulation is active at a time. Simulations are independent, each with its own configuration and conversation history, and can be paused, resumed and switched.

## Capabilities and Constraints

Intended capabilities (the codebase is early; most are not built yet):

- Natural-language simulation creation, generating a structured configuration: scenario and topic, AI role, user role, objective, difficulty, AI personality, evaluation criteria.
- Voice conversations in sequential turns: speech-to-text, LLM reply in role, text-to-speech, with a live transcript.
- Multiple saved simulations with pause, resume, switching and end.
- Post-simulation AI evaluation with strengths, areas to improve, examples from the conversation and next steps.

Current stack: Next.js / React / TypeScript frontend, Spring Boot backend, PostgreSQL with Flyway, Docker Compose.

Backend today: a `Simulation` has a title, description, status (`IN_PROGRESS`, `PAUSED`, `COMPLETED`) and a type (`SimulationType`: `INTERVIEW`, `DEBATE`, `PRESENTATION`, `NEGOTIATION`, `CUSTOM`). The create endpoint is a stub.

Out of scope for the first version: multiple AI characters, multi-agent orchestration, real-time voice interruption, cross-session memory, social features, mobile apps.

Undecided: how the structured configuration from natural language relates to the current simulation type and fields.

## Brand Commitments

- The product is named Verbal (formerly Reframe, which is retired).
- Voice is the core interaction, never an add-on to a text chatbot.

## Evidence on Hand

No real content, demos or testimonials exist yet. Do not fabricate any.

## Product Principles

- Voice-first: design for speaking and listening, not a chatbot with a microphone added.
- User-directed: the user defines what to practice in natural language; avoid a large predefined scenario library.
- Autonomous but controlled: the AI generates and plays the scenario, and the user stays in control of the simulation.
- Practical feedback: specific and contextual to the scenario, never generic praise.
- Simple and incremental: build a working end-to-end product in stages, and keep it understandable for a solo developer.
