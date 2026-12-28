export default function SimulationPage({ params }: { params: { id: string } }) {
  const { id } = params;

  return (
    <>
      <h1>Simulation {id}</h1>
    </>
  );
}
