---
version: 1
slug: "frontend-src-app-simulations-page-tsx"
primary_target: "frontend/src/app/simulations/page.tsx"
related_targets: ["frontend/src/components/SimulationCard.tsx"]
---

# Surface brief: Simulations list

Scope: frontend/src/app/simulations/page.tsx, the saved-simulations dashboard. Mode: operate. Audience: an individual at a desktop who has made a few dozen simulations and wants to find one and open it. Job: scan the list, open a simulation, or go and create a new one. Constraints: GET /api/simulations returns newest-updated first; a row only opens /simulations/[id]; no delete, edit, search or paging; Next 16 cacheComponents, so the fetch sits inside Suspense. Open: how the list should look once simulations can be paused and resumed.

## Direction contract

THESIS: The list is the score's index: one plain row per simulation, read left to right as type, name, state. It refuses the card grid and the dashboard of stat tiles.

OWN-WORLD: Same teal band, pale ground and ink as the home. Rows are separated by staff hairlines, square corners, no shadows. The marigold type chip and the marigold New simulation button are the only marigold on the page. State is shown by border shape and words, never colour alone.

STORY: The visitor lands, sees the newest simulations first, picks one out by its name, type chip and state, and opens it. With none yet, the page tells them to create one.

FIRST VIEWPORT: Teal band with VERBAL at the left. Below it the Simulations title with the marigold New simulation button on the same line at the right. Under it the first rows of the list, each a full-width link: type chip, title with a two-line description preview, then the state label at the right.

FORM: Rehearsal Marks list of rows, seed: none (pinned), "list page for /simulations" with row content and one action chosen in the ask round.

FINISH: "unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance"
