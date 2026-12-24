"use client";

import { SubmitEvent, useEffect, useRef, useState } from "react";
import styles from "./page.module.scss";

// The Web Speech API is missing from TypeScript's DOM types.
type Recognition = {
  lang: string;
  interimResults: boolean;
  onresult: (e: {
    results: ArrayLike<ArrayLike<{ transcript: string }>>;
  }) => void;
  onerror: (e: { error: string }) => void;
  onend: () => void;
  start(): void;
  stop(): void;
  abort(): void;
};
type SpeechWindow = {
  SpeechRecognition?: new () => Recognition;
  webkitSpeechRecognition?: new () => Recognition;
};

const MIN_TOPIC = 10;
const MAX_TOPIC = 200;

const voiceErrors: Record<string, string> = {
  "not-allowed":
    "Microphone access is blocked. Allow it in your browser, or type instead.",
  "audio-capture": "No microphone found. Connect one, or type instead.",
  "no-speech": "I didn't hear anything. Press the microphone and try again.",
};

export default function LearnForm() {
  const [topic, setTopic] = useState("");
  const [goal, setGoal] = useState("");
  const [listening, setListening] = useState(false);
  const [error, setError] = useState("");
  const recognition = useRef<Recognition | null>(null);

  const tooShort = topic.trim().length < MIN_TOPIC;

  useEffect(() => () => recognition.current?.abort(), []);

  function toggleVoice() {
    if (listening) return recognition.current?.stop();

    const w = window as unknown as SpeechWindow;
    const Speech = w.SpeechRecognition ?? w.webkitSpeechRecognition;
    if (!Speech) {
      return setError(
        "Voice input isn't supported in this browser. Type your topic instead.",
      );
    }

    const typed = topic.trim();
    const r = new Speech();
    r.lang = navigator.language;
    r.interimResults = true;
    r.onresult = (e) => {
      const spoken = Array.from(
        e.results,
        (result) => result[0].transcript,
      ).join("");
      const joined = [typed, spoken.trim()].filter(Boolean).join(" ");
      // maxLength does not limit text set from code
      setTopic(joined.slice(0, MAX_TOPIC));
    };
    r.onerror = (e) => {
      if (e.error !== "aborted") {
        setError(
          voiceErrors[e.error] ??
            "Voice input failed. Try again, or type instead.",
        );
      }
    };
    r.onend = () => setListening(false);
    recognition.current = r;
    setError("");
    setListening(true);
    r.start();
  }

  function submit(e: SubmitEvent) {
    e.preventDefault();
    if (tooShort) return;
    recognition.current?.abort();
    setError("");
    // shortcut: the goal lives only in this page, send it to the backend once a goals endpoint exists
    setGoal(topic.trim());
  }

  return (
    <form className={styles.form} onSubmit={submit}>
      <div className={styles.row}>
        <div className={styles.field}>
          <input
            className={styles.input}
            value={topic}
            onChange={(e) => {
              setTopic(e.target.value);
              setError("");
            }}
            placeholder={
              listening ? "Listening…" : "e.g. how neural networks learn"
            }
            aria-labelledby="greeting"
            maxLength={MAX_TOPIC}
            aria-describedby="topic-status"
            enterKeyHint="go"
          />
          <button
            type="button"
            className={styles.mic}
            onClick={toggleVoice}
            aria-label={listening ? "Stop voice input" : "Speak your topic"}
            aria-pressed={listening}
          >
            <svg
              viewBox="0 0 24 24"
              width="22"
              height="22"
              fill="none"
              stroke="currentColor"
              strokeWidth="1.8"
              strokeLinecap="round"
              aria-hidden="true"
            >
              <rect x="9" y="3" width="6" height="11" rx="3" />
              <path d="M5.5 11a6.5 6.5 0 0 0 13 0M12 17.5V21" />
            </svg>
          </button>
        </div>
        <button type="submit" className={styles.submit} disabled={tooShort}>
          Start learning
        </button>
      </div>
      <p
        id="topic-status"
        className={styles.status}
        role="status"
        data-error={error ? true : undefined}
      >
        {error ||
          (listening
            ? "Listening. Press the microphone to stop."
            : tooShort
              ? `Type at least ${MIN_TOPIC} characters to start.`
              : goal && `Today's topic: ${goal}`)}
      </p>
    </form>
  );
}
