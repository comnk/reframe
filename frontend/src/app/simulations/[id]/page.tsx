import Link from "next/link";
import { notFound } from "next/navigation";
import { Suspense } from "react";
import { backend } from "../../backend";
import header from "../../page.module.scss";
import styles from "./page.module.scss";

type Simulation = {
  id: string;
  title: string;
  description: string | null;
  type: string;
  status: string;
  aiRole: string | null;
  userRole: string | null;
  objective: string | null;
  difficulty: string | null;
  aiBehavior: string | null;
  evaluationCriteria: string[];
  createdAt: string;
  updatedAt: string;
};

const label = (value: string) =>
  (value.charAt(0) + value.slice(1).toLowerCase()).replace("_", " ");

const when = (iso: string) =>
  new Date(iso).toLocaleString("en-US", {
    dateStyle: "medium",
    timeStyle: "short",
    timeZone: "UTC",
  }) + " UTC";

async function Details({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  const res = await fetch(`${backend}/api/simulations/${id}`, {
    cache: "no-store",
  });
  // The backend answers 400 for an id that is not a UUID, which is also "no such simulation".
  if (res.status === 404 || res.status === 400) notFound();
  if (!res.ok) throw new Error(`Backend answered ${res.status}`);
  const s: Simulation = await res.json();

  return (
    <>
      <h1 className={styles.title}>{s.title}</h1>
      <dl className={styles.facts}>
        <div>
          <dt>Type</dt>
          <dd>{label(s.type)}</dd>
        </div>
        <div>
          <dt>Status</dt>
          <dd>{label(s.status)}</dd>
        </div>
        {s.difficulty && (
          <div>
            <dt>Difficulty</dt>
            <dd>{label(s.difficulty)}</dd>
          </div>
        )}
        <div>
          <dt>Created</dt>
          <dd>{when(s.createdAt)}</dd>
        </div>
        <div>
          <dt>Updated</dt>
          <dd>{when(s.updatedAt)}</dd>
        </div>
      </dl>
      <h2 className={styles.heading}>Description</h2>
      <p className={styles.description}>
        {s.description?.trim() || "No description."}
      </p>
      {[
        ["AI role", s.aiRole],
        ["Your role", s.userRole],
        ["Objective", s.objective],
        ["AI behavior", s.aiBehavior],
      ].map(
        ([name, text]) =>
          text?.trim() && (
            <section key={name}>
              <h2 className={styles.heading}>{name}</h2>
              <p className={styles.description}>{text}</p>
            </section>
          ),
      )}
      {s.evaluationCriteria.length > 0 && (
        <section>
          <h2 className={styles.heading}>Evaluation criteria</h2>
          <ul className={styles.criteria}>
            {s.evaluationCriteria.map((c, i) => (
              <li key={i}>{c}</li>
            ))}
          </ul>
        </section>
      )}
    </>
  );
}

export default function SimulationPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  return (
    <>
      <header className={header.header}>
        <Link href="/" className={header.headerText}>
          Verbal
        </Link>
      </header>
      <main className={styles.main}>
        <Suspense fallback={<p role="status">Loading simulation…</p>}>
          <Details params={params} />
        </Suspense>
      </main>
    </>
  );
}
