import { Suspense } from "react";
import CreateSimulationForm from "./create-simulation-form";
import styles from "./page.module.scss";

// BACKEND_URL is set in docker-compose; the default is for running `next dev` on the host.
const backend = process.env.BACKEND_URL ?? "http://localhost:8080";

// The backend enum is the source of truth for the dropdown.
async function SimulationTypes() {
  let types: string[] | null = null;
  try {
    const res = await fetch(`${backend}/api/simulations/types`, {
      cache: "no-store",
    });
    if (res.ok) types = await res.json();
  } catch {
    // leave null: the form shows that the types could not be loaded
  }
  return <CreateSimulationForm types={types} />;
}

export default function Home() {
  return (
    <>
      <header className={styles.header}>Verbal</header>
      <main className={styles.main}>
        <h1 className={styles.title}>Create Simulation</h1>
        <Suspense fallback={<div className={styles.skeleton} aria-busy="true" />}>
          <SimulationTypes />
        </Suspense>
      </main>
    </>
  );
}
