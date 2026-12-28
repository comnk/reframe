"use client";

import { SubmitEvent, useRef, useState } from "react";
import styles from "./page.module.scss";

// What Verbal does in each role. Types the backend adds later simply have no note.
const notes: Record<string, string> = {
  INTERVIEW: "Verbal plays the interviewer and follows up on your answers.",
  DEBATE:
    "Verbal takes the opposing side and challenges claims you cannot support.",
  PRESENTATION: "Verbal plays the audience and asks questions as you present.",
  NEGOTIATION: "Verbal plays the other party and pushes for its own terms.",
  CUSTOM: "You describe the situation and the role Verbal plays.",
};

const label = (type: string) => type.charAt(0) + type.slice(1).toLowerCase();

export default function CreateSimulationForm({
  types,
}: {
  types: string[] | null;
}) {
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [type, setType] = useState("");
  const [submitted, setSubmitted] = useState(false);
  const [ready, setReady] = useState<{ name: string; type: string } | null>(
    null,
  );
  const nameRef = useRef<HTMLInputElement>(null);
  const typeRef = useRef<HTMLSelectElement>(null);

  const nameError = !name.trim() && "Enter a simulation name.";
  const typeError = !type && "Choose a simulation type.";
  const filled = [name.trim(), description.trim(), type].filter(Boolean).length;

  function submit(e: SubmitEvent) {
    e.preventDefault();
    setSubmitted(true);
    setReady(null);
    if (nameError) return nameRef.current?.focus();
    if (typeError) return typeRef.current?.focus();
    // shortcut: nothing is saved yet, POST name, description and type to /api/simulations once it accepts a body
    setReady({ name: name.trim(), type });
  }

  return (
    <>
      <form className={styles.form} onSubmit={submit} noValidate>
        <div className={styles.staff} aria-hidden="true">
          {[0, 1, 2].map((i) => (
            <i key={i} data-on={i < filled || undefined} />
          ))}
        </div>

        <div className={styles.field}>
          <label htmlFor="name">Simulation name</label>
          <input
            id="name"
            ref={nameRef}
            value={name}
            onChange={(e) => setName(e.target.value)}
            maxLength={255}
            autoComplete="off"
            aria-invalid={submitted && !!nameError}
            aria-describedby="name-error"
          />
          <p id="name-error" className={styles.error}>
            {submitted && nameError}
          </p>
        </div>

        <div className={styles.field}>
          <label htmlFor="description">Description</label>
          <textarea
            id="description"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            rows={5}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="type">Simulation type</label>
          <select
            id="type"
            ref={typeRef}
            value={type}
            onChange={(e) => setType(e.target.value)}
            disabled={!types}
            aria-invalid={submitted && !!typeError}
            aria-describedby="type-error"
          >
            <option value="">
              {types ? "Choose a type" : "Types unavailable"}
            </option>
            {types?.map((t) => (
              <option key={t} value={t}>
                {label(t)}
              </option>
            ))}
          </select>
          <p id="type-error" className={styles.error} role={types ? undefined : "alert"}>
            {types
              ? submitted && typeError
              : "The simulation types could not be loaded. Reload the page to try again."}
          </p>
        </div>

        <div className={styles.actions}>
          <button type="submit" className={styles.submit} disabled={!types}>
            Create simulation
          </button>
          <p className={styles.ready} role="status">
            {ready && (
              <>
                <b>{label(ready.type)}</b>
                <span>
                  Simulation &ldquo;{ready.name}&rdquo; is ready.
                </span>
              </>
            )}
          </p>
        </div>
      </form>

      <aside className={styles.note} aria-live="polite">
        <h2>What this type does</h2>
        <p>
          {type
            ? (notes[type] ?? "")
            : "Choose a type to see what Verbal does in that role."}
        </p>
      </aside>
    </>
  );
}
