import Link from "next/link";
import styles from "../app/simulations/page.module.scss";

export type SimulationSummary = {
  id: string;
  title: string;
  description: string | null;
  type: string;
  status: string;
};

const label = (value: string) =>
  (value.charAt(0) + value.slice(1).toLowerCase()).replace("_", " ");

// One row of the simulations list; the whole row opens the simulation.
export default function SimulationCard({ s }: { s: SimulationSummary }) {
  return (
    <li>
      <Link href={`/simulations/${s.id}`} className={styles.row}>
        <b className={styles.type}>{label(s.type)}</b>
        <span className={styles.text}>
          <span className={styles.name}>{s.title}</span>
          {s.description?.trim() && (
            <span className={styles.preview}>{s.description}</span>
          )}
        </span>
        <span className={styles.state} data-status={s.status}>
          {label(s.status)}
        </span>
      </Link>
    </li>
  );
}
