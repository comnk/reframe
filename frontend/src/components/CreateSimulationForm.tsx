"use client";

import { SubmitEvent, useRef, useState } from "react";
import { createSimulation } from "../app/actions";
import styles from "../app/page.module.scss";

const notes: Record<string, string> = {
  INTERVIEW: "Verbal plays the interviewer and follows up on your answers.",
  DEBATE:
    "Verbal takes the opposing side and challenges claims you cannot support.",
  PRESENTATION: "Verbal plays the audience and asks questions as you present.",
  NEGOTIATION: "Verbal plays the other party and pushes for its own terms.",
  CUSTOM: "You describe the situation and the role Verbal plays.",
};

// shortcut: mirrors the backend SimulationType enum by hand, keep the two in sync
const TYPES = ["INTERVIEW", "DEBATE", "PRESENTATION", "NEGOTIATION", "CUSTOM"];

const label = (type: string) => type.charAt(0) + type.slice(1).toLowerCase();

export default function CreateSimulationForm() {
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [type, setType] = useState("");
  const [submitted, setSubmitted] = useState(false);
  const [saving, setSaving] = useState(false);
  const [failed, setFailed] = useState(false);
  const [ready, setReady] = useState<{ name: string; type: string } | null>(
    null,
  );
  const nameRef = useRef<HTMLInputElement>(null);
  const typeRef = useRef<HTMLSelectElement>(null);

  const nameError = !name.trim() && "Enter a simulation name.";
  const typeError = !type && "Choose a simulation type.";
  const filled = [name.trim(), description.trim(), type].filter(Boolean).length;

  async function submit(e: SubmitEvent) {
    e.preventDefault();
    if (saving) return;
    setSubmitted(true);
    setReady(null);
    setFailed(false);
    if (nameError) return nameRef.current?.focus();
    if (typeError) return typeRef.current?.focus();
    setSaving(true);
    const saved = await createSimulation({
      title: name.trim(),
      description,
      type,
    });
    setSaving(false);
    if (saved) setReady({ name: name.trim(), type });
    else setFailed(true);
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
            aria-invalid={submitted && !!typeError}
            aria-describedby="type-error"
          >
            <option value="">Choose a type</option>
            {TYPES.map((t) => (
              <option key={t} value={t}>
                {label(t)}
              </option>
            ))}
          </select>
          <p id="type-error" className={styles.error}>
            {submitted && typeError}
          </p>
        </div>

        <div className={styles.actions}>
          <button
            type="submit"
            className={styles.submit}
            disabled={saving}
          >
            {saving ? "Creating…" : "Create simulation"}
          </button>
          <p
            className={styles.ready}
            role="status"
            data-failed={failed || undefined}
          >
            {failed && "The simulation could not be saved. Try again."}
            {ready && (
              <>
                <b>{label(ready.type)}</b>
                <span>Simulation &ldquo;{ready.name}&rdquo; is ready.</span>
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
