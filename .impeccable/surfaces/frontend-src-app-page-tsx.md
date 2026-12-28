---
version: 1
slug: "frontend-src-app-page-tsx"
primary_target: "frontend/src/app/page.tsx"
related_targets: []
---

# Surface brief: Verbal home (Create Simulation)

Scope: frontend/src/app/page.tsx, the app's home. Mode: operate. Audience: an individual at a desktop with a headset, preparing a conversation they care about. Job: describe a simulation (name, description, type) and create it. Constraints: type options come from the backend SimulationType enum; submit is frontend only for now; Next 16 cacheComponents, so the fetch sits inside Suspense. Open: relation of this form to the natural-language creation flow in PRODUCT.md.

## Direction contract

THESIS: The home is a rehearsal score: the form is the part you are about to play, and a staff above it gains a bar line as each field is filled. It refuses the dark glowing voice-orb AI page and the plain chat box.

OWN-WORLD: Deep teal header band, cool pale ground, near-black ink, marigold for the primary action and the type label. Libre Franklin throughout: bold tracked caps for labels, plain weight for content. Hairline staff lines, 2px ink borders on controls, square corners.

STORY: The visitor sees what the form will build, fills three fields, watches the staff fill in, picks a type and reads what Verbal does in that role, then creates the simulation and sees it confirmed.

FIRST VIEWPORT: Teal band with VERBAL at the left. Below it a two-column layout at desktop: the Create Simulation title, the staff, then name, description and type fields with the marigold button; to the right a short note on what the chosen type does. Primary action sits under the last field.

FORM: Rehearsal Marks, build candidate 3 of the re-roll hand, seed:bf116cc258b98dcb.

FINISH: "unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance"
