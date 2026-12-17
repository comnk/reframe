# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

Self-directed learners who want to learn something new, often from YouTube, and stay focused without being pulled into social media, video games, Shorts or other unrelated content.

## Product Purpose

Reframe helps a learner set longer-term learning goals and takes responsibility for helping them make progress toward those goals. Success means the learner stays focused, retains what they watch and reaches their goals.

## Positioning

YouTube is a strong place to learn, but its recommendations and feeds pull viewers away from what they came for. Reframe ties what can be watched to the learner's stated goals, then helps them keep what they learned.

## Operating Context

- A web app and a Chrome extension.
- The extension works while the learner browses, redirecting and restricting distracting activity.

## Capabilities and Constraints

Intended capabilities (the codebase is still scaffolding, so none is implemented yet):

- Set learning goals.
- Allow only videos approved as relevant to those goals.
- Take notes on watched videos.
- Reinforce retention with quizzes and other learning material between videos.
- Redirect and restrict distracted browsing through the Chrome extension.

Current stack: Next.js frontend, Spring Boot backend, Postgres.

Confirmed rules:

- While a video is open or in progress, the learner is not allowed to click away until they finish it.
- Videos are separated by 15-minute breaks, and blocking is disabled during them.
- For now, the learner cannot override the videos selected for them.
- YouTube is the first video source.

Undecided:

- How a video is judged relevant to a goal.
- Whether there is any emergency exit while a video is in progress.

## Product Principles

- The learner's stated goals decide what gets attention.
- Protect focus: do not reproduce the distraction patterns Reframe exists to remove.
- Watching is not learning: help the learner retain and use what they watched.
- Reframe shares responsibility for progress over the long term, not only within one session.
