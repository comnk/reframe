import LearnForm from "./learn-form";
import styles from "./page.module.scss";

export default function Home() {
  return (
    <>
      <header className={styles.header}>Reframe</header>
      <main className={styles.main}>
        {/* shortcut: name is hardcoded, read it from the signed-in user once auth exists */}
        <h1 id="greeting" className={styles.greeting}>
          Hello Victor, what do you want to learn today?
        </h1>
        <LearnForm />
      </main>
    </>
  );
}
