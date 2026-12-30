"use client";

import { SubmitEvent, useEffect, useRef, useState } from "react";
import {
  Configuration,
  createSimulation,
  generateConfiguration,
} from "../app/actions";
import styles from "../app/page.module.scss";

const notes: Record<string, string> = {
  INTERVIEW: "Verbal plays the interviewer and follows up on your answers.",
  DEBATE:
    "Verbal takes the opposing side and challenges claims you cannot support.",
  PRESENTATION: "Verbal plays the audience and asks questions as you present.",
  NEGOTIATION: "Verbal plays the other party and pushes for its own terms.",
  CUSTOM: "You describe the situation and the role Verbal plays.",
};

// shortcut: these mirror the backend SimulationType and Difficulty enums by hand, keep them in sync
const TYPES = ["INTERVIEW", "DEBATE", "PRESENTATION", "NEGOTIATION", "CUSTOM"];
const DIFFICULTIES = ["EASY", "MEDIUM", "HARD"];

const MAX_CRITERIA = 10;
const GENERIC_ERROR = "The simulation could not be generated. Try again.";

const label = (value: string) => value.charAt(0) + value.slice(1).toLowerCase();

export default function CreateSimulationForm() {
  const [step, setStep] = useState<"prompt" | "review">("prompt");
  const [prompt, setPrompt] = useState("");
  const [promptSubmitted, setPromptSubmitted] = useState(false);
  const [generating, setGenerating] = useState(false);
  const [generateError, setGenerateError] = useState("");
  const [waitUntil, setWaitUntil] = useState(0);
  const [now, setNow] = useState(0);

  const [config, setConfig] = useState<Configuration | null>(null);
  const [generated, setGenerated] = useState("");
  const [askReplace, setAskReplace] = useState(false);
  const [submitted, setSubmitted] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saveError, setSaveError] = useState("");

  const promptRef = useRef<HTMLTextAreaElement>(null);
  const nameRef = useRef<HTMLInputElement>(null);
  const typeRef = useRef<HTMLSelectElement>(null);
  const criteriaRef = useRef<HTMLFieldSetElement>(null);
  const addedRef = useRef(false);

  // Counts the wait after a 429 down to zero, which re-enables the Generate button.
  // generate() sets `now` just before `waitUntil`, so the first tick needs no setState here.
  useEffect(() => {
    if (waitUntil <= Date.now()) return;
    const timer = setInterval(() => {
      setNow(Date.now());
      if (Date.now() >= waitUntil) clearInterval(timer);
    }, 500);
    return () => clearInterval(timer);
  }, [waitUntil]);
  const waitLeft = Math.max(0, Math.ceil((waitUntil - now) / 1000));

  // Focus the new criterion after Add.
  useEffect(() => {
    if (!addedRef.current) return;
    addedRef.current = false;
    Array.from(criteriaRef.current?.querySelectorAll("input") ?? [])
      .at(-1)
      ?.focus();
  }, [config?.evaluationCriteria.length]);

  const promptError =
    !prompt.trim() && "Describe the conversation you want to practice.";
  const edited = config !== null && JSON.stringify(config) !== generated;

  function set<K extends keyof Configuration>(key: K, value: Configuration[K]) {
    setConfig((c) => (c ? { ...c, [key]: value } : c));
  }

  async function generate() {
    setPromptSubmitted(true);
    setGenerateError("");
    setAskReplace(false);
    if (generating || waitLeft > 0) return;
    if (promptError) return promptRef.current?.focus();
    setGenerating(true);
    const result = await generateConfiguration(prompt.trim());
    setGenerating(false);
    if ("config" in result) {
      setConfig(result.config);
      setGenerated(JSON.stringify(result.config));
      setSubmitted(false);
      setSaveError("");
      setStep("review");
      return;
    }
    setGenerateError(result.error || GENERIC_ERROR);
    if (result.retryAfter) {
      setNow(Date.now());
      setWaitUntil(Date.now() + result.retryAfter * 1000);
    }
  }

  function onPromptSubmit(e: SubmitEvent) {
    e.preventDefault();
    generate();
  }

  const nameError =
    config && !config.title.trim() && "Enter a simulation name.";
  const typeError = config && !config.type && "Choose a simulation type.";
  const criteriaError =
    config?.evaluationCriteria.some((c) => !c.trim()) &&
    "Fill in or remove the empty criteria.";

  async function create(e: SubmitEvent) {
    e.preventDefault();
    if (saving || !config) return;
    setSubmitted(true);
    setSaveError("");
    if (nameError) return nameRef.current?.focus();
    if (typeError) return typeRef.current?.focus();
    if (criteriaError)
      return criteriaRef.current?.querySelector("input")?.focus();
    setSaving(true);
    // On success the action redirects, so this only continues when saving failed.
    const result = await createSimulation({
      ...config,
      title: config.title.trim(),
      evaluationCriteria: config.evaluationCriteria.map((c) => c.trim()),
    });
    setSaving(false);
    setSaveError(result.error);
  }

  if (step === "prompt") {
    return (
      <>
        <form className={styles.form} onSubmit={onPromptSubmit} noValidate>
          <div className={`${styles.field} ${styles.first}`}>
            <label htmlFor="prompt">Describe the conversation</label>
            <textarea
              id="prompt"
              ref={promptRef}
              value={prompt}
              onChange={(e) => setPrompt(e.target.value)}
              rows={7}
              maxLength={2000}
              placeholder="For example: I want to practice defending a technical decision to a skeptical senior engineer. Challenge my assumptions and ask difficult questions."
              aria-invalid={promptSubmitted && !!promptError}
              aria-describedby="prompt-error"
              disabled={generating}
            />
            <p id="prompt-error" className={styles.error}>
              {promptSubmitted && promptError}
            </p>
          </div>

          <div className={styles.actions}>
            <button
              type="submit"
              className={styles.submit}
              disabled={generating || waitLeft > 0}
            >
              {generating
                ? "Generating…"
                : waitLeft > 0
                  ? `Try again in ${waitLeft}s`
                  : "Generate simulation"}
            </button>
            <p
              className={styles.ready}
              role="status"
              data-failed={generateError || undefined}
            >
              {generateError}
            </p>
          </div>

          {generating && (
            <div className={styles.progress}>
              <div
                role="progressbar"
                aria-label="Generating the simulation"
                aria-valuetext="Generating"
              />
              <p>
                Generating your simulation. This usually takes a few seconds.
              </p>
            </div>
          )}
        </form>

        <aside className={styles.note} aria-live="polite">
          <h2>What happens next</h2>
          <p>
            Verbal reads your description and fills in the roles, objective,
            difficulty and criteria. You can change anything before you create
            the simulation.
          </p>
          <p className={styles.disclosure}>
            Your description is sent to Google Gemini to write the
            configuration.
          </p>
        </aside>
      </>
    );
  }

  const c = config as Configuration;
  const filled = [c.title.trim(), c.description.trim(), c.type].filter(
    Boolean,
  ).length;

  return (
    <>
      <form className={styles.form} onSubmit={create} noValidate>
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
            value={c.title}
            onChange={(e) => set("title", e.target.value)}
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
            value={c.description}
            onChange={(e) => set("description", e.target.value)}
            rows={4}
            maxLength={2000}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="type">Simulation type</label>
          <select
            id="type"
            ref={typeRef}
            value={c.type}
            onChange={(e) => set("type", e.target.value)}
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

        <div className={styles.field}>
          <label htmlFor="aiRole">AI role</label>
          <textarea
            id="aiRole"
            value={c.aiRole}
            onChange={(e) => set("aiRole", e.target.value)}
            rows={3}
            maxLength={2000}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="userRole">Your role</label>
          <textarea
            id="userRole"
            value={c.userRole}
            onChange={(e) => set("userRole", e.target.value)}
            rows={3}
            maxLength={2000}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="objective">Objective</label>
          <textarea
            id="objective"
            value={c.objective}
            onChange={(e) => set("objective", e.target.value)}
            rows={3}
            maxLength={2000}
          />
        </div>

        <div className={styles.field}>
          <label htmlFor="difficulty">Difficulty</label>
          <select
            id="difficulty"
            value={c.difficulty}
            onChange={(e) => set("difficulty", e.target.value)}
          >
            <option value="">Not set</option>
            {DIFFICULTIES.map((d) => (
              <option key={d} value={d}>
                {label(d)}
              </option>
            ))}
          </select>
        </div>

        <div className={styles.field}>
          <label htmlFor="aiBehavior">AI behavior</label>
          <textarea
            id="aiBehavior"
            value={c.aiBehavior}
            onChange={(e) => set("aiBehavior", e.target.value)}
            rows={3}
            maxLength={2000}
          />
        </div>

        <fieldset className={styles.field} ref={criteriaRef}>
          <legend>Evaluation criteria</legend>
          <ul className={styles.criteria}>
            {c.evaluationCriteria.map((item, i) => (
              <li key={i}>
                <input
                  value={item}
                  onChange={(e) =>
                    set(
                      "evaluationCriteria",
                      c.evaluationCriteria.map((x, j) =>
                        j === i ? e.target.value : x,
                      ),
                    )
                  }
                  maxLength={300}
                  aria-label={`Criterion ${i + 1}`}
                  aria-invalid={submitted && !item.trim()}
                  aria-describedby="criteria-error"
                />
                <button
                  type="button"
                  className={styles.secondary}
                  onClick={() =>
                    set(
                      "evaluationCriteria",
                      c.evaluationCriteria.filter((_, j) => j !== i),
                    )
                  }
                  aria-label={`Remove criterion ${i + 1}`}
                >
                  Remove
                </button>
              </li>
            ))}
          </ul>
          <button
            type="button"
            className={styles.secondary}
            disabled={c.evaluationCriteria.length >= MAX_CRITERIA}
            onClick={() => {
              addedRef.current = true;
              set("evaluationCriteria", [...c.evaluationCriteria, ""]);
            }}
          >
            Add criterion
          </button>
          <p id="criteria-error" className={styles.error}>
            {submitted && criteriaError}
          </p>
        </fieldset>

        <div className={styles.actions}>
          <button
            type="submit"
            className={styles.submit}
            disabled={saving || generating}
          >
            {saving ? "Creating…" : "Create simulation"}
          </button>
          <button
            type="button"
            className={styles.secondary}
            disabled={saving || generating || waitLeft > 0}
            onClick={() => (edited ? setAskReplace(true) : generate())}
          >
            {generating
              ? "Generating…"
              : waitLeft > 0
                ? `Try again in ${waitLeft}s`
                : "Regenerate"}
          </button>
          <button
            type="button"
            className={styles.secondary}
            disabled={saving || generating}
            onClick={() => {
              setStep("prompt");
              setGenerateError("");
            }}
          >
            Edit prompt
          </button>
          <p
            className={styles.ready}
            role="status"
            data-failed={saveError || generateError || undefined}
          >
            {saveError || generateError}
          </p>
        </div>

        {askReplace && (
          <div className={styles.confirm} role="alert">
            <p>
              Regenerating replaces the changes you made with a new
              configuration.
            </p>
            <button
              type="button"
              className={styles.secondary}
              onClick={generate}
            >
              Replace my changes
            </button>
            <button
              type="button"
              className={styles.secondary}
              onClick={() => setAskReplace(false)}
            >
              Keep editing
            </button>
          </div>
        )}

        {generating && (
          <div className={styles.progress}>
            <div
              role="progressbar"
              aria-label="Generating the simulation"
              aria-valuetext="Generating"
            />
            <p>
              Generating a new configuration. This usually takes a few seconds.
            </p>
          </div>
        )}
      </form>

      <aside className={styles.note} aria-live="polite">
        <h2>What this type does</h2>
        <p>
          {c.type
            ? (notes[c.type] ?? "")
            : "Choose a type to see what Verbal does in that role."}
        </p>
      </aside>
    </>
  );
}
