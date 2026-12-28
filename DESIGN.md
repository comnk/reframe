---
name: Verbal
description: A rehearsal score for practicing conversations out loud.
colors:
  ink: "#17171f"
  ground: "#f3f4f6"
  surface: "#ffffff"
  teal-band: "#0f4c4a"
  marigold-mark: "#f5b700"
  marigold-mark-hover: "#e0a600"
  staff-hairline: "#b9c0d0"
  muted-ink: "#4b5160"
  error-red: "#a8201a"
typography:
  title:
    fontFamily: "Libre Franklin, system-ui, sans-serif"
    fontSize: "3.25rem"
    fontWeight: 700
    lineHeight: 1.05
    letterSpacing: "-0.02em"
  label:
    fontFamily: "Libre Franklin, system-ui, sans-serif"
    fontSize: "0.875rem"
    fontWeight: 700
    letterSpacing: "0.14em"
  body:
    fontFamily: "Libre Franklin, system-ui, sans-serif"
    fontSize: "1.125rem"
    fontWeight: 400
    lineHeight: 1.5
rounded:
  none: "0px"
spacing:
  field-gap: "38px"
  page-x: "72px"
components:
  input:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    rounded: "{rounded.none}"
    padding: "14px 16px"
  button-primary:
    backgroundColor: "{colors.marigold-mark}"
    textColor: "{colors.ink}"
    rounded: "{rounded.none}"
    padding: "18px 32px"
  button-primary-hover:
    backgroundColor: "{colors.marigold-mark-hover}"
---

# Design System: Verbal

## Overview

Verbal looks like a rehearsal score: a deep teal header band, a cool pale page, near-black ink, and marigold for the one mark that matters. The page is for a person at a desktop, headset on, getting ready for a conversation. The signature move is the staff above the form: five hairlines that gain a bar line for each field the person has filled in. It shows progress and does nothing else, and every control below it is a standard one.

## Colors

- **Teal band** is the header, and the focus ring colour.
- **Marigold mark** is the primary action and the chip that names the chosen type. Nothing else uses it.
- **Ink** is all text, control borders and bar lines. **Ground** is the page; **surface** is the inside of inputs.
- **Staff hairline** draws the five staff lines only.
- **Error red** is used for validation sentences and the dashed error border, always with a sentence, never alone.

## Typography

One family, Libre Franklin, loaded through `next/font`. Titles are bold and tight. Field labels are small bold capitals with wide tracking. Content and notes are regular weight. Sizes are fixed rem steps, not fluid.

## Layout

Two columns at desktop: the title and form in a column up to 720px wide, a note on what the chosen type does in the right column. Below 1000px the note moves under the form. Each field reserves the space for its error message, so messages never move other fields.

## Elevation & Depth

Flat. Depth comes from 2px ink borders. No shadows.

## Shapes

Square corners everywhere. Dashed borders mean unavailable or invalid, solid means available.

## Components

- **Input, textarea, select:** white, 2px ink border, 3px teal focus ring with a 2px offset. Invalid fields get a dashed red border and a sentence below.
- **Primary button:** marigold, ink border, bold tracked capitals. Disabled becomes dashed and transparent.
- **Confirmation:** the chosen type as a marigold chip beside a plain sentence.
- **Staff:** five hairlines with a thick left bar line; three more bar lines appear at one-third steps as fields are filled. Decorative and hidden from screen readers.

## Do's and Don'ts

- Do show every error as a mark and a sentence, not colour alone.
- Do keep new controls standard: native select, input and textarea.
- Don't use marigold for anything but the primary action and the type chip.
- Don't add shadows, rounded corners or a dark glowing voice-orb look.
- Don't make the staff a progress bar for anything other than filled fields.
