import Link from "next/link";
import { Suspense } from "react";
import SimulationCard, {
  SimulationSummary,
} from "../../components/SimulationCard";
import { backend } from "../backend";
import header from "../page.module.scss";
import styles from "./page.module.scss";

async function Rows() {
  let simulations: SimulationSummary[];
  try {
    const res = await fetch(`${backend}/api/simulations`, {
      cache: "no-store",
    });
    if (!res.ok) throw new Error(String(res.status));
    simulations = await res.json();
  } catch {
    return (
      <p className={styles.message} data-failed role="alert">
        Simulations could not be loaded. Check that the backend is running,
        then reload the page.
      </p>
    );
  }

  if (simulations.length === 0) {
    return (
      <p className={styles.message}>
        No simulations yet. Describe a conversation you want to practice and
        Verbal will play the other side.
      </p>
    );
  }

  return (
    <ul className={styles.list}>
      {simulations.map((s) => (
        <SimulationCard key={s.id} s={s} />
      ))}
    </ul>
  );
}

function Loading() {
  return (
    <ul className={styles.list} aria-busy="true" aria-label="Loading simulations">
      {[0, 1, 2].map((i) => (
        <li key={i} className={styles.skeleton} />
      ))}
    </ul>
  );
}

export default function SimulationsPage() {
  return (
    <>
      <header className={header.header}>
        <Link href="/" className={header.headerText}>
          Verbal
        </Link>
      </header>
      <main className={styles.main}>
        <div className={styles.top}>
          <h1 className={styles.title}>Simulations</h1>
          <Link href="/" className={styles.new}>
            New simulation
          </Link>
        </div>
        <Suspense fallback={<Loading />}>
          <Rows />
        </Suspense>
      </main>
    </>
  );
}
