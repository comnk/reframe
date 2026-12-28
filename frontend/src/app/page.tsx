import Link from "next/link";
import CreateSimulationForm from "../components/CreateSimulationForm";
import styles from "./page.module.scss";

export default function Home() {
  return (
    <>
      <header className={styles.header}>
        <Link href="/" className={styles.headerText}>
          Verbal
        </Link>
      </header>
      <main className={styles.main}>
        <h1 className={styles.title}>Create Simulation</h1>
        <CreateSimulationForm />
      </main>
    </>
  );
}
